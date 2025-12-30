
package com.chunkware.api.core.util

import me.clip.placeholderapi.PlaceholderAPI
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer

object PapiUtils {

    // Sprawdzamy raz, czy plugin jest załadowany
    private val isPapiEnabled: Boolean by lazy {
        Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")
    }

    /**
     * Bezpieczne parsowanie placeholderów.
     * Jeśli PAPI nie ma na serwerze, zwraca oryginalny tekst.
     */
    fun parse(player: OfflinePlayer?, text: String): String {
        if (!isPapiEnabled) return text
        return PlaceholderAPI.setPlaceholders(player, text)
    }

    /**
     * Wersja dla listy stringów (np. Lore)
     */
    fun parse(player: OfflinePlayer?, list: List<String>): List<String> {
        if (!isPapiEnabled) return list
        return PlaceholderAPI.setPlaceholders(player, list)
    }
}

// Extension function dla wygody: "Tekst %player_name%".parsePapi(player)
fun String.parsePapi(player: OfflinePlayer?): String = PapiUtils.parse(player, this)