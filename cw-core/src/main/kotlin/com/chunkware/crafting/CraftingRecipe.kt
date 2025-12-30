package com.chunkware.crafting

import org.bukkit.inventory.ItemStack

data class Ingredient(val symbol: Char, val item: ItemStack, val count: Int = 1)

data class OutputEntry(val item: ItemStack, val count: Int = 1)

data class CraftingRecipe(
        val id: String,
        val display: String? = null,
        val pattern: List<String>,
        val key: Map<Char, Ingredient>,
        val outputs: List<OutputEntry>
)
