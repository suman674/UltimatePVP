package com.ultimatepvp.combat;

import com.ultimatepvp.UltimatePvP;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GraceManager {
    private final UltimatePvP plugin;
    private final Map<UUID, Long> gracePeriods;
    private final long graceDuration;
    private final boolean removeOnAttack;

    public GraceManager(UltimatePvP plugin) {
        this.plugin = plugin;
        this.gracePeriods = new ConcurrentHashMap<>();
        this.graceDuration = plugin.getConfig().getInt("grace-period.duration-minutes", 15) * 60 * 1000L;
        this.removeOnAttack = plugin.getConfig().getBoolean("grace-period.remove-on-attack", true);
    }

    public void addGracePeriod(Player player) {
        if (!plugin.getConfig().getBoolean("grace-period.enabled", true)) {
            return;
        }
        gracePeriods.put(player.getUniqueId(), System.currentTimeMillis() + graceDuration);
    }

    public boolean hasGracePeriod(Player player) {
        Long endTime = gracePeriods.get(player.getUniqueId());
        if (endTime == null) {
            return false;
        }
        
        if (System.currentTimeMillis() > endTime) {
            gracePeriods.remove(player.getUniqueId());
            return false;
        }
        
        return true;
    }

    public void removeGracePeriod(Player player) {
        gracePeriods.remove(player.getUniqueId());
    }

    public void onPlayerAttack(Player attacker) {
        if (removeOnAttack && hasGracePeriod(attacker)) {
            removeGracePeriod(attacker);
            String message = plugin.getConfig().getString("messages.grace-period-removed", "&c⚔ PvP protection removed - you attacked a player!");
            attacker.sendMessage(message.replace("&", "§"));
        }
    }

    public long getRemainingTime(Player player) {
        Long endTime = gracePeriods.get(player.getUniqueId());
        if (endTime == null) {
            return 0;
        }
        return Math.max(0, (endTime - System.currentTimeMillis()) / 1000);
    }
}