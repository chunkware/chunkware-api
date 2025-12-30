package com.chunkware.hub

import com.chunkware.api.command.CommandManager
import com.chunkware.api.core.scheduler.cancelScope
import com.chunkware.api.gui.GuiListener
import com.chunkware.hub.command.HubCommand
import com.chunkware.hub.config.HubConfig
import com.chunkware.hub.gui.GuiManager
import com.chunkware.hub.listener.AuthMeListener
import com.chunkware.hub.listener.HubListener
import com.chunkware.hub.manager.*
import org.bukkit.plugin.java.JavaPlugin

class HubPlugin : JavaPlugin() {
    lateinit var hubConfig: HubConfig
    lateinit var hotbarManager: HotbarManager
    lateinit var bookManager: BookManager
    lateinit var changelogRepository: com.chunkware.hub.storage.ChangelogRepository
    lateinit var guiManager: GuiManager

    override fun onEnable() {
        GuiListener.register(this)

        hubConfig = HubConfig(this)
        hubConfig.reload() // Ręczne wywołanie po inicjalizacji
        hotbarManager = HotbarManager(this)
        changelogRepository = com.chunkware.hub.storage.ChangelogRepository(this)
        bookManager = BookManager(this)
        guiManager = GuiManager(this)

        bookManager.reloadBook()

        CommandManager(this).register(HubCommand(this))
        server.pluginManager.registerEvents(HubListener(this), this)
        server.pluginManager.registerEvents(AuthMeListener(this), this)
    }

    override fun onDisable() {
        cancelScope()
    }
}
