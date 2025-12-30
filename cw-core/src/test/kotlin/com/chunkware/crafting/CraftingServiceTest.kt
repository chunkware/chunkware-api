package com.chunkware.crafting

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlinx.coroutines.runBlocking
import io.mockk.every
import io.mockk.mockk

class CraftingServiceTest {

    @Test
    fun `successful craft consumes required items`() {
        // Recipe: pattern with 2 'd' and 1 'g' (3 slots)
        val pattern = listOf("d#d","###","#g#")
        // Avoid creating ItemStack(Material...) in tests (Paper Registry initialization). Use mocks.
        // create snapshot mocks first (they will also act as ingredient prototypes)
        var amtD = 2
        val snapD = mockk<ItemStack>(relaxed = true)
        every { snapD.amount } answers { amtD }
        every { snapD.amount = any() } answers { amtD = firstArg() as Int }
        every { snapD.isSimilar(any()) } returns true

        var amtG = 1
        val snapG = mockk<ItemStack>(relaxed = true)
        every { snapG.amount } answers { amtG }
        every { snapG.amount = any() } answers { amtG = firstArg() as Int }
        every { snapG.isSimilar(any()) } returns true

        // Use the same mocks as ingredient templates
        val recipe = CraftingRecipe(
            id = "test_recipe",
            pattern = pattern,
            key = mapOf(
                'd' to Ingredient('d', snapD, count = 1),
                'g' to Ingredient('g', snapG, count = 1)
            ),
            outputs = listOf(OutputEntry(mockk(relaxed = true), count = 1))
        )

        val registry = InMemoryCraftingRegistry()
        val service = CraftingService(registry)

        // register
        runBlocking { registry.register(recipe) }

        // inventory: use the previously created mocks
        val snapshot = InventorySnapshot(mutableListOf(snapD, snapG))

        val ok = service.matchAndConsume(snapshot, "test_recipe")
        assertTrue(ok)
        // snapshot should now be empty (amounts consumed)
        assertTrue(snapshot.items.isEmpty() || snapshot.items.all { it.amount > 0 }.not())
    }

    @Test
    fun `failed craft if missing items`() {
        val pattern = listOf("ddd","###","###")
        var amtD = 2
        val snapD = mockk<ItemStack>(relaxed = true)
        every { snapD.amount } answers { amtD }
        every { snapD.amount = any() } answers { amtD = firstArg() as Int }
        every { snapD.isSimilar(any()) } returns true

        val recipe = CraftingRecipe(
            id = "need_three",
            pattern = pattern,
            key = mapOf('d' to Ingredient('d', snapD, count = 1)),
            outputs = listOf(OutputEntry(mockk(relaxed = true), count = 1))
        )

        val registry = InMemoryCraftingRegistry()
        val service = CraftingService(registry)
        runBlocking { registry.register(recipe) }

        val snapshot = InventorySnapshot(mutableListOf(snapD))
        val ok = service.matchAndConsume(snapshot, "need_three")
        assertFalse(ok)
        // snapshot should remain unchanged
        assertEquals(1, snapshot.items.size)
        assertEquals(2, amtD)
    }

    @Test
    fun `2x2 pattern matches and consumes`() {
        // 2x2 pattern: two 'a' and two 'b' slots
        val pattern = listOf("ab","ab")

        var amtA = 2
        val snapA = mockk<ItemStack>(relaxed = true)
        every { snapA.amount } answers { amtA }
        every { snapA.amount = any() } answers { amtA = firstArg() as Int }
        every { snapA.isSimilar(any()) } returns true

        var amtB = 2
        val snapB = mockk<ItemStack>(relaxed = true)
        every { snapB.amount } answers { amtB }
        every { snapB.amount = any() } answers { amtB = firstArg() as Int }
        every { snapB.isSimilar(any()) } returns true

        val recipe = CraftingRecipe(
            id = "two_by_two",
            pattern = pattern,
            key = mapOf(
                'a' to Ingredient('a', snapA, count = 1),
                'b' to Ingredient('b', snapB, count = 1)
            ),
            outputs = listOf(OutputEntry(mockk(relaxed = true), count = 1))
        )

        val registry = InMemoryCraftingRegistry()
        val service = CraftingService(registry)
        runBlocking { registry.register(recipe) }

        val snapshot = InventorySnapshot(mutableListOf(snapA, snapB))
        val ok = service.matchAndConsume(snapshot, "two_by_two")
        assertTrue(ok)
        // after consumption, snapshot should be empty or amounts zero
        assertTrue(snapshot.items.isEmpty() || snapshot.items.all { it.amount > 0 }.not())
    }
}
