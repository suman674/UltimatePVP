package com.ultimatepvp.commands;

import com.ultimatepvp.UltimatePvP;
import com.ultimatepvp.gui.impl.LeaderboardGUI;
import com.ultimatepvp.gui.impl.StatsGUI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PvPCommand implements CommandExecutor {
    private final UltimatePvP plugin;

    public PvPCommand(UltimatePvP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            if (args.length == 0) {
                sender.sendMessage(ChatColor.RED + "Usage: /pvp <player>");
                return true;
            }
            
            if (args.length == 1) {
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null) {
                    sender.sendMessage(ChatColor.RED + "Player not found!");
                    return true;
                }
                
                plugin.getPvPToggleManager().togglePvP(target);
                String status = plugin.getPvPToggleManager().isPvPEnabled(target) ? "ENABLED" : "DISABLED";
                sender.sendMessage(ChatColor.GREEN + "PvP " + status + " for " + target.getName());
            }
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            if (!player.hasPermission("ultimatepvp.toggle")) {
                player.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
                return true;
            }
            
            plugin.getPvPToggleManager().togglePvP(player);
            return true;
        }

        if (args.length == 1) {
            String subCommand = args[0].toLowerCase();
            
            switch (subCommand) {
                case "stats":
                    StatsGUI statsGUI = new StatsGUI(plugin, player);
                    plugin.getGUIManager().openGUI(statsGUI, player);
                    break;

                case "top":
                case "leaderboard":
                    LeaderboardGUI leaderboardGUI = new LeaderboardGUI(plugin);
                    plugin.getGUIManager().openGUI(leaderboardGUI, player);
                    break;

                case "enable":
                    if (plugin.getGraceManager().hasGracePeriod(player)) {
                        plugin.getGraceManager().removeGracePeriod(player);
                        String message = plugin.getConfig().getString("messages.grace-period-disabled", "&a✔ PvP protection manually disabled.");
                        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                    } else {
                        player.sendMessage(ChatColor.RED + "You don't have PvP protection!");
                    }
                    break;

                default:
                    if (player.hasPermission("ultimatepvp.admin")) {
                        Player target = Bukkit.getPlayer(args[0]);
                        if (target == null) {
                            player.sendMessage(ChatColor.RED + "Player not found!");
                            return true;
                        }
                        
                        plugin.getPvPToggleManager().togglePvP(target);
                        String status = plugin.getPvPToggleManager().isPvPEnabled(target) ? "ENABLED" : "DISABLED";
                        player.sendMessage(ChatColor.GREEN + "PvP " + status + " for " + target.getName());
                    } else {
                        player.sendMessage(ChatColor.RED + "Unknown subcommand! Use /pvp for help.");
                    }
                    break;
            }
        }

        return true;
    }
}