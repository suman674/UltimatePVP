package com.ultimatepvp.listeners;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import com.ultimatepvp.UltimatePvP;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class RegionListener implements Listener {
    private final UltimatePvP plugin;

    public RegionListener(UltimatePvP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("combat-restrictions.block-region-entry", true)) {
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();

        if (to == null || (from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ())) {
            return;
        }

        Player player = event.getPlayer();
        
        if (!plugin.getCombatManager().isInCombat(player)) {
            return;
        }

        if (isPvPDenied(to) && !isPvPDenied(from)) {
            event.setCancelled(true);
            String message = plugin.getConfig().getString("messages.region-blocked", "&cYou cannot enter safe zones while in combat!");
            player.sendMessage(message.replace("&", "§"));
        }
    }

    private boolean isPvPDenied(Location location) {
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(location));
        
        StateFlag.State state = set.queryState(null, Flags.PVP);
        return state == StateFlag.State.DENY;
    }
}