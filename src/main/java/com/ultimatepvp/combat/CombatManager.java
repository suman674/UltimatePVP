package com.ultimatepvp.combat;

import com.ultimatepvp.UltimatePvP;
import lombok.Getter;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CombatManager {
    private final UltimatePvP plugin;
    private final Map<UUID, CombatData> combatPlayers;
    private final Map<UUID, BukkitTask> actionBarTasks;
    private final int combatDuration;
    private final int actionBarUpdateTicks;

    public static class CombatData {
        private long endTime;
        private final BossBar bossBar;
        private UUID lastAttacker;

        public CombatData(long endTime, BossBar bossBar) {
            this.endTime = endTime;
            this.bossBar = bossBar;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public BossBar getBossBar() {
            return bossBar;
        }

        public UUID getLastAttacker() {
            return lastAttacker;
        }

        public void setLastAttacker(UUID attacker) {
            this.lastAttacker = attacker;
        }

        public long getRemainingSeconds() {
            return Math.max(0, (endTime - System.currentTimeMillis()) / 1000);
        }

        public float getProgress() {
            return Math.max(0f, Math.min(1f, (endTime - System.currentTimeMillis()) / 15000f));
        }
    }

    public CombatManager(UltimatePvP plugin) {
        this.plugin = plugin;
        this.combatPlayers = new ConcurrentHashMap<>();
        this.actionBarTasks = new ConcurrentHashMap<>();
        this.combatDuration = plugin.getConfig().getInt("combat.duration", 15);
        this.actionBarUpdateTicks = plugin.getConfig().getInt("combat.actionbar-update-ticks", 5);
    }

    public void tagPlayer(Player player, Player attacker) {
        UUID uuid = player.getUniqueId();
        long endTime = System.currentTimeMillis() + (combatDuration * 1000L);

        CombatData existingData = combatPlayers.get(uuid);
        
        if (existingData != null) {
            existingData.setEndTime(endTime);
            existingData.setLastAttacker(attacker != null ? attacker.getUniqueId() : null);
            updateBossBar(player, existingData);
        } else {
            BossBar bossBar = BossBar.bossBar(
                Component.text("COMBAT"),
                1.0f,
                BossBar.Color.RED,
                BossBar.Overlay.PROGRESS
            );
            
            CombatData data = new CombatData(endTime, bossBar);
            data.setLastAttacker(attacker != null ? attacker.getUniqueId() : null);
            combatPlayers.put(uuid, data);
            
            player.showBossBar(bossBar);
            startActionBarTask(player);
            
            String message = plugin.getConfig().getString("messages.combat-start", "&c⚔ &lYou are now in combat!");
            player.sendMessage(colorize(message));
        }
    }

    public void removeTag(Player player) {
        UUID uuid = player.getUniqueId();
        CombatData data = combatPlayers.remove(uuid);
        
        if (data != null) {
            player.hideBossBar(data.getBossBar());
            stopActionBarTask(uuid);
            
            String message = plugin.getConfig().getString("messages.combat-end", "&a✔ &lYou are no longer in combat.");
            player.sendMessage(colorize(message));
        }
    }

    public boolean isInCombat(Player player) {
        return combatPlayers.containsKey(player.getUniqueId());
    }

    public CombatData getCombatData(UUID uuid) {
        return combatPlayers.get(uuid);
    }

    private void startActionBarTask(Player player) {
        UUID uuid = player.getUniqueId();
        stopActionBarTask(uuid);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                stopActionBarTask(uuid);
                return;
            }

            CombatData data = combatPlayers.get(uuid);
            if (data == null) {
                stopActionBarTask(uuid);
                return;
            }

            long remaining = data.getRemainingSeconds();
            if (remaining <= 0) {
                removeTag(player);
                return;
            }

            double remainingDecimal = (data.getEndTime() - System.currentTimeMillis()) / 1000.0;
            String formattedTime = String.format("%.1f", remainingDecimal);

            String actionBarMessage = plugin.getConfig().getString("combat.actionbar-message", "&c&l⚔ You are in combat now ⚔ &8» &e%time%s");
            actionBarMessage = actionBarMessage.replace("%time%", formattedTime);
            
            player.sendActionBar(colorize(actionBarMessage));
            updateBossBar(player, data);
        }, 0L, actionBarUpdateTicks);

        actionBarTasks.put(uuid, task);
    }

    private void updateBossBar(Player player, CombatData data) {
        double remainingDecimal = (data.getEndTime() - System.currentTimeMillis()) / 1000.0;
        String formattedTime = String.format("%.1f", remainingDecimal);
        
        String bossBarTitle = plugin.getConfig().getString("combat.bossbar-title", "&c&lCOMBAT EXPIRES IN: &f%time%s");
        bossBarTitle = bossBarTitle.replace("%time%", formattedTime);
        
        data.getBossBar().name(colorize(bossBarTitle));
        data.getBossBar().progress(data.getProgress());
    }

    private void stopActionBarTask(UUID uuid) {
        BukkitTask task = actionBarTasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    public void shutdown() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            CombatData data = combatPlayers.get(player.getUniqueId());
            if (data != null) {
                player.hideBossBar(data.getBossBar());
            }
        }
        actionBarTasks.values().forEach(BukkitTask::cancel);
        actionBarTasks.clear();
        combatPlayers.clear();
    }

    private Component colorize(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}