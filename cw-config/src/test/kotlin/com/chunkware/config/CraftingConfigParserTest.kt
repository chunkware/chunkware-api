package com.chunkware.config

import com.chunkware.config.crafting.CraftingConfigParser
import org.bukkit.configuration.file.YamlConfiguration
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import com.chunkware.api.config.getItemStackFromSection
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.inventory.ItemStack

class CraftingConfigParserTest {

    @Test
    fun `parse simple recipe`() {
        val yaml = YamlConfiguration()
        val recipes = yaml.createSection("recipes")
        val r = recipes.createSection("god_sword")
        r.set("pattern", listOf("#d#","#g#","#i#"))
        val key = r.createSection("key")
        val d = key.createSection("d")
        d.set("material", "DIAMOND_SWORD")
        d.set("count", 1)
        val g = key.createSection("g")
        g.set("material", "GOLD_INGOT")
        g.set("count", 1)
        val i = key.createSection("i")
        i.set("material", "IRON_INGOT")
        i.set("count", 1)
        val outputs = r.createSection("outputs")
        val out1 = outputs.createSection("out1")
        out1.set("material", "NETHER_STAR")
        out1.set("count", 1)

        // Mock getItemStackFromSection to avoid creating real ItemStack/Material (Paper registry)
        mockkStatic("com.chunkware.api.config.ItemSerializerKt")
        val fakeItem = mockk<ItemStack>()
        every { getItemStackFromSection(any()) } returns fakeItem

        val parser = CraftingConfigParser()
        val recipe = parser.parse("god_sword", r)
        assertNotNull(recipe)
        assertEquals("god_sword", recipe!!.id)
        assertEquals(3, recipe.pattern.size)
        assertTrue(recipe.key.containsKey('d'))
        assertEquals(1, recipe.outputs.size)
    }

    @Test
    fun `parse 2x2 recipe`() {
        val yaml = org.bukkit.configuration.file.YamlConfiguration()
        val recipes = yaml.createSection("recipes")
        val r = recipes.createSection("small_table")
        // 2x2 pattern provided as two rows; parser should pad to 3x3
        r.set("pattern", listOf("ab","cd"))
        val key = r.createSection("key")
        val a = key.createSection("a")
        a.set("material", "IRON_INGOT")
        val b = key.createSection("b")
        b.set("material", "GOLD_INGOT")
        val c = key.createSection("c")
        c.set("material", "DIAMOND")
        val d = key.createSection("d")
        d.set("material", "COAL")

        val outputs = r.createSection("outputs")
        val out1 = outputs.createSection("out1")
        out1.set("material", "CRAFTING_TABLE")

        mockkStatic("com.chunkware.api.config.ItemSerializerKt")
        val fakeItem = mockk<org.bukkit.inventory.ItemStack>()
        io.mockk.every { com.chunkware.api.config.getItemStackFromSection(any()) } returns fakeItem

        val parser = com.chunkware.config.crafting.CraftingConfigParser()
        val recipe = parser.parse("small_table", r)
        assertNotNull(recipe)
        assertEquals("small_table", recipe!!.id)
        // padded to 3 rows
        assertEquals(3, recipe.pattern.size)
        // keys should contain all symbols
        assertTrue(recipe.key.containsKey('a'))
        assertTrue(recipe.key.containsKey('b'))
        assertTrue(recipe.key.containsKey('c'))
        assertTrue(recipe.key.containsKey('d'))
    }
}
