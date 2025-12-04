package org.xiiter;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FreeCommand implements CommandExecutor {

    private final TrapManager trapManager;

    public FreeCommand(TrapManager trapManager) {
        this.trapManager = trapManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Verifica permissão
        if (!sender.hasPermission("obsidiantrap.free")) {
            sender.sendMessage("§c§l[ERRO] §cVocê não tem permissão para usar este comando!");
            return true;
        }

        // /obsidianfree <jogador>
        if (args.length == 0) {
            sender.sendMessage("§e§l[ObsidianTrap] §7Uso: /obsidianfree <jogador>");
            return true;
        }

        String targetName = args[0];
        Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            sender.sendMessage("§c§l[ERRO] §cJogador não encontrado ou offline!");
            return true;
        }

        if (!trapManager.isTrapped(target)) {
            sender.sendMessage("§e§l[INFO] §e" + target.getName() + " §7não está preso em obsidian.");
            return true;
        }

        // Libera o jogador
        trapManager.freePlayer(target);

        // Teleporta para cima da obsidian
        target.teleport(target.getLocation().add(0, 1, 0));

        sender.sendMessage("§a§l[SUCESSO] §aVocê libertou §f" + target.getName() + " §ada prisão de obsidian!");
        target.sendMessage("§a§l[LIVRE!] §aVocê foi libertado por um administrador!");

        return true;
    }
}