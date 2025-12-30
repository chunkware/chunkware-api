package com.chunkware.api.core.util

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta
import java.util.UUID
import org.bukkit.Bukkit
import com.destroystokyo.paper.profile.ProfileProperty
import com.destroystokyo.paper.profile.PlayerProfile

class ItemBuilder(material: Material) {

    private val itemStack: ItemStack = ItemStack(material)
    private val meta = itemStack.itemMeta

    fun name(name: String): ItemBuilder {
        // Domyślnie wyłączamy kursywę w nazwach przedmiotów
        meta.displayName(name.md().decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE))
        return this
    }

    fun lore(vararg lines: String): ItemBuilder {
        meta.lore(lines.toList().toComponents().map { it.decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE) })
        return this
    }

    fun lore(lines: List<String>): ItemBuilder {
        meta.lore(lines.toComponents().map { it.decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE) })
        return this
    }

    fun amount(amount: Int): ItemBuilder {
        itemStack.amount = amount
        return this
    }

    fun enchant(enchantment: Enchantment, level: Int): ItemBuilder {
        meta.addEnchant(enchantment, level, true)
        return this
    }

    fun glow(): ItemBuilder {
        meta.addEnchant(Enchantment.UNBREAKING, 1, true)
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS)
        return this
    }

    fun flags(vararg flags: ItemFlag): ItemBuilder {
        meta.addItemFlags(*flags)
        return this
    }

    /**
     * NOWOŚĆ: Ustawia Item Model używając NamespacedKey.
     * Zastępuje stare CustomModelData (int).
     * @param key np. "minecraft:stick" lub "oraxen:custom_sword"
     */
    fun model(key: String): ItemBuilder {
        // Najpierw spróbuj z fromString, ale dajemy też fallbacki na formaty bez namespace
        var namespacedKey: NamespacedKey? = null

        try {
            namespacedKey = NamespacedKey.fromString(key)
        } catch (ignored: Exception) {
            // fromString może rzucić jeśli format jest zupełnie niepoprawny
        }

        if (namespacedKey == null) {
            // Spróbujemy bez cudzysłowów/spacji
            val cleaned = key.trim().removeSurrounding("\"", "\"")

            if (cleaned.contains(':')) {
                val parts = cleaned.split(':', limit = 2)
                if (parts.size == 2) {
                    try {
                        namespacedKey = NamespacedKey(parts[0], parts[1])
                    } catch (ignored: Exception) {
                    }
                }
            } else {
                // Brak namespace -> traktujemy jako minecraft:key
                try {
                    namespacedKey = NamespacedKey.minecraft(cleaned)
                } catch (ignored: Exception) {
                }
            }
        }

        if (namespacedKey != null) {
            // Ustawiamy model itemu (Paper 1.21.2+)
            meta.itemModel = namespacedKey
        } else {
            // Opcjonalnie: logowanie błędu, że klucz jest niepoprawny
            println("[cw-api] Błąd: '$key' nie jest poprawnym NamespacedKey!")
        }
        return this
    }

    fun build(): ItemStack {
        // Ukrywamy atrybuty i enchanty domyślnie (statystyki, enchanty itp.)
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS)
        itemStack.itemMeta = meta
        return itemStack
    }

    /**
     * Ustawia teksturę na player-head przez wstrzyknięcie GameProfile (base64 texture).
     * Działa jako fallback dla Paper/Bukkit implementacji.
     */
    fun skullTexture(base64: String): ItemBuilder {
        if (meta is SkullMeta) {
            val skullMeta = meta as SkullMeta

            try {
                // Użyj Paper/Bukkit PlayerProfile API
                val profile: PlayerProfile = Bukkit.createProfile(UUID.randomUUID(), null)

                // Ustaw właściwość textures (wartość base64)
                profile.setProperty(ProfileProperty("textures", base64))

                // Przypisz profil do meta (Paper: setPlayerProfile)
                skullMeta.setPlayerProfile(profile)
                itemStack.itemMeta = skullMeta
            } catch (e: Exception) {
                // Nie przerywamy buildera przy błędzie w ustawianiu tekstury
                println("[cw-api] Nie udało się ustawić skull texture: ${e.message}")
            }
        }
        return this
    }
}