package com.chunkware.hub.manager

import com.chunkware.api.core.util.md
import com.chunkware.api.core.util.send
import com.chunkware.hub.HubPlugin
import net.kyori.adventure.inventory.Book
import net.kyori.adventure.text.Component
import com.chunkware.api.core.scheduler.launchAsync
import com.chunkware.api.core.scheduler.Sync
import kotlinx.coroutines.withContext
import org.bukkit.Sound
import org.bukkit.entity.Player

class BookManager(private val plugin: HubPlugin) {
    // UUID -> timestamp when book was first opened (in millis)
    val pendingReaders = mutableMapOf<java.util.UUID, Long>()
    private var cachedBook: Book? = null
    private var changelogVersion: String? = null

    fun getChangelogVersion(): String? = changelogVersion

    fun reloadBook() {
        val pages = mutableListOf<Component>()
        val section = plugin.hubConfig.config.getConfigurationSection("changelog.entries") ?: return

        // current changelog version from config (optional)
        changelogVersion = plugin.hubConfig.config.getString("changelog.version")

        // Spis treści
        val index = Component.text().append(plugin.hubConfig.get("book-title"))
        val contentPages = mutableListOf<Component>()
        var pageCount = 2

        for (date in section.getKeys(false)) {
            val text = section.getString(date) ?: continue
            index.append("\n&8- &7[$date](change_page=$pageCount)".md()) // Link do strony

            // Podział stron (separator: ---)
            val parts = text.split("---")
            parts.forEach { part ->
                val pageContent =
                        Component.text()
                                .append("&0$part".md())
                                .build()
                contentPages.add(pageContent)
                pageCount++
            }
        }

        pages.add(index.build())
        pages.addAll(contentPages)
        cachedBook = Book.book("Changelog".md(), "ChunkWare".md(), pages)
    }

    fun openBook(player: Player, force: Boolean) {
        // If changelog version is configured and this is not a forced open,
        // skip opening if the player already saw the same version.
        val version = changelogVersion
        if (!force && version != null) {
            // Perform DB check off the main thread
            plugin.launchAsync {
                val seen = try {
                    plugin.changelogRepository.getSeenVersionAsync(player.name)
                } catch (e: Exception) {
                    null
                }
                if (seen == version) return@launchAsync

                // Open book on sync context
                withContext(plugin.Sync) {
                    if (cachedBook == null) reloadBook()
                    cachedBook?.let {
                        player.openBook(it)
                        if (!pendingReaders.containsKey(player.uniqueId)) {
                            pendingReaders[player.uniqueId] = System.currentTimeMillis()
                        }
                    }
                }
            }
            return
        }

        if (cachedBook == null) reloadBook()
        // Open the book and mark as pending reader so we can detect when they finish reading
        cachedBook?.let {
            player.openBook(it)
            if (!pendingReaders.containsKey(player.uniqueId)) {
                pendingReaders[player.uniqueId] = System.currentTimeMillis()
            }
        }
    }

    fun hasReadEnough(player: Player): Boolean {
        val startTime = pendingReaders[player.uniqueId] ?: return true
        return (System.currentTimeMillis() - startTime) >= 2000
    }

    fun markRead(player: Player) {
        pendingReaders.remove(player.uniqueId)
        // Mark seen in DB for changelog version (if configured)
        val version = changelogVersion
        if (version != null) {
            try {
                // write asynchronously
                plugin.launchAsync {
                    try {
                        plugin.changelogRepository.markSeenAsync(player.name, version)
                    } catch (_: Exception) {
                    }
                }
            } catch (_: Exception) {
                // ignore
            }
        }
    }

    fun onPrematureClose(player: Player) {
        if (!hasReadEnough(player)) {
            player.teleport(plugin.hubConfig.spawnLocation ?: player.location)
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f)
            player.send(plugin.hubConfig.get("book-force-read"))
            openBook(player, force = false) // Reopen without resetting timer
        } else {
            markRead(player)
        }
    }
}
