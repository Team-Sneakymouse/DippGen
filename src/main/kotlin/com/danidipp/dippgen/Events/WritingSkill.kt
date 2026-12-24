package com.danidipp.dippgen.Events

import net.kyori.adventure.text.TextComponent
import org.bukkit.Bukkit
import org.bukkit.Tag
import org.bukkit.block.Sign
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.SignChangeEvent
import org.bukkit.event.player.PlayerEditBookEvent
import org.bukkit.event.player.PlayerInteractEvent

/** Writing on signs loses custom fonts, and books need permission. Who may edit a sign where is up to SneakyPlots. */
class WritingSkill : Listener {
    @EventHandler
    fun onSignEdit(event: SignChangeEvent) {
        for (i in event.lines().indices) {
            val line = event.line(i) as? TextComponent ?: continue
            event.line(i, line.font(null))
        }
    }

    @EventHandler
    fun onInteract(event: PlayerInteractEvent) {
        val clickedBlock = event.clickedBlock ?: return
        if (!Tag.ALL_SIGNS.isTagged(clickedBlock.type)) return

        val signState = clickedBlock.state as? Sign ?: return
        val side = signState.getTargetSide(event.player)
        for (i in side.lines().indices) {
            val line = side.line(i) as? TextComponent ?: continue
            side.line(i, line.font(null))
        }
    }

    @EventHandler
    fun onBookEdit(event: PlayerEditBookEvent) {
        if (event.player.hasPermission("dipp.admin") || event.player.hasPermission("dipp.edit.book")) return
        event.isCancelled = true
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "ms cast as ${event.player.name} general-books-error")
    }
}
