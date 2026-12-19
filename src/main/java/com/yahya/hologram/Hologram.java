package com.yahya.hologram;

import org.bukkit.Location;
import org.bukkit.ChatColor;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Hologram {
    private final UUID id;
    private final Location location;
    private final List<String> lines;
    private final List<ArmorStand> armorStands;

    public Hologram(UUID id, Location location, List<String> lines) {
        this.id = id;
        this.location = location;
        this.lines = new ArrayList<>(lines);
        this.armorStands = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public List<String> getLines() {
        return lines;
    }

    public void spawn() {
        destroy(); // Remove old if any
        Location currentLoc = location.clone().add(0, (lines.size() * 0.25), 0);

        for (String line : lines) {
            ArmorStand stand = (ArmorStand) location.getWorld().spawnEntity(currentLoc, EntityType.ARMOR_STAND);
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setSmall(true);
            stand.setMarker(true);
            stand.setCustomNameVisible(true);
            stand.setCustomName(ChatColor.translateAlternateColorCodes('&', line));

            armorStands.add(stand);
            currentLoc.subtract(0, 0.25, 0);
        }
    }

    public void destroy() {
        for (ArmorStand stand : armorStands) {
            if (stand != null && stand.isValid()) {
                stand.remove();
            }
        }
        armorStands.clear();
    }

    public void updateLines(List<String> newLines) {
        this.lines.clear();
        this.lines.addAll(newLines);
        spawn();
    }
}
