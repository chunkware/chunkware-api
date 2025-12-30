package com.chunkware.config.crafting

import com.chunkware.api.config.ConfigurationBase
import com.chunkware.crafting.CraftingRecipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

class CraftingConfiguration(plugin: JavaPlugin, private val scope: CoroutineScope) : ConfigurationBase(plugin, "crafting.yml") {

    val recipes = mutableMapOf<String, CraftingRecipe>()

    override fun onReload() {
        // Parse config synchronously here — heavy work could be delegated to scope.launch
        val section = config.getConfigurationSection("recipes") ?: return
        recipes.clear()
        val parser = CraftingConfigParser()
        for (key in section.getKeys(false)) {
            val sub = section.getConfigurationSection(key) ?: continue
            try {
                val recipe = parser.parse(key, sub)
                if (recipe != null) recipes[key] = recipe
            } catch (e: Exception) {
                Bukkit.getLogger().severe("[cw-config] Błąd parsowania receptury '$key': ${e.message}")
            }
        }
    }

    fun saveRecipe(id: String, recipeSection: org.bukkit.configuration.ConfigurationSection) {
        config.createSection("recipes.$id")
        config.set("recipes.$id", recipeSection)
        save()
        reload()
    }
}

