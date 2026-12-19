package com.yahya.hologram;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class LightweightHologramPlugin extends JavaPlugin {
    private HologramManager hologramManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.hologramManager = new HologramManager(this);

        getCommand("hologram").setExecutor(new HologramCommand(this));
        getCommand("holo").setExecutor(new HologramCommand(this));

        getServer().getPluginManager().registerEvents(new HologramProtectionListener(this), this);

        startAutoSaveTask();

        getLogger().info("LightweightHologram enabled! /holo create to begin.");
    }

    @Override
    public void onDisable() {
        if (hologramManager != null) {
            hologramManager.saveData();
            hologramManager.getHolograms().forEach(Hologram::destroy);
        }
        getLogger().info("LightweightHologram disabled!");
    }

    private void startAutoSaveTask() {
        int interval = getConfig().getInt("settings.save-interval-ticks", 6000);
        new BukkitRunnable() {
            @Override
            public void run() {
                hologramManager.saveData();
            }
        }.runTaskTimerAsynchronously(this, interval, interval);
    }

    public HologramManager getHologramManager() {
        return hologramManager;
    }
}
