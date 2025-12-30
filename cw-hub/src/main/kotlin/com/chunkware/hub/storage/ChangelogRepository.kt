package com.chunkware.hub.storage

import com.chunkware.hub.HubPlugin
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import kotlinx.coroutines.withContext
import com.chunkware.api.core.scheduler.Async

class ChangelogRepository(private val plugin: HubPlugin) {
    private val dbFile: File = File(plugin.dataFolder, "changelog.db")
    private val jdbcUrl = "jdbc:sqlite:${dbFile.absolutePath.replace('\\','/') }"

    init {
        if (!plugin.dataFolder.exists()) plugin.dataFolder.mkdirs()
        DriverManager.getConnection(jdbcUrl).use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS seen_changelog (
                        player_name TEXT PRIMARY KEY,
                        version TEXT
                    )
                    """.trimIndent()
                )
            }
        }
    }

    private fun connection(): Connection = DriverManager.getConnection(jdbcUrl)

    fun getSeenVersion(playerName: String): String? {
        val key = playerName.lowercase()
        connection().use { conn ->
            conn.prepareStatement("SELECT version FROM seen_changelog WHERE player_name = ?").use { ps ->
                ps.setString(1, key)
                ps.executeQuery().use { rs ->
                    return if (rs.next()) rs.getString("version") else null
                }
            }
        }
    }

    fun markSeen(playerName: String, version: String) {
        val key = playerName.lowercase()
        connection().use { conn ->
            conn.prepareStatement(
                "REPLACE INTO seen_changelog (player_name, version) VALUES (?, ?)"
            ).use { ps ->
                ps.setString(1, key)
                ps.setString(2, version)
                ps.executeUpdate()
            }
        }
    }

    // Async helpers (call from coroutines off main thread via plugin.Async)
    suspend fun getSeenVersionAsync(playerName: String): String? {
        return withContext(plugin.Async) {
            getSeenVersion(playerName)
        }
    }

    suspend fun markSeenAsync(playerName: String, version: String) {
        return withContext(plugin.Async) {
            markSeen(playerName, version)
        }
    }

    fun clearSeen(playerName: String) {
        val key = playerName.lowercase()
        connection().use { conn ->
            conn.prepareStatement("DELETE FROM seen_changelog WHERE player_name = ?").use { ps ->
                ps.setString(1, key)
                ps.executeUpdate()
            }
        }
    }

    suspend fun clearSeenAsync(playerName: String) {
        return withContext(plugin.Async) {
            clearSeen(playerName)
        }
    }
}
