package com.chunkware.api.command

import org.bukkit.Bukkit
import org.bukkit.command.CommandMap
import org.bukkit.plugin.java.JavaPlugin
import java.lang.reflect.Field

class CommandManager(private val plugin: JavaPlugin) {

    private val commandMap: CommandMap

    init {
        try {
            val server = Bukkit.getServer()
            val getCommandMap = server.javaClass.getMethod("getCommandMap")
            commandMap = getCommandMap.invoke(server) as CommandMap
        } catch (e: Exception) {
            Bukkit.getLogger().severe("Nie udało się pobrać CommandMap! Komendy nie będą działać.")
            throw RuntimeException("Błąd inicjalizacji CommandManager", e)
        }
    }

    fun register(vararg commands: CommandBase) {
        commands.forEach { commandBase ->
            val dynamicCommand = DynamicCommand(commandBase)

            commandMap.register(plugin.name, dynamicCommand)

        }
    }

    @Suppress("DEPRECATION")
    fun resync() {
        try {
            val server = Bukkit.getServer()
            val syncMethod = server.javaClass.getMethod("syncCommands")
            syncMethod.invoke(server)
        } catch (ignored: Exception) {
        }
    }
}