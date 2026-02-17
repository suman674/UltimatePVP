package com.ultimatepvp.listeners;

import com.ultimatepvp.UltimatePvP;
import com.ultimatepvp.combat.AssistTracker;
import com.ultimatepvp.combat.CombatManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class CombatListener implements Listener {
    private final UltimatePvP plugin;

    public CombatListener(UltimatePvP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        plugin.getPvPToggleManager().setDefaultPvPState(player);
        
        if (!player.hasPlayedBefore()) {
            plugin.getGraceManager().addGracePeriod(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        if (victim.hasMetadata("NPC")) {
            return;
        }

        Player attacker = null;
        Entity damager = event.getDamager();

        if (damager instanceof Player) {
            attacker = (Player) damager;
        }

        if (attacker == null) {
            return;
        }

        if (!plugin.getPvPToggleManager().isPvPEnabled(attacker)) {
            event.setCancelled(true);
            String message = plugin.getConfig().getString("messages.pvp-attacker-disabled", "&cYou have PvP disabled! You cannot attack others.");
            attacker.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        if (!plugin.getPvPToggleManager().isPvPEnabled(victim)) {
            event.setCancelled(true);
            String message = plugin.getConfig().getString("messages.pvp-victim-disabled", "&cThat player has PvP disabled!");
            attacker.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        if (plugin.getGraceManager().hasGracePeriod(victim)) {
            event.setCancelled(true);
            long remaining = plugin.getGraceManager().getRemainingTime(victim);
            String message = plugin.getConfig().getString("messages.grace-period-active", "&a✔ PvP protection active for %time% more.");
            message = message.replace("%time%", formatTime(remaining));
            attacker.sendMessage(message.replace("&", "§"));
            return;
        }

        if (plugin.getGraceManager().hasGracePeriod(attacker)) {
            plugin.getGraceManager().onPlayerAttack(attacker);
        }

        plugin.getCombatManager().tagPlayer(victim, attacker);
        plugin.getCombatManager().tagPlayer(attacker, victim);

        plugin.getAssistTracker().recordDamage(victim, attacker, event.getFinalDamage());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        Player killer = victim.getKiller();

        plugin.getCombatManager().removeTag(victim);

        if (killer != null) {
            plugin.getCombatManager().removeTag(killer);
            
            plugin.getStatsManager().addKill(killer);
            plugin.getStatsManager().addDeath(victim);

            if (plugin.getAssistTracker().canReward(killer.getUniqueId(), victim.getUniqueId())) {
                plugin.getEconomyManager().rewardKill(killer);
                plugin.getEconomyManager().penalizeDeath(victim);
                plugin.getAssistTracker().setRewardCooldown(killer.getUniqueId(), victim.getUniqueId());
            }

            java.util.UUID assisterId = plugin.getAssistTracker().getAssister(victim, killer, victim.getMaxHealth());
            if (assisterId != null) {
                Player assister = Bukkit.getPlayer(assisterId);
                if (assister != null && plugin.getAssistTracker().canReward(assister.getUniqueId(), victim.getUniqueId())) {
                    plugin.getEconomyManager().rewardAssist(assister);
                    plugin.getAssistTracker().setRewardCooldown(assister.getUniqueId(), victim.getUniqueId());
                }
            }

            plugin.getAssistTracker().clearDamage(victim);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        CombatManager combatManager = plugin.getCombatManager();

        if (combatManager.isInCombat(player)) {
            Location deathLocation = player.getLocation();
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                player.setHealth(0);
                
                String message = plugin.getConfig().getString("messages.combat-logout", "&c%player% logged out during combat and died!");
                message = message.replace("%player%", player.getName()).replace("&", "§");
                Bukkit.broadcastMessage(message);
            }, 1L);
        }
    }

    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%dm %ds", minutes, secs);
    }
}