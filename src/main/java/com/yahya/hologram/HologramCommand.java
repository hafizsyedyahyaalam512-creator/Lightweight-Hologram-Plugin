package com.yahya.hologram;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HologramCommand implements CommandExecutor {
    private final LightweightHologramPlugin plugin;

    public HologramCommand(LightweightHologramPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cOnly players can run this command!");
            return true;
        }
        Player player = (Player) sender;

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
            case "create": {
                // /holo create <id> <text...>
                // /holo create <id> <height> <text...>
                // The first argument is always the ID now; the old auto-ID form
                // (/holo create <text1:text2>) was removed on purpose.
                if (args.length < 3) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo create <id> <text1;text2>  OR  /holo create <id> <height> <text1;text2>");
                    return true;
                }

                String id = args[1];
                int textStart = 2;
                double height = -1;

                if (args.length >= 4) {
                    try {
                        double maybeHeight = Double.parseDouble(args[2]);
                        if (maybeHeight > 0) {
                            height = maybeHeight;
                            textStart = 3;
                        }
                    } catch (NumberFormatException ignored) {}
                }

                if (height < 0) {
                    height = 0.25 * countLines(args, textStart);
                }

                String text = String.join(" ", Arrays.copyOfRange(args, textStart, args.length));
                text = text.replace("%player_name%", player.getName());
                if (text.isEmpty()) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo create <id> <text1;text2>");
                    return true;
                }
                List<String> lines = Arrays.asList(text.split(";"));
                if (lines.isEmpty() || (lines.size() == 1 && lines.get(0).isEmpty())) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo create <id> <text1;text2>");
                    return true;
                }

                Hologram holo = manager.createHologram(id, player.getLocation(), lines, height);
                if (holo == null) {
                    player.sendMessage(ChatColor.RED + "ID already exists! Choose a different ID.");
                    return true;
                }
                player.sendMessage(ChatColor.GREEN + "Hologram created! ID: " + ChatColor.YELLOW + id +
                        ChatColor.GRAY + " Height: " + height);
                break;
            }
            case "delete": {
                Hologram target = null;
                if (args.length >= 2) {
                    target = manager.getHologramById(args[1]);
                } else {
                    target = manager.getNearestHologram(player.getLocation(), 3.0);
                }

                if (target == null) {
                    player.sendMessage(ChatColor.RED + "No hologram found nearby or matching ID!");
                    return true;
                }

                manager.deleteHologram(target.getId());
                player.sendMessage(ChatColor.GREEN + "Hologram deleted!");
                break;
            }
            case "list": {
                player.sendMessage(ChatColor.AQUA + "=== Active Holograms ===");
                for (Hologram h : manager.getHolograms()) {
                    player.sendMessage(ChatColor.YELLOW + h.getId() + ChatColor.GRAY + " at " +
                            h.getLocation().getBlockX() + ", " + h.getLocation().getBlockY() + ", " + h.getLocation().getBlockZ() +
                            ChatColor.GRAY + " Height: " + h.getHeight());
                    int lineNumber = 1;
                    for (String line : h.getLines()) {
                        player.sendMessage(ChatColor.WHITE + "  Line " + lineNumber + ": " +
                                ChatColor.translateAlternateColorCodes('&', line));
                        lineNumber++;
                    }
                }
                break;
            }
            case "edit": {
                // /holo edit <id> <line> <text>
                if (args.length < 4) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo edit <id> <line> <text>");
                    return true;
                }
                String id = args[1];
                int line;
                try {
                    line = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "Line number must be an integer!");
                    return true;
                }
                if (line < 1) {
                    player.sendMessage(ChatColor.RED + "Line number must be 1 or greater!");
                    return true;
                }

                Hologram holo = manager.getHologramById(id);
                if (holo == null) {
                    player.sendMessage(ChatColor.RED + "Hologram not found with ID: " + id);
                    return true;
                }

                List<String> lines = new ArrayList<>(holo.getLines());
                if (line > lines.size()) {
                    player.sendMessage(ChatColor.RED + "Invalid line number! Hologram has " + lines.size() + " lines.");
                    return true;
                }

                String newText = String.join(" ", Arrays.copyOfRange(args, 3, args.length));
                newText = newText.replace("%player_name%", player.getName());
                lines.set(line - 1, newText);
                holo.updateLines(lines);
                plugin.getHologramManager().saveData();
                player.sendMessage(ChatColor.GREEN + "Line " + line + " updated!");
                break;
            }
            case "setheight": {
                // /holo setheight <id> <height>
                if (args.length < 3) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo setheight <id> <height>");
                    return true;
                }
                String id = args[1];
                double height;
                try {
                    height = Double.parseDouble(args[2]);
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + "Height must be a number!");
                    return true;
                }
                if (height <= 0) {
                    player.sendMessage(ChatColor.RED + "Height must be greater than 0!");
                    return true;
                }

                Hologram holo = manager.getHologramById(id);
                if (holo == null) {
                    player.sendMessage(ChatColor.RED + "Hologram not found with ID: " + id);
                    return true;
                }

                holo.setHeight(height);
                plugin.getHologramManager().saveData();
                player.sendMessage(ChatColor.GREEN + "Height updated to: " + height);
                break;
            }
            case "reload": {
                // /holo reload - reload all holograms from holograms.yml
                try {
                    manager.reload();
                    player.sendMessage(ChatColor.GREEN + "Holograms reloaded from disk! Count: " + manager.getHolograms().size());
                } catch (Exception e) {
                    player.sendMessage(ChatColor.RED + "Reload failed: " + e.getMessage());
                }
                break;
            }
            case "copy": {
                // /holo copy <id> <newid>
                if (args.length < 3) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo copy <id> <newid>");
                    return true;
                }
                Hologram copy = manager.copyHologram(args[1], args[2]);
                if (copy == null) {
                    if (manager.getHologramById(args[1]) == null) {
                        player.sendMessage(ChatColor.RED + "Hologram not found with ID: " + args[1]);
                    } else {
                        player.sendMessage(ChatColor.RED + "ID already exists! Choose a different ID.");
                    }
                    return true;
                }
                player.sendMessage(ChatColor.GREEN + "Hologram copied! New ID: " + ChatColor.YELLOW + args[2]);
                break;
            }
            case "pv": {
                // /holo pv <id> - teleport to the hologram
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Usage: /holo pv <id>");
                    return true;
                }
                Hologram holo = manager.getHologramById(args[1]);
                if (holo == null) {
                    player.sendMessage(ChatColor.RED + "Hologram not found with ID: " + args[1]);
                    return true;
                }
                player.teleport(holo.getLocation());
                player.sendMessage(ChatColor.GREEN + "Teleported to hologram: " + ChatColor.YELLOW + args[1]);
                break;
            }
            default:
                sendHelp(player);
        }
        return true;
    }

    private static int countLines(String[] args, int from) {
        String text = String.join(" ", Arrays.copyOfRange(args, from, args.length));
        return text.split(";").length;
    }

    private void sendHelp(Player p) {
        p.sendMessage(ChatColor.DARK_GRAY + "--------------------------------");
        p.sendMessage(ChatColor.AQUA + "LightweightHologram Options:");
        p.sendMessage(ChatColor.YELLOW + "/holo create <id> <text1;text2> " + ChatColor.GRAY + "- Create hologram (custom ID)");
        p.sendMessage(ChatColor.YELLOW + "/holo create <id> <height> <text1;text2> " + ChatColor.GRAY + "- Create with custom ID and height");
        p.sendMessage(ChatColor.YELLOW + "/holo delete [id] " + ChatColor.GRAY + "- Delete nearest or specific hologram");
        p.sendMessage(ChatColor.YELLOW + "/holo list " + ChatColor.GRAY + "- Show all holograms and their lines");
        p.sendMessage(ChatColor.YELLOW + "/holo edit <id> <line> <text> " + ChatColor.GRAY + "- Replace one line (line 1 = first line)");
        p.sendMessage(ChatColor.YELLOW + "/holo setheight <id> <height> " + ChatColor.GRAY + "- Change hologram height");
        p.sendMessage(ChatColor.YELLOW + "/holo reload " + ChatColor.GRAY + "- Reload all holograms from holograms.yml");
        p.sendMessage(ChatColor.YELLOW + "/holo copy <id> <newid> " + ChatColor.GRAY + "- Copy a hologram with a new ID");
        p.sendMessage(ChatColor.YELLOW + "/holo pv <id> " + ChatColor.GRAY + "- Teleport to a hologram");
        p.sendMessage(ChatColor.DARK_GRAY + "--------------------------------");
    }
}
