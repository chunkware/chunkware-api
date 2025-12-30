package com.chunkware.api.config

import com.chunkware.api.core.util.ItemBuilder
import com.chunkware.api.core.util.PapiUtils
import org.bukkit.OfflinePlayer
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import org.bukkit.Bukkit
import java.util.logging.Level
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack

// Nowa funkcja: buduje ItemStack z bezpośrednio podanej sekcji
fun getItemStackFromSection(section: ConfigurationSection?, player: OfflinePlayer? = null): ItemStack {
    try {
        if (section == null) {
            // brak sekcji -> zwracamy placeholder
            Bukkit.getLogger().warning("[CW-DEBUG] getItemStackFromSection: provided section is null")
            return ItemStack(Material.BARRIER)
        }

        val materialName = section.getString("material")
        if (materialName == null) {
            Bukkit.getLogger().warning("[CW-WARN] Sekcja '${section.name}' istnieje, ale brakuje 'material'!")
            return ItemStack(Material.BARRIER)
        }

        val resolvedMaterial = Material.matchMaterial(materialName) ?: run {
            Bukkit.getLogger().warning("[CW-WARN] Material.matchMaterial nie znalazł '$materialName' -> fallback STONE")
            Material.STONE
        }

        // 3. Builder
        val builder = ItemBuilder(resolvedMaterial)

        // 4. Nazwa (obsługa PlaceholderAPI jeśli podano gracza)
        section.getString("name")?.let {
            val name = if (player != null) PapiUtils.parse(player, it) else it
            builder.name(name)
        }

        // 5. Lore (obsługa PlaceholderAPI dla listy)
        val lore = section.getStringList("lore")
        if (lore.isNotEmpty()) {
            val parsedLore = if (player != null) PapiUtils.parse(player, lore) else lore
            builder.lore(parsedLore)
        }

        // 6. Ilość
        val amt = section.getInt("amount", 1)
        if (amt <= 0) {
            Bukkit.getLogger().warning("[CW-WARN] Warning: configured amount for '${section.name}' is $amt, using 1 instead")
            builder.amount(1)
        } else {
            builder.amount(amt)
        }

        // 7. Model (NamespacedKey)
        section.getString("model")?.let { builder.model(it) }

        // 7.1 Skull texture (base64) - if provided, try to apply to SkullMeta
        section.getString("skull-texture")?.let { builder.skullTexture(it) }

        // 8. Glow
        if (section.getBoolean("glow")) {
            builder.glow()
        }

        // 9. Enchanty (Paper RegistryAccess)
        val enchantList = section.getStringList("enchantments")

        if (enchantList.isNotEmpty()) {
            // Pobieramy dostęp do rejestru serwera (Paper API)
            val registryAccess = RegistryAccess.registryAccess()
            val enchantRegistry = registryAccess.getRegistry(RegistryKey.ENCHANTMENT)

            enchantList.forEach { line ->
                // Rozdzielamy nazwę i poziom
                val nameRaw = line.substringBeforeLast(':').trim().lowercase()
                val level = line.substringAfterLast(':').trim().toIntOrNull() ?: 1

                // Tworzymy klucz
                val key = if (nameRaw.contains(':')) {
                    val (namespace, key) = nameRaw.split(':', limit = 2)
                    NamespacedKey(namespace, key)
                } else {
                    NamespacedKey.minecraft(nameRaw)
                }

                // Pobieramy Enchantment z rejestru Papera
                val enchant = enchantRegistry.get(key)

                if (enchant != null) {
                    builder.enchant(enchant, level)
                } else {
                    // logujemy brak enchantu jako warning
                    Bukkit.getLogger().warning("[cw-config] Nie znaleziono enchantu: $key")
                }
            }
        }

        // 10. Flagi
        section.getStringList("flags").forEach { flagName ->
            try {
                builder.flags(ItemFlag.valueOf(flagName.uppercase()))
            } catch (_: IllegalArgumentException) {
            }
        }

        val built = builder.build()
        // Jeśli wynikowy item jest AIR, traktujemy to jako błąd parsowania i zwracamy placeholder BARRIER
        if (built.type.isAir) {
            Bukkit.getLogger().warning("[CW-WARN] Built item for section '${section.name}' is AIR — zwracam placeholder BARRIER zamiast pustego itemu")
            return ItemStack(Material.BARRIER)
        }
        return built
    } catch (e: Exception) {
        Bukkit.getLogger().severe("[CW-ERROR] Exception in getItemStackFromSection('${section?.name}'): ${e.message}")
        Bukkit.getLogger().log(Level.SEVERE, "[CW-ERROR] Exception in getItemStackFromSection('${section?.name}')", e)
        return ItemStack(Material.BARRIER)
    }
}

// ZACHOWUJEMY istniejącą rozszerzoną funkcję, delegującą do nowej implementacji\
fun ConfigurationSection.getItem(path: String): ItemStack {
    val section = this.getConfigurationSection(path)
    return getItemStackFromSection(section)
}

fun ConfigurationSection.getItemOrAir(path: String): ItemStack {
    // Kept for backwards-compatibility: return same as getItem (API guarantees non-null placeholder)
    return getItem(path)
}