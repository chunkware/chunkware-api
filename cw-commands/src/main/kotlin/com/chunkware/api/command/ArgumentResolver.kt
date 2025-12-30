package com.chunkware.api.command.args

import org.bukkit.command.CommandSender

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
/**
 * Interfejs dla klas, które potrafią zamienić String (argument) na konkretny Obiekt.
 * @param T Typ obiektu (np. Player, Int, Material)
 */
interface ArgumentResolver<T> {
    /**
     * Próbuje sparsować argument.
     * @param arg Tekst wpisany przez gracza
     * @param sender Kto wpisał komendę (przydatne np. przy @p)
     * @return Obiekt typu T lub null, jeśli nie udało się sparsować
     */
    fun resolve(arg: String, sender: CommandSender): T?

    /**
     * Wiadomość błędu, gdy parsowanie się nie uda.
     */
    fun getErrorMessage(arg: String): String = "&cNie znaleziono: &e$arg"
}


// Resolver Gracza
class PlayerResolver : ArgumentResolver<Player> {
    override fun resolve(arg: String, sender: CommandSender): Player? {
        return Bukkit.getPlayer(arg)
    }
    override fun getErrorMessage(arg: String): String = "&cGracz &e$arg &cnie jest online!"
}

// Resolver Liczby całkowitej
class IntResolver : ArgumentResolver<Int> {
    override fun resolve(arg: String, sender: CommandSender): Int? {
        return arg.toIntOrNull()
    }
    override fun getErrorMessage(arg: String): String = "&e$arg &cnie jest poprawną liczbą!"
}

// Resolver Materiału (do itemów)
class MaterialResolver : ArgumentResolver<Material> {
    override fun resolve(arg: String, sender: CommandSender): Material? {
        return Material.matchMaterial(arg)
    }
    override fun getErrorMessage(arg: String): String = "&cNieznany materiał: &e$arg"
}