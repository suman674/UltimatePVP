package com.ultimatepvp.listeners;

import com.ultimatepvp.UltimatePvP;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.List;

public class CommandListener implements Listener {
    private final UltimatePvP plugin;
    private final List<String> allowedCommands;

    public CommandListener(UltimatePvP plugin) {
        this.plugin = plugin;
        this.allowedCommands = plugin.getConfig().getStringList("combat-restrictions.allowed-commands");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!plugin.getConfig().getBoolean("combat-restrictions.block-commands", true)) {
            return;
        }

        Player player = event.getPlayer();
        
        if (!plugin.getCombatManager().isInCombat(player)) {
            return;
        }

        String command = event.getMessage().split(" ")[0].toLowerCase();

        for (String allowed : allowedCommands) {
            if (command.equalsIgnoreCase(allowed)) {
                return;
            }
        }

        event.setCancelled(true);
        String message = plugin.getConfig().getString("messages.command-blocked", "&cYou cannot use commands while in combat!");
        player.sendMessage(message.replace("&", "§"));
    }
}