package com.yahya.hologram;

import org.bukkit.Location;
import org.bukkit.ChatColor;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

public class Hologram {
    private final String id;
    private final Location location;
    private final List<String> lines;
    private final List<ArmorStand> armorStands;
    private double height;

    public Hologram(String id, Location location, List<String> lines, double height) {
        this.id = id;
        this.location = location;
        this.lines = new ArrayList<>(lines);
        this.armorStands = new ArrayList<>();
        this.height = height;
    }

    public String getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public List<String> getLines() {
        return lines;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
        spawn();
    }

    public void spawn() {
        destroy();
        double spacing = (lines.size() <= 1) ? 0.0 : (height / (lines.size() - 1));
        Location currentLoc = location.clone().add(0, height, 0);

        for (String line : lines) {
            ArmorStand stand = (ArmorStand) location.getWorld().spawnEntity(currentLoc, EntityType.ARMOR_STAND);
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setSmall(true);
            stand.setMarker(true);
            stand.setCustomNameVisible(true);
            String formattedLine = ChatColor.translateAlternateColorCodes('&', line);
            stand.setCustomName(formattedLine);

            armorStands.add(stand);
            currentLoc.subtract(0, spacing, 0);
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
