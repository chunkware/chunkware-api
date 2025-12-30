package com.chunkware.api.command

import org.bukkit.command.Command
import org.bukkit.command.CommandSender

class DynamicCommand(
    private val handler: CommandBase
) : Command(
    handler.info.name,
    handler.info.description,
    handler.info.usage,
    handler.info.aliases
) {

    init {
        handler.info.permission?.let { this.permission = it }
    }

    override fun execute(sender: CommandSender, commandLabel: String, args: Array<out String>): Boolean {
        return handler.onCommand(sender, this, commandLabel, args)
    }

    override fun tabComplete(
        sender: CommandSender,
        alias: String,
        args: Array<out String>
    ): List<String> {
        return handler.onTabComplete(sender, this, alias, args) ?: emptyList()
    }
}