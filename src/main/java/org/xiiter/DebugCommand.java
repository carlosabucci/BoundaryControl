package org.xiiter;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DebugCommand implements CommandExecutor {

    private final TrapManager trapManager;

    public DebugCommand(TrapManager trapManager) {
        this.trapManager = trapManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("obsidiantrap.debug")) {
            sender.sendMessage("§cSem permissão!");
            return true;
        }

        // Se não especificou jogador, verifica quem executou
        Player target;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cEspecifique um jogador: /obdebug <jogador>");
                return true;
            }
            target = (Player) sender;
        } else {
            target = Bukkit.getPlayer(args[0]);
            if (target == null || !target.isOnline()) {
                sender.sendMessage("§cJogador não encontrado!");
                return true;
            }
        }

        // Coleta informações de debug
        Location playerLoc = target.getLocation();
        Location feetLoc = playerLoc.getBlock().getLocation();
        Location headLoc = playerLoc.clone().add(0, 1, 0).getBlock().getLocation();

        boolean isTrapped = trapManager.isTrapped(target);
        boolean feetInObsidian = playerLoc.getBlock().getType() == Material.OBSIDIAN;
        boolean headInObsidian = playerLoc.clone().add(0, 1, 0).getBlock().getType() == Material.OBSIDIAN;

        // Exibe debug
        sender.sendMessage("§6§l[ObsidianTrap Debug] §e" + target.getName());
        sender.sendMessage("§7━━━━━━━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage("§fStatus: " + (isTrapped ? "§c§lPRESO" : "§a§lLIVRE"));
        sender.sendMessage("");
        sender.sendMessage("§fPosição do jogador:");
        sender.sendMessage("§7  X: §f" + String.format("%.2f", playerLoc.getX()));
        sender.sendMessage("§7  Y: §f" + String.format("%.2f", playerLoc.getY()));
        sender.sendMessage("§7  Z: §f" + String.format("%.2f", playerLoc.getZ()));
        sender.sendMessage("");
        sender.sendMessage("§fBloco nos pés:");
        sender.sendMessage("§7  Localização: §f" + feetLoc.getBlockX() + ", " + feetLoc.getBlockY() + ", " + feetLoc.getBlockZ());
        sender.sendMessage("§7  Tipo: §f" + playerLoc.getBlock().getType().name());
        sender.sendMessage("§7  É obsidian? " + (feetInObsidian ? "§a§lSIM" : "§c§lNÃO"));
        sender.sendMessage("");
        sender.sendMessage("§fBloco na cabeça:");
        sender.sendMessage("§7  Localização: §f" + headLoc.getBlockX() + ", " + headLoc.getBlockY() + ", " + headLoc.getBlockZ());
        sender.sendMessage("§7  Tipo: §f" + playerLoc.clone().add(0, 1, 0).getBlock().getType().name());
        sender.sendMessage("§7  É obsidian? " + (headInObsidian ? "§a§lSIM" : "§c§lNÃO"));
        sender.sendMessage("");
        sender.sendMessage("§fVelocidade:");
        sender.sendMessage("§7  Y: §f" + String.format("%.3f", target.getVelocity().getY()));

        if (isTrapped) {
            Location trapLoc = trapManager.getTrappedPlayers().get(target.getUniqueId());
            sender.sendMessage("");
            sender.sendMessage("§fObsidian da prisão:");
            sender.sendMessage("§7  Localização: §f" + trapLoc.getBlockX() + ", " + trapLoc.getBlockY() + ", " + trapLoc.getBlockZ());
            sender.sendMessage("§7  Ainda existe? " + (trapLoc.getBlock().getType() == Material.OBSIDIAN ? "§a§lSIM" : "§c§lNÃO"));
        }

        sender.sendMessage("§7━━━━━━━━━━━━━━━━━━━━━━━━━━");

        return true;
    }
}