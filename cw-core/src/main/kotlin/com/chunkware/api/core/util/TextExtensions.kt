package com.chunkware.api.core.util

import de.themoep.minedown.adventure.MineDown
import net.kyori.adventure.text.Component
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

fun String.toComponent(): Component {
    return MineDown(this).toComponent()
}

fun String.md(): Component = this.toComponent()

fun List<String>.toComponents(): List<Component> {
    return this.map { it.toComponent() }
}

fun CommandSender.send(message: String) {
    this.sendMessage(message.toComponent())
}

fun Player.send(message: String) {
    this.sendMessage(message.toComponent())
}

// Overloads to send already-prepared Components via our API
fun CommandSender.send(component: Component) {
    this.sendMessage(component)
}

fun Player.send(component: Component) {
    this.sendMessage(component)
}