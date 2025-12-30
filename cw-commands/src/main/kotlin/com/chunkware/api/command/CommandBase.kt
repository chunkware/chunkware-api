package com.chunkware.api.command

import com.chunkware.api.core.util.send
import org.bukkit.Bukkit
import java.util.logging.Level
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

abstract class CommandBase : CommandExecutor, TabCompleter {

    abstract val info: CommandInfo

    abstract fun execute(ctx: CommandContext)

    open fun tabComplete(ctx: CommandContext): List<String> = emptyList()

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (info.playerOnly && sender !is Player) {
            sender.send("&4Ta komenda jest dostępna tylko dla graczy!")
            return true
        }

        if (info.permission != null && !sender.hasPermission(info.permission!!)) {
            sender.send("&4Nie masz uprawnień do tej komendy! &7(${info.permission})")
            return true
        }

        val context = CommandContext(sender, label, args.toList())

        try {
            execute(context)
        } catch (e: CommandExitException) {
            return true
        } catch (e: Exception) {
            sender.send("&cWystąpił krytyczny błąd podczas wykonywania komendy.")
            Bukkit.getLogger().log(Level.SEVERE, "[cw-commands] Exception while executing command: ${e.message}", e)
        }

        return true
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): List<String>? {
        if (info.permission != null && !sender.hasPermission(info.permission!!)) {
            return emptyList()
        }

        val context = CommandContext(sender, label, args.toList())
        return tabComplete(context)
    }
}