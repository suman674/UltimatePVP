package com.ultimatepvp.economy;

import com.ultimatepvp.UltimatePvP;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyManager {
    private final UltimatePvP plugin;
    private Economy economy;
    private final boolean enabled;

    public EconomyManager(UltimatePvP plugin) {
        this.plugin = plugin;
        this.enabled = plugin.getConfig().getBoolean("economy.enabled", true);
        
        if (enabled && Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
            if (rsp != null) {
                economy = rsp.getProvider();
                plugin.getLogger().info("Vault economy integration enabled!");
            }
        }
    }

    public boolean isEnabled() {
        return enabled && economy != null;
    }

    public void rewardKill(Player killer) {
        if (!isEnabled()) return;
        
        double amount = plugin.getConfig().getDouble("economy.kill-reward", 1500);
        economy.depositPlayer(killer, amount);
    }

    public void penalizeDeath(Player victim) {
        if (!isEnabled()) return;
        
        double amount = plugin.getConfig().getDouble("economy.death-penalty", 500);
        economy.withdrawPlayer(victim, amount);
    }

    public void rewardAssist(Player assister) {
        if (!isEnabled()) return;
        
        double amount = plugin.getConfig().getDouble("economy.assist-reward", 500);
        economy.depositPlayer(assister, amount);
        assister.sendMessage("§e+ $" + amount + " §7(Assist)");
    }
}