package com.danidipp.dippgen.Commands

import com.danidipp.dippgen.Plugin
import org.bukkit.Bukkit
import org.bukkit.command.CommandExecutor
import org.bukkit.command.TabCompleter

class AutopickupCommand : ICommandImpl {
    override val name: String = "autopickup"

    override val executor: CommandExecutor = CommandExecutor { sender, _, _, args ->
        if (args.isEmpty()) {
            return@CommandExecutor false
        }
        if (args.size == 2 && !args[1].matches(Regex("\\d+"))) {
            return@CommandExecutor false
        }

        val playerName = args[0]
        val seconds = args.getOrNull(1)?.toIntOrNull() ?: 10
        val player = sender.server.getPlayer(playerName) ?: return@CommandExecutor false

        // On the main thread, where pickups read the map. The delay must be at least one tick.
        val ticks = (seconds * 20L).coerceAtLeast(1L)
        val task = Bukkit.getGlobalRegionScheduler().runDelayed(Plugin.plugin, {
            Plugin.plugin.autoPickup.remove(player)
        }, ticks)

        // A renewed pickup replaces the earlier timer, which would otherwise end it too soon.
        Plugin.plugin.autoPickup.put(player, task)?.cancel()
        true
    }

    override val tabCompleter: TabCompleter? = null
}
