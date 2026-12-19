package com.yahya.hologram;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class HologramCommand implements CommandExecutor {
    private final LightweightHologramPlugin plugin;

    public HologramCommand(LightweightHologramPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can run this command!");
            return true;
        }

        if (!player.hasPermission("hologram.admin")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        HologramManager manager = plugin.getHologramManager();

        switch (sub) {
            case "create" -> {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo create <text>");
                    return true;
                }
                String text = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                List<String> lines = Arrays.asList(text.split(";")); // Use ; for multi lines!
                Hologram holo = manager.createHologram(player.getLocation(), lines);
                player.sendMessage(ChatColor.GREEN + "Hologram created! ID: " + ChatColor.YELLOW + holo.getId().toString().substring(0, 8));
            }
            case "delete" -> {
                Hologram target = null;
                if (args.length >= 2) {
                    try {
                        for (Hologram h : manager.getHolograms()) {
                            if (h.getId().toString().startsWith(args[1])) {
                                target = h;
                                break;
                            }
                        }
                    } catch (Exception ignored) {}
                } else {
                    target = manager.getNearestHologram(player.getLocation(), 3.0);
                }

                if (target == null) {
                    player.sendMessage(ChatColor.RED + "No hologram found nearby or matching ID!");
                    return true;
                }

                manager.deleteHologram(target.getId());
                player.sendMessage(ChatColor.GREEN + "Hologram deleted!");
            }
            case "list" -> {
                player.sendMessage(ChatColor.AQUA + "=== Active Holograms ===");
                for (Hologram h : manager.getHolograms()) {
                    player.sendMessage(ChatColor.YELLOW + h.getId().toString().substring(0, 8) + ChatColor.GRAY + " at " +
                            h.getLocation().getBlockX() + ", " + h.getLocation().getBlockY() + ", " + h.getLocation().getBlockZ());
                }
            }
            default -> sendHelp(player);
        }
        return true;
    }

    private void sendHelp(Player p) {
        p.sendMessage(ChatColor.DARK_GRAY + "--------------------------------");
        p.sendMessage(ChatColor.AQUA + "LightweightHologram Options:");
        p.sendMessage(ChatColor.YELLOW + "/holo create <text1;text2> " + ChatColor.GRAY + "- Create hologram (use ; for line breaks)");
        p.sendMessage(ChatColor.YELLOW + "/holo delete [id] " + ChatColor.GRAY + "- Delete nearest or specific hologram");
        p.sendMessage(ChatColor.YELLOW + "/holo list " + ChatColor.GRAY + "- Show all holograms");
        p.sendMessage(ChatColor.DARK_GRAY + "--------------------------------");
    }
}
