package com.chunkware.api.config

import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.logging.Level
import org.bukkit.Bukkit

/**
 * Bazowa klasa dla każdego pliku konfiguracyjnego.
 * Obsługuje tworzenie, ładowanie i zapisywanie plików YAML.
 */
abstract class ConfigurationBase(
    protected val plugin: JavaPlugin,
    val fileName: String
) {
    private val file = File(plugin.dataFolder, fileName)
    var config: YamlConfiguration = YamlConfiguration.loadConfiguration(file)
        private set

    init {
        saveDefault()
    }

    /**
     * Przeładowuje konfigurację z dysku.
     */
    fun reload() {
        try {
            if (!file.exists()) {
                saveDefault()
            }
            config = YamlConfiguration.loadConfiguration(file)

            // Hook dla klas potomnych (np. żeby zaktualizować cache zmiennych)
            onReload()
        } catch (e: Exception) {
            Bukkit.getLogger().log(Level.SEVERE, "Błąd podczas przeładowywania pliku: $fileName", e)
        }
    }

    /**
     * Zapisuje obecny stan konfiguracji na dysk.
     */
    fun save() {
        try {
            config.save(file)
        } catch (e: Exception) {
            Bukkit.getLogger().log(Level.SEVERE, "Nie udało się zapisać pliku: $fileName", e)
        }
    }

    /**
     * Tworzy plik z domyślnej zawartości (z resources), jeśli plik nie istnieje.
     */
    private fun saveDefault() {
        if (!file.exists()) {
            // Sprawdzamy czy w .jar istnieje taki plik
            if (plugin.getResource(fileName) != null) {
                plugin.saveResource(fileName, false)
            } else {
                // Jeśli nie ma w jarze, tworzymy pusty
                file.parentFile.mkdirs()
                file.createNewFile()
            }
        }
    }

    /**
     * Metoda do nadpisania. Wykonuje się po każdym reloadzie.
     * Tutaj przypisuj wartości z YAML do pól w klasie.
     */
    open fun onReload() {}
}