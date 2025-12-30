package com.chunkware.hub.config

import com.chunkware.api.config.ConfigurationBase
import com.chunkware.api.config.getItemStackFromSection
import com.chunkware.api.core.util.PapiUtils
import com.chunkware.api.core.util.md
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataType

class HubConfig(plugin: JavaPlugin) : ConfigurationBase(plugin, "config.yml") {

    var spawnLocation: Location? = null
    var authLocation: Location? = null

    private val rawMessageCache: MutableMap<String, String>
    private val staticMessageCache: MutableMap<String, Component>

    init {
        rawMessageCache = mutableMapOf()
        staticMessageCache = mutableMapOf()
    }

    override fun onReload() {
        spawnLocation = getLocation("locations.spawn")
        authLocation = getLocation("locations.auth")
        reloadMessages()
    }

    private fun reloadMessages() {
        rawMessageCache.clear()
        staticMessageCache.clear()
        val prefix = config.getString("messages.prefix", "") ?: ""
        val section = config.getConfigurationSection("messages") ?: return

        for (key in section.getKeys(false)) {
            if (key == "prefix") continue
            var text = section.getString(key, "") ?: ""
            if (text.contains("{prefix}")) text = text.replace("{prefix}", prefix)

            rawMessageCache[key] = text
            if (!text.contains("%") && !text.contains("{")) {
                staticMessageCache[key] = text.md()
            }
        }
    }

    fun get(
            key: String,
            player: org.bukkit.OfflinePlayer? = null,
            vararg replacements: Pair<String, Any>
    ): Component {
        if (replacements.isEmpty() && staticMessageCache.containsKey(key)) {
            return staticMessageCache[key]!!
        }
        var text = rawMessageCache[key] ?: return "&cMissing: $key".md()
        replacements.forEach { (k, v) -> text = text.replace(k, v.toString()) }
        if (player != null && text.contains("%")) text = PapiUtils.parse(player, text)
        return text.md()
    }

    fun setSpawn(loc: Location) {
        spawnLocation = loc
        saveLocation("locations.spawn", loc)
        save()
    }

    fun setAuth(loc: Location) {
        authLocation = loc
        saveLocation("locations.auth", loc)
        save()
    }

    /**
     * Pobiera cooldown (w sekundach) dla hotbar action z config.yml
     */
    fun getHotbarCooldownSeconds(key: String): Double {
        return config.getDouble("hotbar.cooldowns.$key", 3.0)
    }

    private fun getConfigItem(path: String): ConfigItem {
        val section = config.getConfigurationSection(path)
        val item = getItemStackFromSection(section)
        try {
            val key = NamespacedKey(plugin, "hotbar_action")
            val meta = item.itemMeta
            meta.persistentDataContainer.set(key, PersistentDataType.STRING, path)
            item.itemMeta = meta
        } catch (e: Exception) {
            Bukkit.getLogger().warning("[cw-config] Nie udało się ustawić PDC dla itemu: ${e.message}")
        }
        return ConfigItem(item, config.getInt("$path.slot", -1))
    }

    /**
     * Pobiera ConfigItem z budowanym ItemStackiem dla konkretnego gracza
     * - pozwala to na parsowanie PlaceholderAPI per-player
     */
    fun getConfigItemForPlayer(path: String, player: org.bukkit.OfflinePlayer): ConfigItem {
        val section = config.getConfigurationSection(path)
        val item = getItemStackFromSection(section, player)
        try {
            val key = NamespacedKey(plugin, "hotbar_action")
            val meta = item.itemMeta
            meta.persistentDataContainer.set(key, PersistentDataType.STRING, path)
            item.itemMeta = meta
        } catch (e: Exception) {
            Bukkit.getLogger().warning("[cw-config] Nie udało się ustawić PDC dla itemu (player): ${e.message}")
        }
        return ConfigItem(item, config.getInt("$path.slot", -1))
    }

    private fun getLocation(path: String): Location? {
        val section = config.getConfigurationSection(path) ?: return null
        val world = Bukkit.getWorld(section.getString("world") ?: "world") ?: return null
        return Location(
                world,
                section.getDouble("x"),
                section.getDouble("y"),
                section.getDouble("z"),
                section.getDouble("yaw").toFloat(),
                section.getDouble("pitch").toFloat()
        )
    }

    private fun saveLocation(path: String, loc: Location) {
        val section = config.createSection(path)
        section.set("world", loc.world.name)
        section.set("x", loc.x)
        section.set("y", loc.y)
        section.set("z", loc.z)
        section.set("yaw", loc.yaw)
        section.set("pitch", loc.pitch)
    }
}
