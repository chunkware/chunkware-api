package com.chunkware.hub.command

import com.chunkware.api.command.*
import com.chunkware.api.core.util.send
import com.chunkware.api.core.scheduler.launchAsync
import com.chunkware.hub.HubPlugin
import org.bukkit.entity.Player

class HubCommand(private val plugin: HubPlugin) : CommandBase() {
        override val info =
            CommandInfo(
                name = "cwhub",
                permission = null,
                usage = "/cwhub",
                aliases = listOf("hubadmin")
            )

    override fun execute(ctx: CommandContext) {
        val cfg = plugin.hubConfig

        val sender = ctx.sender
        val isAdmin = sender.hasPermission("cw.hub.admin")
        val isUser = sender.hasPermission("cw.hub.use")

        if (ctx.args.isEmpty()) {
            sender.send("&eDostępne podkomendy:")
            if (isAdmin) {
                sender.send(" &6/cwhub reload &7- &fPrzeładuj konfigurację i książkę")
                sender.send(" &6/cwhub spawn &7- &fTeleportuj się na spawn")
                sender.send(" &6/cwhub setspawn &7- &fUstaw spawn (gracz)")
                sender.send(" &6/cwhub auth &7- &fTeleportuj się na auth")
                sender.send(" &6/cwhub setauth &7- &fUstaw auth (gracz)")
                sender.send(" &6/cwhub inv [gracz] &7- &fPrzywróć hotbar gracza")
                sender.send(" &6/cwhub help &7- &fPokaż tę pomoc")
            }
            if (isUser || isAdmin) {
                sender.send(" &6/cwhub menu <nazwa> &7- &fOtwórz GUI z config.yml (guis.<nazwa>)")
                sender.send(" &6/cwhub changelog &7- &fOtwórz changelog")
            }
            return
        }

        when (ctx.args[0].lowercase()) {
            "setspawn" -> {
                if (!isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.admin)")
                if (!ctx.isPlayer) return
                cfg.setSpawn(ctx.player.location)
                ctx.player.send(cfg.get("spawn-set"))
            }
            "spawn" -> {
                if (!isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.admin)")
                if (!ctx.isPlayer) return
                cfg.spawnLocation?.let { ctx.player.teleport(it) }
                        ?: ctx.player.send(cfg.get("spawn-none"))
            }
            "setauth" -> {
                if (!isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.admin)")
                if (!ctx.isPlayer) return
                cfg.setAuth(ctx.player.location)
                ctx.player.send(cfg.get("auth-set"))
            }
            "auth" -> {
                if (!isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.admin)")
                if (!ctx.isPlayer) return
                cfg.authLocation?.let { ctx.player.teleport(it) } ?: ctx.player.send(cfg.get("auth-none"))
            }
            "reload" -> {
                if (!isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.admin)")
                cfg.reload()
                plugin.bookManager.reloadBook()
                ctx.sender.send(cfg.get("reload"))
            }
            "menu" -> {
                if (!isUser && !isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.use)")
                if (ctx.args.size < 2) {
                    return ctx.reply("&cUżycie: /cwhub menu <nazwa>")
                }
                if (!ctx.isPlayer) {
                    ctx.sender.send(cfg.get("only_players"))
                    return
                }
                val guiName = ctx.args[1]
                plugin.guiManager.openGui(ctx.player, guiName)
            }
            "changelog" -> {
                if (ctx.args.size >= 2 && isAdmin) {
                    when (ctx.args[1].lowercase()) {
                        "markseen" -> {
                            if (ctx.args.size < 4) {
                                return ctx.reply("&cUżycie: /cwhub changelog markseen <player> <version>")
                            }
                            val playerName = ctx.args[2]
                            val version = ctx.args[3]
                            plugin.launchAsync {
                                plugin.changelogRepository.markSeenAsync(playerName, version)
                                ctx.reply("&aZaznaczono changelog $version jako przeczytany dla $playerName.")
                            }
                        }
                        "clear" -> {
                            if (ctx.args.size < 3) {
                                return ctx.reply("&cUżycie: /cwhub changelog clear <player>")
                            }
                            val playerName = ctx.args[2]
                            plugin.launchAsync {
                                plugin.changelogRepository.clearSeenAsync(playerName)
                                ctx.reply("&aWyczyszczono wpis changelogu dla $playerName.")
                            }
                        }
                        else -> ctx.reply("&cNieznana podkomenda changelog: ${ctx.args[1]}")
                    }
                    return
                }
                if (!isUser && !isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.use)")
                if (!ctx.isPlayer) {
                    ctx.sender.send(cfg.get("only_players"))
                    return
                }
                // Try to open changelog GUI if it exists, otherwise open book
                val changelogGuiExists = cfg.config.contains("guis.changelog")
                if (changelogGuiExists) {
                    try {
                        plugin.guiManager.openGui(ctx.player, "changelog")
                    } catch (ex: Exception) {
                        plugin.bookManager.openBook(ctx.player, force = true)
                    }
                } else {
                    // No GUI, open book directly
                    plugin.bookManager.openBook(ctx.player, force = true)
                }
            }
            "inv" -> {
                if (!isAdmin) return ctx.reply("&cNie masz uprawnień (cw.hub.admin)")
                val target =
                        if (ctx.args.size > 1) ctx.resolve<Player>(1)
                        else if (ctx.isPlayer) ctx.player else return
                plugin.hotbarManager.setupInventory(target)
                ctx.sender.send(cfg.get("inventory-restored", null, "{player}" to target.name))
            }
        }
    }

    override fun tabComplete(ctx: CommandContext): List<String> {
        val allSubs = listOf("reload", "spawn", "setspawn", "setauth", "auth", "menu", "inv", "changelog", "help")
        val sender = ctx.sender
        val isAdmin = sender.hasPermission("cw.hub.admin")
        val isUser = sender.hasPermission("cw.hub.use")
        val subs = allSubs.filter {
            when (it) {
                "reload", "spawn", "setspawn", "setauth", "auth", "inv", "help" -> isAdmin
                "menu", "changelog" -> isUser || isAdmin
                else -> false
            }
        }
        if (ctx.args.isEmpty()) return subs
        val arg0 = ctx.args[0]
        if (ctx.args.size == 1) {
            return subs.filter { it.startsWith(arg0, ignoreCase = true) }
        }

        when (arg0.lowercase()) {
            "menu" -> {
                val section = plugin.hubConfig.config.getConfigurationSection("guis")
                val names = section?.getKeys(false)?.toList() ?: emptyList()
                val prefix = ctx.args[1]
                return names.filter { it.startsWith(prefix, ignoreCase = true) }
            }
            "inv" -> {
                val prefix = ctx.args[1]
                return plugin.server.onlinePlayers.map { it.name }
                        .filter { it.startsWith(prefix, ignoreCase = true) }
            }
        }

        return emptyList()
    }
}
