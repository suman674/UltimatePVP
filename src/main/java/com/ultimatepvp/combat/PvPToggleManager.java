package com.ultimatepvp.combat;

import com.cryptomorin.xseries.XSound;
import com.cryptomorin.xseries.particles.XParticle;
import com.ultimatepvp.UltimatePvP;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PvPToggleManager {
    private final UltimatePvP plugin;
    private final Set<UUID> pvpDisabled;
    private final Map<UUID, BukkitTask> particleTasks;

    public PvPToggleManager(UltimatePvP plugin) {
        this.plugin = plugin;
        this.pvpDisabled = new HashSet<>();
        this.particleTasks = new ConcurrentHashMap<>();
    }

    public boolean isPvPEnabled(Player player) {
        return !pvpDisabled.contains(player.getUniqueId());
    }

    public void togglePvP(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (pvpDisabled.contains(uuid)) {
            enablePvP(player);
        } else {
            disablePvP(player);
        }
    }

    public void enablePvP(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (pvpDisabled.remove(uuid)) {
            stopParticleTask(uuid);
            
            XSound.matchXSound("ENTITY_PLAYER_LEVELUP").ifPresent(sound -> sound.play(player));
            
            String message = plugin.getConfig().getString("messages.pvp-enabled", "&a&lPvP ENABLED! &7You can now attack and be attacked.");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    public void disablePvP(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (pvpDisabled.add(uuid)) {
            XSound.matchXSound("ENTITY_VILLAGER_NO").ifPresent(sound -> sound.play(player));
            
            startParticleTask(player);
            
            String message = plugin.getConfig().getString("messages.pvp-disabled", "&c&lPvP DISABLED! &7You can no longer attack or be attacked.");
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    public void setDefaultPvPState(Player player) {
        UUID uuid = player.getUniqueId();
        pvpDisabled.remove(uuid);
        stopParticleTask(uuid);
    }

    private void startParticleTask(Player player) {
        UUID uuid = player.getUniqueId();
        stopParticleTask(uuid);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || !pvpDisabled.contains(uuid)) {
                stopParticleTask(uuid);
                return;
            }

            Location loc = player.getLocation().add(0, 1, 0);
            XParticle.of("HEART").ifPresent(particle -> {
                for (int i = 0; i < 3; i++) {
                    double offsetX = (Math.random() - 0.5) * 0.5;
                    double offsetY = (Math.random() - 0.5) * 0.5;
                    double offsetZ = (Math.random() - 0.5) * 0.5;
                    player.getWorld().spawnParticle(particle.get(), 
                        loc.getX() + offsetX, 
                        loc.getY() + offsetY, 
                        loc.getZ() + offsetZ, 
                        1, 0, 0, 0, 0);
                }
            });
        }, 0L, 20L);

        particleTasks.put(uuid, task);
    }

    private void stopParticleTask(UUID uuid) {
        BukkitTask task = particleTasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    public void shutdown() {
        particleTasks.values().forEach(BukkitTask::cancel);
        particleTasks.clear();
        pvpDisabled.clear();
    }
}