package org.xiiter;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

public class PlayerTrapListener implements Listener {

    private final TrapManager trapManager;

    public PlayerTrapListener(TrapManager trapManager) {
        this.trapManager = trapManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (trapManager.isTrapped(player)) {
            Vector vel = player.getVelocity();

            // Cancela velocidade Y positiva (pulo/água/etc)
            if (vel.getY() > 0.05) {
                player.setVelocity(new Vector(vel.getX(), -0.2, vel.getZ()));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        // Cancela teleportes externos (comandos, portais, etc)
        if (trapManager.isTrapped(player)) {
            if (event.getCause() != PlayerTeleportEvent.TeleportCause.PLUGIN) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        // Não pode quebrar blocos enquanto preso
        //if (trapManager.isTrapped(player)) {
           // event.setCancelled(true);
       // }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        trapManager.freePlayer(event.getPlayer());
    }
}