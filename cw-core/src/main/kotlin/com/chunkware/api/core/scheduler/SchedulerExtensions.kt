package com.chunkware.api.core.scheduler

import java.util.logging.Level
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.*
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

private val pluginScopes = mutableMapOf<JavaPlugin, CoroutineScope>()

/** Pobiera Scope (zakres życia zadań) dla pluginu. */
val JavaPlugin.scope: CoroutineScope
    get() =
            pluginScopes.getOrPut(this) {
                val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
                    Bukkit.getLogger().severe("[cw-api] Błąd w Coroutine: ${throwable.message}")
                    Bukkit.getLogger()
                            .log(Level.SEVERE, "[cw-api] Exception in Coroutine", throwable)
                }
                // SupervisorJob - błąd jednego zadania nie ubija innych
                CoroutineScope(SupervisorJob() + BukkitDispatcher(this, false) + exceptionHandler)
            }

/** Kontekst ASYNC (do ciężkich zadań). */
val JavaPlugin.Async: CoroutineContext
    get() = BukkitDispatcher(this, true)

/** Kontekst SYNC (do Bukkit API). */
val JavaPlugin.Sync: CoroutineContext
    get() = BukkitDispatcher(this, false)

fun JavaPlugin.launch(block: suspend CoroutineScope.() -> Unit): Job {
    return this.scope.launch(block = block)
}

fun JavaPlugin.launchAsync(block: suspend CoroutineScope.() -> Unit): Job {
    return this.scope.launch(this.Async, block = block)
}

/** Wywołaj to w onDisable()! */
fun JavaPlugin.cancelScope() {
    pluginScopes[this]?.cancel()
    pluginScopes.remove(this)
}
