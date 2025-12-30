package com.chunkware.crafting

import org.bukkit.inventory.ItemStack

class InventorySnapshot(val items: MutableList<ItemStack>) {
    fun countOf(itemMatcher: (ItemStack) -> Boolean): Int {
        return items.sumOf { if (itemMatcher(it)) it.amount else 0 }
    }

    fun consume(itemMatcher: (ItemStack) -> Boolean, count: Int): Int {
        var remaining = count
        val it = items.listIterator()

        while (it.hasNext() && remaining > 0) {
            val stack = it.next()

            if (itemMatcher(stack)) {
                val toTake = minOf(stack.amount, remaining)

                stack.amount = stack.amount - toTake
                remaining -= toTake

                if (stack.amount <= 0) {
                    it.remove()
                }
            }
        }
        return count - remaining
    }
}

class CraftingService(private val registry: CraftingRegistry) {

    fun matchAndConsume(snapshot: InventorySnapshot, recipeId: String): Boolean {
        val recipe = registry.findById(recipeId) ?: return false

        // compute required counts per symbol
        val required = mutableMapOf<Char, Int>()
        recipe.pattern.forEach { row ->
            row.forEach { ch -> if (ch != '#') required[ch] = (required[ch] ?: 0) + 1 }
        }

        // verify availability
        for ((symbol, need) in required) {
            val ingredient = recipe.key[symbol] ?: return false
            val available = snapshot.countOf { it.isSimilar(ingredient.item) }

            if (available < need * ingredient.count) {
                return false
            }
        }

        // consume
        for ((symbol, need) in required) {
            val ingredient = recipe.key[symbol]!!
            val totalToConsume = need * ingredient.count
            val consumed = snapshot.consume({ it.isSimilar(ingredient.item) }, totalToConsume)

            if (consumed < totalToConsume) {
                // This should not happen because we checked availability earlier, but fail-safe
                return false
            }
        }

        // Success, outputs should be applied by caller (in real plugin we'd add to inventory)
        return true
    }
}
