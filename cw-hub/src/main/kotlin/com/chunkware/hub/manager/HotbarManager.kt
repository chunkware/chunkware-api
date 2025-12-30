package com.chunkware.hub.manager

import com.chunkware.hub.HubPlugin
import com.chunkware.hub.config.ConfigItem
import com.chunkware.api.core.util.send
import org.bukkit.entity.Player
import java.util.UUID

class HotbarManager(private val plugin: HubPlugin) {
    private val hiddenPlayers = mutableSetOf<java.util.UUID>()
    // cooldowns per player per action (timestamp millis)
    private val lastUse = mutableMapOf<UUID, MutableMap<String, Long>>()

    fun setupInventory(player: Player) {
        player.inventory.clear()
        val cfg = plugin.hubConfig

        // Dynamically load all items from hotbar.* except cooldowns section
        val hotbarSection = cfg.config.getConfigurationSection("hotbar") ?: return
        for (key in hotbarSection.getKeys(false)) {
            if (key == "cooldowns") continue // skip cooldowns section
            val path = "hotbar.$key"
            try {
                val item = cfg.getConfigItemForPlayer(path, player)
                set(player, item)
            } catch (e: Exception) {
                plugin.logger.warning("[cw-hub] Failed to load hotbar item '$key': ${e.message}")
            }
        }
    }

    fun toggleVisibility(player: Player) {
        // cooldown is checked by caller (listener) to avoid double-calling tryUse
        val cfg = plugin.hubConfig
        if (hiddenPlayers.contains(player.uniqueId)) {
            hiddenPlayers.remove(player.uniqueId)
            plugin.server.onlinePlayers.forEach { player.showPlayer(plugin, it) }
            player.send(cfg.get("visibility-on", player))
        } else {
            hiddenPlayers.add(player.uniqueId)
            plugin.server.onlinePlayers.forEach { player.hidePlayer(plugin, it) }
            player.send(cfg.get("visibility-off", player))
        }
        // Update visibility item in player's inventory
        updateVisibilityItem(player)
    }

    private fun updateVisibilityItem(player: Player) {
        val cfg = plugin.hubConfig
        val hotbarSection = cfg.config.getConfigurationSection("hotbar") ?: return
        
        // Find visibility-on and visibility-off items
        val visibilityOnPath = "hotbar.visibility-on"
        val visibilityOffPath = "hotbar.visibility-off"
        
        val itemToSet = if (isPlayerHidden(player)) {
            cfg.getConfigItemForPlayer(visibilityOffPath, player)
        } else {
            cfg.getConfigItemForPlayer(visibilityOnPath, player)
        }
        
        set(player, itemToSet)
    }

    fun handleJoin(player: Player) {
        hiddenPlayers.forEach { uuid -> plugin.server.getPlayer(uuid)?.hidePlayer(plugin, player) }
    }

    fun isPlayerHidden(player: Player): Boolean = hiddenPlayers.contains(player.uniqueId)

    /**
     * Try use a named action (per-item cooldown). Returns true if allowed.
     * @param player target player
     * @param action action key, e.g. "visibility", "selector", "book", "help"
     * @param fallbackMs fallback cooldown in millis if config not present
     */
    fun tryUse(player: Player, action: String, fallbackMs: Long = 3_000L): Boolean {
        val now = System.currentTimeMillis()
        val per = lastUse.getOrPut(player.uniqueId) { mutableMapOf() }
        val last = per[action] ?: 0L
        val cfgSec = plugin.hubConfig.getHotbarCooldownSeconds(action)
        val cooldownMs = (cfgSec * 1000.0).toLong().takeIf { it > 0 } ?: fallbackMs
        if (now - last < cooldownMs) {
            val leftMs = cooldownMs - (now - last)
            val leftSec = leftMs.toDouble() / 1000.0
            val fmt = String.format(java.util.Locale.US, "%.2f", leftSec)
            // use message from config if present
            val msgComponent = plugin.hubConfig.get("cooldown", null, "{time}" to fmt)
            player.sendMessage(msgComponent)
            return false
        }
        per[action] = now
        return true
    }

    fun cooldownLeft(player: Player, action: String): Long {
        val now = System.currentTimeMillis()
        val per = lastUse[player.uniqueId] ?: return 0L
        val last = per[action] ?: return 0L
        val cfgMs = (plugin.hubConfig.getHotbarCooldownSeconds(action) * 1000.0).toLong()
        return (cfgMs - (now - last)).coerceAtLeast(0L)
    }

    private fun set(player: Player, item: ConfigItem) {
        if (item.slot in 0..8) player.inventory.setItem(item.slot, item.item)
    }
}
