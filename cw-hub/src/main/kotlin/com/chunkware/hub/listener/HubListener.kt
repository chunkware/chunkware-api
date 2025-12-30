package com.chunkware.hub.listener

import com.chunkware.api.core.scheduler.launch
import com.chunkware.api.core.util.send
import com.chunkware.hub.HubPlugin
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.*

class HubListener(private val plugin: HubPlugin) : Listener {

    /**
     * Execute a built-in or custom action
     * Built-in actions start with underscore: _toggle_players_visibility, _open_gui:name, etc.
     * @param actionTag the config path (e.g., "hotbar.radio") for cooldown lookup
     */
    private fun executeAction(player: Player, action: String, actionTag: String? = null): Boolean {
        // Check cooldown if actionTag is provided
        if (actionTag != null) {
            val cooldownSec = plugin.hubConfig.config.getDouble("$actionTag.cooldown", 0.0)
            if (cooldownSec > 0.0) {
                if (!plugin.hotbarManager.tryUse(player, actionTag, (cooldownSec * 1000).toLong())) {
                    return false
                }
            }
        }

        when {
            action.equals("_toggle_players_visibility", ignoreCase = true) -> {
                plugin.hotbarManager.toggleVisibility(player)
            }
            action.equals("_toggle_players_visibility_on", ignoreCase = true) -> {
                // Show all players
                if (plugin.hotbarManager.isPlayerHidden(player)) {
                    plugin.hotbarManager.toggleVisibility(player)
                }
            }
            action.equals("_toggle_players_visibility_off", ignoreCase = true) -> {
                // Hide all players
                if (!plugin.hotbarManager.isPlayerHidden(player)) {
                    plugin.hotbarManager.toggleVisibility(player)
                }
            }
            action.startsWith("_open_gui:", ignoreCase = true) -> {
                // _open_gui:guiName
                val guiName = action.substring("_open_gui:".length)
                plugin.guiManager.openGui(player, guiName)
            }
            else -> {
                // Regular command
                if (action.isNotBlank()) Bukkit.dispatchCommand(player, action)
            }
        }
        return true
    }

    @EventHandler
    fun onJoin(e: PlayerJoinEvent) {
        val p = e.player
        plugin.hubConfig.authLocation?.let { p.teleport(it) }
        plugin.hotbarManager.setupInventory(p)
        plugin.hotbarManager.handleJoin(p)

        // Jeśli AuthMe jest zainstalowane, AuthMeListener otworzy książkę po teleportacji.
        // W przeciwnym razie otwieramy ją tutaj po krótkim opóźnieniu, aby nie kolidowała z innymi
        // akcjami.
        if (!plugin.server.pluginManager.isPluginEnabled("AuthMe")) {
            plugin.launch {
                // Małe opóźnienie (5 ticków) żeby pewne, że wszystkie teleporty/akcje onJoin się
                // zakończyły
                kotlinx.coroutines.delay(5L * 50L)
                plugin.bookManager.openBook(p, force = false)
            }
        }
    }

    @EventHandler
    fun onInteract(e: PlayerInteractEvent) {
        if (!e.action.isRightClick) return
        val item = e.item ?: return
        // Ignore off-hand to prevent duplicate events
        if (e.hand?.name == "OFF_HAND") return
        val player = e.player

        // If player is operator, in creative mode, or has the bypass permission, allow normal
        // interactions
        val privileged =
                player.isOp ||
                        player.gameMode == GameMode.CREATIVE ||
                        player.hasPermission("cw.hub.bypass")

        // Try to read persistent-data action tag (all hub items have this tag set)
        val pdcKey = org.bukkit.NamespacedKey(plugin, "hotbar_action")
        val actionTag: String? =
                try {
                    item.itemMeta?.persistentDataContainer?.get(
                            pdcKey,
                            org.bukkit.persistence.PersistentDataType.STRING
                    )
                } catch (_: Exception) {
                    null
                }

        // If item has PDC tag, it's a hub item - handle it
        if (actionTag != null) {
            if (!privileged) {
                // Non-privileged players: cancel interaction and execute actions
                e.isCancelled = true
            }

            // Read config section and execute actions
            val section =
                    try {
                        plugin.hubConfig.config.getConfigurationSection(actionTag)
                    } catch (_: Exception) {
                        null
                    }
            if (section != null) {
                val actionsSection = section.getConfigurationSection("actions")
                val any = actionsSection?.getStringList("any_click") ?: emptyList()
                val right = actionsSection?.getStringList("right_click") ?: emptyList()
                val left = actionsSection?.getStringList("left_click") ?: emptyList()

                // Execute any_click
                any.forEach { cmd -> executeAction(player, cmd, actionTag) }

                // Execute based on click type
                when (e.action) {
                    org.bukkit.event.block.Action.RIGHT_CLICK_AIR,
                    org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK -> {
                        right.forEach { cmd -> executeAction(player, cmd, actionTag) }
                    }
                    org.bukkit.event.block.Action.LEFT_CLICK_AIR,
                    org.bukkit.event.block.Action.LEFT_CLICK_BLOCK -> {
                        left.forEach { cmd -> executeAction(player, cmd, actionTag) }
                    }
                    else -> {}
                }

                if (!privileged) {
                    e.isCancelled = true
                }
            }
        } else if (!privileged) {
            // No PDC tag and not privileged - cancel all interactions
            e.isCancelled = true
        }
    }

    @EventHandler
    fun onInventoryClick(e: InventoryClickEvent) {
        if (!e.whoClicked.hasPermission("cw.hub.bypass")) e.isCancelled = true
    }

    @EventHandler
    fun onBlockPlace(e: org.bukkit.event.block.BlockPlaceEvent) {
        val player = e.player
        if (player.hasPermission("cw.hub.bypass")) return
        val item = e.itemInHand ?: return

        // Check if item has hub PDC tag - if so, cancel placement
        val pdcKey = org.bukkit.NamespacedKey(plugin, "hotbar_action")
        val hasHubTag: Boolean =
                try {
                    item.itemMeta?.persistentDataContainer?.get(
                            pdcKey,
                            org.bukkit.persistence.PersistentDataType.STRING
                    ) != null
                } catch (_: Exception) {
                    false
                }

        if (hasHubTag) {
            e.isCancelled = true
        }
    }

    @EventHandler
    fun onDrop(e: PlayerDropItemEvent) {
        if (!e.player.hasPermission("cw.hub.bypass")) e.isCancelled = true
    }

    @EventHandler
    fun onMove(e: PlayerMoveEvent) {
        if (plugin.bookManager.pendingReaders.containsKey(e.player.uniqueId)) {
            if (!plugin.bookManager.hasReadEnough(e.player)) {
                if (e.from.blockX != e.to.blockX || e.from.blockZ != e.to.blockZ) {
                    e.isCancelled = true
                    plugin.bookManager.onPrematureClose(e.player)
                }
            } else {
                plugin.bookManager.markRead(e.player)
            }
        }
    }

    @EventHandler
    fun onInventoryClose(e: org.bukkit.event.inventory.InventoryCloseEvent) {
        val player = e.player as? org.bukkit.entity.Player ?: return
        if (plugin.bookManager.pendingReaders.containsKey(player.uniqueId)) {
            plugin.bookManager.onPrematureClose(player)
        }
    }
}
