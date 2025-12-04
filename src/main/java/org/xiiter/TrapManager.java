package org.xiiter;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TrapManager {

    private final ObsidianTrap plugin;
    private final Map<UUID, Location> trappedPlayers;
    private final double ESCAPE_DISTANCE = 2.5; // Distância para considerar que escapou

    public TrapManager(ObsidianTrap plugin) {
        this.plugin = plugin;
        this.trappedPlayers = new HashMap<>();
    }

    public void startTrapCheckTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    checkPlayer(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void checkPlayer(Player player) {
        Location playerLoc = player.getLocation();
        UUID playerId = player.getUniqueId();

        // Verifica se está dentro de obsidian
        Location feetLoc = playerLoc.getBlock().getLocation();
        Location headLoc = playerLoc.clone().add(0, 1, 0).getBlock().getLocation();
        Location torsoLoc = playerLoc.clone().add(0, 0.5, 0).getBlock().getLocation();

        boolean feetInObsidian = playerLoc.getBlock().getType() == Material.OBSIDIAN;
        boolean headInObsidian = playerLoc.clone().add(0, 1, 0).getBlock().getType() == Material.OBSIDIAN;
        boolean torsoInObsidian = playerLoc.clone().add(0, 0.5, 0).getBlock().getType() == Material.OBSIDIAN;

        boolean isInsideObsidian = feetInObsidian || headInObsidian || torsoInObsidian;

        if (isInsideObsidian) {
            // Determina qual obsidian usar (prioriza torso, depois cabeça, depois pés)
            Location obsidianLoc;
            if (torsoInObsidian) {
                obsidianLoc = torsoLoc;
            } else if (headInObsidian) {
                obsidianLoc = headLoc;
            } else {
                obsidianLoc = feetLoc;
            }

            if (trappedPlayers.containsKey(playerId)) {
                Location currentTrap = trappedPlayers.get(playerId);

                // Verifica se mudou de obsidian (está em outra obsidian diferente)
                if (!isSameBlock(currentTrap, obsidianLoc)) {
                    // Está em uma obsidian diferente, atualiza a prisão
                    trapPlayer(player, obsidianLoc);
                } else {
                    // Mesma obsidian, mantém preso
                    keepTrapped(player, currentTrap);
                }
            } else {
                // Primeira vez nesta obsidian
                trapPlayer(player, obsidianLoc);
            }
        } else {
            // Não está em nenhuma obsidian
            if (trappedPlayers.containsKey(playerId)) {
                Location trapLoc = trappedPlayers.get(playerId);

                // Verifica se está longe o suficiente para considerar que escapou
                double distance = playerLoc.distance(trapLoc.clone().add(0.5, 0.5, 0.5));

                if (distance > ESCAPE_DISTANCE) {
                    // Escapou pela distância (escorregou completamente)
                    freePlayer(player);
                } else {
                    // Está próximo, verifica se a obsidian ainda existe
                    if (trapLoc.getBlock().getType() != Material.OBSIDIAN) {
                        // Obsidian foi quebrada
                        freePlayer(player);
                    } else {
                        // Tentou sair mas está próximo, puxa de volta
                        pullBackToObsidian(player, trapLoc);
                    }
                }
            }
        }
    }

    private boolean isSameBlock(Location loc1, Location loc2) {
        return loc1.getBlockX() == loc2.getBlockX() &&
                loc1.getBlockY() == loc2.getBlockY() &&
                loc1.getBlockZ() == loc2.getBlockZ();
    }

    private void trapPlayer(Player player, Location obsidianLoc) {
        UUID playerId = player.getUniqueId();
        trappedPlayers.put(playerId, obsidianLoc.clone());

        // Posiciona no centro da obsidian
        Location centerLoc = obsidianLoc.clone().add(0.5, 0, 0.5);
        centerLoc.setYaw(player.getLocation().getYaw());
        centerLoc.setPitch(player.getLocation().getPitch());

        player.teleport(centerLoc);
        player.setVelocity(new Vector(0, 0, 0));
        player.setFallDistance(0);
    }

    private void keepTrapped(Player player, Location trapLoc) {
        Location playerLoc = player.getLocation();
        Vector velocity = player.getVelocity();

        // Cancela qualquer velocidade Y positiva (pulo/água)
        if (velocity.getY() > 0.05) {
            player.setVelocity(new Vector(velocity.getX(), -0.2, velocity.getZ()));
        }

        // Verifica se está tentando sair pela parte superior
        double trapTopY = trapLoc.getY() + 0.5;

        if (playerLoc.getY() >= trapTopY) {
            pullBackToObsidian(player, trapLoc);
        }

        player.setFallDistance(0);
    }

    private void pullBackToObsidian(Player player, Location trapLoc) {
        Location centerLoc = trapLoc.clone().add(0.5, 0.1, 0.5);
        centerLoc.setYaw(player.getLocation().getYaw());
        centerLoc.setPitch(player.getLocation().getPitch());

        player.teleport(centerLoc);
        player.setVelocity(new Vector(0, 0, 0));
        player.setFallDistance(0);
    }

    public void freePlayer(Player player) {
        UUID playerId = player.getUniqueId();
        trappedPlayers.remove(playerId);
    }

    public void freeAllPlayers() {
        trappedPlayers.clear();
    }

    public boolean isTrapped(Player player) {
        return trappedPlayers.containsKey(player.getUniqueId());
    }

    public Map<UUID, Location> getTrappedPlayers() {
        return trappedPlayers;
    }
}