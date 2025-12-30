package com.chunkware.api.gui

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.plugin.java.JavaPlugin

class GuiListener : Listener {

    @EventHandler
    fun onClick(event: InventoryClickEvent) {
        // Sprawdzamy, czy kliknięte inventory należy do naszego systemu
        val holder = event.inventory.holder

        if (holder is GuiWindow) {
            // Przekazujemy obsługę do konkretnego okna
            holder.handleClick(event)
        }
    }

    // Metoda pomocnicza do rejestracji w pluginie
    companion object {
        fun register(plugin: JavaPlugin) {
            plugin.server.pluginManager.registerEvents(GuiListener(), plugin)
        }
    }
}