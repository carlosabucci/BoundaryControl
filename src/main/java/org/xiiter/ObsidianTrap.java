package org.xiiter;

import org.bukkit.plugin.java.JavaPlugin;

public class ObsidianTrap extends JavaPlugin {

    private TrapManager trapManager;

    @Override
    public void onEnable() {
        trapManager = new TrapManager(this);

        getServer().getPluginManager().registerEvents(new PlayerTrapListener(trapManager), this);
        getCommand("obfree").setExecutor(new FreeCommand(trapManager));
        getCommand("obdebug").setExecutor(new DebugCommand(trapManager));

        trapManager.startTrapCheckTask();

        getLogger().info("ObsidianTrap ativado!");
    }

    @Override
    public void onDisable() {
        trapManager.freeAllPlayers();
        getLogger().info("ObsidianTrap desativado!");
    }

    public TrapManager getTrapManager() {
        return trapManager;
    }
}