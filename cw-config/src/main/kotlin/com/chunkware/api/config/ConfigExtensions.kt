package com.chunkware.api.config

import com.chunkware.api.core.util.toComponent
import net.kyori.adventure.text.Component
import org.bukkit.configuration.ConfigurationSection

/**
 * Pobiera tekst z configu i od razu parsuje go jako MiniMessage.
 * Zwraca pusty komponent, jeśli klucz nie istnieje.
 */
fun ConfigurationSection.getComponent(path: String): Component {
    val text = this.getString(path) ?: return Component.empty()
    return text.toComponent()
}

/**
 * Pobiera tekst z configu, parsuje jako MiniMessage.
 * Jeśli klucz nie istnieje, zwraca podany domyślny tekst.
 */
fun ConfigurationSection.getComponent(path: String, def: String): Component {
    val text = this.getString(path, def) ?: def
    return text.toComponent()
}

/**
 * Pobiera listę stringów i zamienia ją na listę Komponentów.
 */
fun ConfigurationSection.getComponentList(path: String): List<Component> {
    val list = this.getStringList(path)
    return list.map { it.toComponent() }
}