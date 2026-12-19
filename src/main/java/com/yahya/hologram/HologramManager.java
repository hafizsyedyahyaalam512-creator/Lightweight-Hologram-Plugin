package com.yahya.hologram;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HologramManager {
    private final LightweightHologramPlugin plugin;
    private final Map<UUID, Hologram> holograms = new HashMap<>();
    private File file;
    private FileConfiguration config;

    public HologramManager(LightweightHologramPlugin plugin) {
        this.plugin = plugin;
        loadData();
    }

    public void loadData() {
        file = new File(plugin.getDataFolder(), "holograms.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
        holograms.clear();

        if (config.contains("holograms")) {
            for (String key : config.getConfigurationSection("holograms").getKeys(false)) {
                UUID id = UUID.fromString(key);
                Location loc = config.getLocation("holograms." + key + ".location");
                List<String> lines = config.getStringList("holograms." + key + ".lines");

                if (loc != null && loc.getWorld() != null) {
                    Hologram holo = new Hologram(id, loc, lines);
                    holo.spawn();
                    holograms.put(id, holo);
                }
            }
        }
        plugin.getLogger().info("Loaded " + holograms.size() + " holograms.");
    }

    public void saveData() {
        config.set("holograms", null);
        for (Map.Entry<UUID, Hologram> entry : holograms.entrySet()) {
            String path = "holograms." + entry.getKey().toString();
            config.set(path + ".location", entry.getValue().getLocation());
            config.set(path + ".lines", entry.getValue().getLines());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Hologram createHologram(Location location, List<String> lines) {
        UUID id = UUID.randomUUID();
        Hologram holo = new Hologram(id, location, lines);
        holo.spawn();
        holograms.put(id, holo);
        saveData();
        return holo;
    }

    public boolean deleteHologram(UUID id) {
        Hologram holo = holograms.remove(id);
        if (holo != null) {
            holo.destroy();
            saveData();
            return true;
        }
        return false;
    }

    public Collection<Hologram> getHolograms() {
        return holograms.values();
    }

    public Hologram getNearestHologram(Location loc, double maxDistance) {
        Hologram nearest = null;
        double minDistanceSq = maxDistance * maxDistance;

        for (Hologram holo : holograms.values()) {
            if (!holo.getLocation().getWorld().equals(loc.getWorld())) continue;
            double distSq = holo.getLocation().distanceSquared(loc);
            if (distSq <= minDistanceSq) {
                minDistanceSq = distSq;
                nearest = holo;
            }
        }
        return nearest;
    }
}
