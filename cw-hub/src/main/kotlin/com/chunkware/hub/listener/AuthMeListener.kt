package com.chunkware.hub.listener

import com.chunkware.api.core.scheduler.launch
import com.chunkware.hub.HubPlugin
import fr.xephi.authme.events.*
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/**
 * Listener obsługujący eventy z AuthMe Reloaded.
 *
 * Logika teleportacji:
 * - Logowanie/rejestracja/przywrócenie sesji -> teleport na spawn
 * - Wylogowanie/unregister/wejście na serwer (przed logowaniem) -> teleport na auth
 */
class AuthMeListener(private val plugin: HubPlugin) : Listener {

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  fun onLogin(event: LoginEvent) {
    // Gracz zalogował się pomyślnie -> teleport na spawn
    val player = event.player
    val spawnLoc = plugin.hubConfig.spawnLocation

    if (spawnLoc != null) {
      plugin.launch {
        player.teleport(spawnLoc)
        Bukkit.getLogger().info("[cw-hub] Teleportowano ${player.name} na spawn po zalogowaniu")
        // Otwórz changelog po teleportacji (żeby książka nie została zamknięta przez późniejszy teleport)
            try {
              val version = plugin.bookManager.getChangelogVersion()
              val shouldShow = if (version == null) true else plugin.changelogRepository.getSeenVersion(player.name) != version
              if (shouldShow) {
                // Always use the fixed command /cwhub changelog to show changelog
                try {
                  Bukkit.dispatchCommand(player, "cwhub changelog")
                } catch (ex: Exception) {
                  // Fallback to book manager if dispatch fails
                  try {
                    plugin.bookManager.openBook(player, force = false)
                  } catch (ex2: Exception) {
                    Bukkit.getLogger().warning("[cw-hub] Nie udało się otworzyć changelogu dla ${player.name}: ${ex2.message}")
                  }
                }
              }
            } catch (ex: Exception) {
              Bukkit.getLogger().warning("[cw-hub] Błąd przy sprawdzaniu changelogu dla ${player.name}: ${ex.message}")
            }
      }
    } else {
      Bukkit.getLogger()
              .warning(
                      "[cw-hub] Brak ustawionej lokalizacji spawn - nie można teleportować ${player.name}"
              )
    }
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  fun onRegister(event: RegisterEvent) {
    // Gracz zarejestrował się -> teleport na spawn
    val player = event.player
    val spawnLoc = plugin.hubConfig.spawnLocation

    if (spawnLoc != null) {
      plugin.launch {
        player.teleport(spawnLoc)
        Bukkit.getLogger().info("[cw-hub] Teleportowano ${player.name} na spawn po rejestracji")
        try {
          plugin.bookManager.openBook(player, force = false)
        } catch (ex: Exception) {
          Bukkit.getLogger().warning("[cw-hub] Nie udało się otworzyć changelogu dla ${player.name}: ${ex.message}")
        }
      }
    } else {
      Bukkit.getLogger()
              .warning(
                      "[cw-hub] Brak ustawionej lokalizacji spawn - nie można teleportować ${player.name}"
              )
    }
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  fun onSessionRestore(event: RestoreSessionEvent) {
    // Przywrócono sesję gracza (auto-login) -> teleport na spawn
    val player = event.player
    val spawnLoc = plugin.hubConfig.spawnLocation

    if (spawnLoc != null) {
      plugin.launch {
        player.teleport(spawnLoc)
        Bukkit.getLogger()
                .info("[cw-hub] Teleportowano ${player.name} na spawn po przywróceniu sesji")
        try {
          plugin.bookManager.openBook(player, force = false)
        } catch (ex: Exception) {
          Bukkit.getLogger().warning("[cw-hub] Nie udało się otworzyć changelogu dla ${player.name}: ${ex.message}")
        }
      }
    } else {
      Bukkit.getLogger()
              .warning(
                      "[cw-hub] Brak ustawionej lokalizacji spawn - nie można teleportować ${player.name}"
              )
    }
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  fun onLogout(event: LogoutEvent) {
    // Gracz wylogował się -> teleport na auth
    val player = event.player
    val authLoc = plugin.hubConfig.authLocation

    if (authLoc != null) {
      plugin.launch {
        player.teleport(authLoc)
        Bukkit.getLogger().info("[cw-hub] Teleportowano ${player.name} na auth po wylogowaniu")
      }
    } else {
      Bukkit.getLogger()
              .warning(
                      "[cw-hub] Brak ustawionej lokalizacji auth - nie można teleportować ${player.name}"
              )
    }
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  fun onUnregister(event: UnregisterByPlayerEvent) {
    // Gracz wyrejestrował się (usunął konto) -> teleport na auth
    val player = event.player
    val authLoc = plugin.hubConfig.authLocation

    if (authLoc != null) {
      plugin.launch {
        player.teleport(authLoc)
        Bukkit.getLogger().info("[cw-hub] Teleportowano ${player.name} na auth po unregister")
      }
    } else {
      Bukkit.getLogger()
              .warning(
                      "[cw-hub] Brak ustawionej lokalizacji auth - nie można teleportować ${player.name}"
              )
    }
  }

  @EventHandler(priority = EventPriority.MONITOR)
  fun onUnregisterByAdmin(event: UnregisterByAdminEvent) {
    // Admin usunął konto gracza -> jeśli gracz jest online, teleport na auth
    val playerName = event.playerName
    val player = Bukkit.getPlayerExact(playerName)

    if (player != null && player.isOnline) {
      val authLoc = plugin.hubConfig.authLocation
      if (authLoc != null) {
        plugin.launch {
          player.teleport(authLoc)
          Bukkit.getLogger()
                  .info("[cw-hub] Teleportowano ${player.name} na auth po unregister przez admina")
        }
      } else {
        Bukkit.getLogger()
                .warning(
                        "[cw-hub] Brak ustawionej lokalizacji auth - nie można teleportować ${player.name}"
                )
      }
    }
  }
}
