package com.ultimatepvp.combat;

import com.ultimatepvp.UltimatePvP;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AssistTracker {
    private final UltimatePvP plugin;
    private final Map<UUID, Map<UUID, DamageRecord>> damageMap;
    private final Map<String, Long> rewardCooldowns;
    private final double assistThreshold;
    private final long cooldownDuration;

    public static class DamageRecord {
        private double totalDamage;
        private long lastHitTime;

        public DamageRecord(double totalDamage, long lastHitTime) {
            this.totalDamage = totalDamage;
            this.lastHitTime = lastHitTime;
        }

        public double getTotalDamage() {
            return totalDamage;
        }

        public long getLastHitTime() {
            return lastHitTime;
        }

        public void addDamage(double damage) {
            this.totalDamage += damage;
            this.lastHitTime = System.currentTimeMillis();
        }
    }

    public AssistTracker(UltimatePvP plugin) {
        this.plugin = plugin;
        this.damageMap = new ConcurrentHashMap<>();
        this.rewardCooldowns = new ConcurrentHashMap<>();
        this.assistThreshold = plugin.getConfig().getDouble("economy.assist-damage-threshold", 30.0);
        this.cooldownDuration = plugin.getConfig().getInt("economy.anti-farm-cooldown-minutes", 10) * 60 * 1000L;
    }

    public void recordDamage(Player victim, Player attacker, double damage) {
        UUID victimId = victim.getUniqueId();
        UUID attackerId = attacker.getUniqueId();

        damageMap.computeIfAbsent(victimId, k -> new HashMap<>())
                .merge(attackerId, new DamageRecord(damage, System.currentTimeMillis()),
                        (old, newRecord) -> {
                            old.addDamage(damage);
                            return old;
                        });
    }

    public UUID getAssister(Player victim, Player killer, double maxHealth) {
        UUID victimId = victim.getUniqueId();
        UUID killerId = killer.getUniqueId();
        
        Map<UUID, DamageRecord> damages = damageMap.get(victimId);
        if (damages == null || damages.isEmpty()) {
            return null;
        }

        UUID assister = null;
        double highestDamage = 0;

        for (Map.Entry<UUID, DamageRecord> entry : damages.entrySet()) {
            UUID attackerId = entry.getKey();
            DamageRecord record = entry.getValue();

            if (attackerId.equals(killerId)) {
                continue;
            }

            double damagePercent = (record.getTotalDamage() / maxHealth) * 100;
            if (damagePercent >= assistThreshold && record.getTotalDamage() > highestDamage) {
                highestDamage = record.getTotalDamage();
                assister = attackerId;
            }
        }

        return assister;
    }

    public void clearDamage(Player victim) {
        damageMap.remove(victim.getUniqueId());
    }

    public boolean canReward(UUID player1, UUID player2) {
        String key1 = player1.toString() + ":" + player2.toString();
        String key2 = player2.toString() + ":" + player1.toString();

        Long cooldown1 = rewardCooldowns.get(key1);
        Long cooldown2 = rewardCooldowns.get(key2);

        long currentTime = System.currentTimeMillis();

        if (cooldown1 != null && currentTime < cooldown1) {
            return false;
        }
        if (cooldown2 != null && currentTime < cooldown2) {
            return false;
        }

        return true;
    }

    public void setRewardCooldown(UUID player1, UUID player2) {
        String key = player1.toString() + ":" + player2.toString();
        rewardCooldowns.put(key, System.currentTimeMillis() + cooldownDuration);
    }
}