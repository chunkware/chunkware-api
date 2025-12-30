package com.chunkware.hub.gui

import com.chunkware.api.config.getItemStackFromSection
import com.chunkware.api.core.util.ItemBuilder
import com.chunkware.api.gui.GuiWindow
import com.chunkware.hub.HubPlugin
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player

class GuiManager(private val plugin: HubPlugin) {

    private fun executeCommandsFor(player: Player, commands: List<String>?) {
        if (commands == null) return
        for (cmd in commands) {
            if (cmd.isBlank()) continue
            Bukkit.dispatchCommand(player, cmd)
        }
    }

    fun openGui(player: Player, name: String) {
        val cfg = plugin.hubConfig.config.getConfigurationSection("guis.$name") ?: return
        val gui = GuiWindow(cfg.getInt("rows", 3), cfg.getString("title", name)!!)

        // Tło
        val fillItem = ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build()
        gui.fill(fillItem)

        val itemsSection = cfg.getConfigurationSection("items")
        itemsSection?.getKeys(false)?.forEach { key ->
            val itemSection = itemsSection.getConfigurationSection(key) ?: return@forEach
            val slot = itemSection.getInt("slot")
            val item = getItemStackFromSection(itemSection, player) ?: return@forEach

            // Actions: actions.right_click, actions.left_click, actions.any_click (lists)
            val actionSection = itemSection.getConfigurationSection("actions")
            val right = actionSection?.getStringList("right_click")
            val left = actionSection?.getStringList("left_click")
            val any = actionSection?.getStringList("any_click")

            gui.setItem(slot, item) { event ->
                // close inventory for GUI actions
                player.closeInventory()
                // Execute any_click first then specific
                executeCommandsFor(player, any)
                when (event.click) {
                    org.bukkit.event.inventory.ClickType.LEFT -> executeCommandsFor(player, left)
                    org.bukkit.event.inventory.ClickType.RIGHT -> executeCommandsFor(player, right)
                    else -> {}
                }
            }
        }

        gui.open(player)
    }
}
