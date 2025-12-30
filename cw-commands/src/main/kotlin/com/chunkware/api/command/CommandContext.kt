package com.chunkware.api.command

import com.chunkware.api.command.args.ArgumentRegistry
import com.chunkware.api.core.util.send
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class CommandContext(
    val sender: CommandSender,
    val label: String,
    val args: List<String>
) {
    val isPlayer: Boolean get() = sender is Player
    val player: Player get() = sender as Player

    fun arg(index: Int): String? {
        return args.getOrNull(index)
    }

    fun argAsInt(index: Int): Int? {
        return args.getOrNull(index)?.toIntOrNull()
    }

    fun argAsDouble(index: Int): Double? {
        return args.getOrNull(index)?.toDoubleOrNull()
    }

    fun reply(message: String) = sender.send(message)

    inline fun <reified T : Any> resolve(index: Int): T {
        val argString = args.getOrNull(index)

        if (argString == null) {
            reply("&cBrakuje argumentu numer ${index + 1}!")
            throw CommandExitException()
        }

        val resolver = ArgumentRegistry.get(T::class) ?: // To błąd programisty (API), nie gracza
        throw RuntimeException("Brak resolvera dla typu ${T::class.simpleName}")

        // 3. Spróbuj sparsować
        val result = resolver.resolve(argString, sender)

        if (result == null) {
            // 4. Wyślij błąd do gracza i przerwij
            reply(resolver.getErrorMessage(argString))
            throw CommandExitException()
        }

        return result
    }

    fun hasArgs(count: Int): Boolean {
        return args.size >= count
    }
}

class CommandExitException : RuntimeException()