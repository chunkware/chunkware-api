package com.chunkware.config.crafting

import com.chunkware.api.config.getItemStackFromSection
import com.chunkware.crafting.CraftingRecipe
import com.chunkware.crafting.Ingredient
import com.chunkware.crafting.OutputEntry
import org.bukkit.configuration.ConfigurationSection

class CraftingConfigParser {

    fun parse(id: String, section: ConfigurationSection): CraftingRecipe? {
        val patternList = section.getStringList("pattern")
        val rawPattern = if (patternList.isNotEmpty()) patternList else {
            // support block scalar | style
            val single = section.getString("pattern")
            if (single != null) single.lines().map { it.trim() } else emptyList()
        }

        val pattern = rawPattern.map { it.trim() }.filter { it.isNotEmpty() }
        if (pattern.size !in 1..3) throw IllegalArgumentException("pattern must have 1..3 rows")

        // pad to 3 rows
        val padded = pattern.map { it.padEnd(3, '#').take(3) } + List(3 - pattern.size) { "###" }

        // key map
        val keySection = section.getConfigurationSection("key")
        val keyMap = mutableMapOf<Char, Ingredient>()
        if (keySection != null) {
            for (sym in keySection.getKeys(false)) {
                if (sym.length != 1) continue
                val ch = sym[0]
                val itemSection = keySection.getConfigurationSection(sym)
                val itemStack = if (itemSection != null) getItemStackFromSection(itemSection) else getItemStackFromSection(null)
                val cnt = itemSection?.getInt("count", 1) ?: 1
                keyMap[ch] = Ingredient(ch, itemStack, cnt)
            }
        }

        // outputs
        val outputs = mutableListOf<OutputEntry>()
        val outputsSection = section.getConfigurationSection("outputs")
        if (outputsSection != null) {
            for (k in outputsSection.getKeys(false)) {
                val outSec = outputsSection.getConfigurationSection(k) ?: continue
                val item = getItemStackFromSection(outSec)
                val cnt = outSec.getInt("count", 1)
                outputs.add(OutputEntry(item, cnt))
            }
        } else {
            // also support single output as object
            val outSec = section.getConfigurationSection("output")
            if (outSec != null) {
                outputs.add(OutputEntry(getItemStackFromSection(outSec), outSec.getInt("count", 1)))
            }
        }

        val display = section.getString("display")

        return CraftingRecipe(id = id, display = display, pattern = padded, key = keyMap, outputs = outputs)
    }
}

