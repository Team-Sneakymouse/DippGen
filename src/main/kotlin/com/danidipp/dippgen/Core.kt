package com.danidipp.dippgen

import com.danidipp.dippgen.Commands.InfoCommand
import com.danidipp.dippgen.Events.BreedAnimalsFlag
import com.sk89q.worldguard.WorldGuard
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class Plugin : JavaPlugin() {
    companion object {
        lateinit var plugin: Plugin
            private set

        val LOG_PREFIX: Component = Component.text("[", NamedTextColor.GRAY)
            .append(Component.text("DIPP", NamedTextColor.AQUA))
            .append(Component.text("] ", NamedTextColor.GRAY))
    }

    var autoPickup: MutableMap<Player, ScheduledTask> = mutableMapOf()

    override fun onLoad() {
        logger.info("Plugin is Loading!")
        runCatching {
            WorldGuard.getInstance().flagRegistry.register(BreedAnimalsFlag.breedAnimalsFlag)
        }.onFailure {
            logger.warning("Failed to register the breed-animals WorldGuard flag: ${it.message}")
        }
    }

    override fun onEnable() {
        plugin = this
        autoPickup = mutableMapOf()

        logger.info("Plugin is Starting!")

        var count = AutoRegistrar.registerCommands(this)
        logger.info("Registered $count commands/listeners")

        Bukkit.getScheduler().runTaskLater(this, Runnable {
            val infoCommand = InfoCommand()
            getCommand("info")?.apply {
                setExecutor(infoCommand.executor)
                tabCompleter = infoCommand.tabCompleter
            }
        }, 1L)

        count = AutoRegistrar.registerEvents(this)
        logger.info("Registered $count events")

    }

    override fun onDisable() {
        logger.info("Plugin is Disabling!")
    }

    fun sendDiscord(message: String) {
        val webhook = config.getString("discord_webhook")
        if (webhook.isNullOrBlank()) {
            logger.warning("No Discord webhook configured")
            return
        }

        Bukkit.getScheduler().runTaskAsynchronously(this, Runnable {
            runCatching {
                DiscordWebhook.sendWebhook(webhook, message)
            }.onFailure {
                logger.warning("Failed to send Discord message: ${it.message}")
            }
        })
    }
}
