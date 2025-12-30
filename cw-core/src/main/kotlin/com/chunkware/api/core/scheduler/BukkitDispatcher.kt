package com.chunkware.api.core.scheduler

import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

class BukkitDispatcher(private val plugin: JavaPlugin, private val async: Boolean) :
        CoroutineDispatcher() {

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        if (async) {
            // Wątek poboczny (Bazy danych, I/O)
            plugin.server.scheduler.runTaskAsynchronously(plugin, block)
        } else {
            // Wątek główny (Minecraft API)
            // Optymalizacja: jeśli już jesteśmy na głównym, wykonaj od razu
            if (Bukkit.isPrimaryThread()) {
                block.run()
            } else {
                plugin.server.scheduler.runTask(plugin, block)
            }
        }
    }
}
