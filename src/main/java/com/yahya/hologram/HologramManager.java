package com.yahya.hologram;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HologramManager {
    private final LightweightHologramPlugin plugin;
    private final Map<String, Hologram> holograms = new HashMap<>();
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
                Location loc = loadLocation(config, "holograms." + key + ".location");
                List<String> lines = config.getStringList("holograms." + key + ".lines");
                double height;
                if (config.contains("holograms." + key + ".height")) {
                    height = config.getDouble("holograms." + key + ".height");
                } else {
                    // Legacy holograms saved before the height feature existed:
                    // default to a 0.25-block gap between lines.
                    height = 0.25 * lines.size();
                }

                if (loc != null && loc.getWorld() != null) {
                    Hologram holo = new Hologram(key, loc, lines, height);
                    holo.spawn();
                    holograms.put(key, holo);
                }
            }
        }
        plugin.getLogger().info("Loaded " + holograms.size() + " holograms.");
    }

    public void saveData() {
        config.set("holograms", null);
        for (Map.Entry<String, Hologram> entry : holograms.entrySet()) {
            String path = "holograms." + entry.getKey();
            saveLocation(config, path + ".location", entry.getValue().getLocation());
            config.set(path + ".lines", entry.getValue().getLines());
            config.set(path + ".height", entry.getValue().getHeight());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Destroys the current armor stands and reloads all holograms from holograms.yml.
     */
    public void reload() {
        for (Hologram h : holograms.values()) {
            h.destroy();
        }
        loadData();
    }

    /**
     * Creates a copy of an existing hologram under a new ID at the same location.
     * Returns null if the source ID does not exist or the new ID is already taken.
     */
    public Hologram copyHologram(String id, String newId) {
        Hologram source = getHologramById(id);
        if (source == null) return null;
        if (getHologramById(newId) != null) return null;
        Hologram copy = new Hologram(newId, source.getLocation().clone(), source.getLines(), source.getHeight());
        copy.spawn();
        holograms.put(newId, copy);
        saveData();
        return copy;
    }

    public Hologram createHologram(String id, Location location, List<String> lines, double height) {
        if (holograms.containsKey(id)) {
            return null; // ID already exists
        }
        Hologram holo = new Hologram(id, location, lines, height);
        holo.spawn();
        holograms.put(id, holo);
        saveData();
        return holo;
    }

    public Hologram getHologramById(String id) {
        if (id == null) return null;
        for (Hologram h : holograms.values()) {
            if (h.getId().equalsIgnoreCase(id)) {
                return h;
            }
        }
        return null;
    }

    public boolean deleteHologram(String id) {
        Hologram holo = getHologramById(id);
        if (holo == null) return false;
        holograms.remove(holo.getId());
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

    private Location loadLocation(FileConfiguration config, String path) {
        String worldName = config.getString(path + ".world");
        double x = config.getDouble(path + ".x");
        double y = config.getDouble(path + ".y");
        double z = config.getDouble(path + ".z");
        float yaw = (float) config.getDouble(path + ".yaw", 0);
        float pitch = (float) config.getDouble(path + ".pitch", 0);

        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        return new Location(world, x, y, z, yaw, pitch);
    }

    private void saveLocation(FileConfiguration config, String path, Location loc) {
        config.set(path + ".world", loc.getWorld().getName());
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
    }
}
