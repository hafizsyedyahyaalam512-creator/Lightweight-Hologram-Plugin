package com.yahya.hologram;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class HologramProtectionListener implements Listener {
    private final LightweightHologramPlugin plugin;

    public HologramProtectionListener(LightweightHologramPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Hologram target = plugin.getHologramManager().getNearestHologram(event.getBlock().getLocation(), 1.5);
        if (target != null && !event.getPlayer().hasPermission("hologram.admin")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(org.bukkit.ChatColor.RED + "You cannot break blocks near holograms!");
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Hologram target = plugin.getHologramManager().getNearestHologram(event.getBlock().getLocation(), 1.5);
        if (target != null && !event.getPlayer().hasPermission("hologram.admin")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(org.bukkit.ChatColor.RED + "You cannot place blocks near holograms!");
        }
    }
}
