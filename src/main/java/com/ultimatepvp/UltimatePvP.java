package com.ultimatepvp;

import com.ultimatepvp.combat.CombatManager;
import com.ultimatepvp.combat.GraceManager;
import com.ultimatepvp.combat.AssistTracker;
import com.ultimatepvp.combat.PvPToggleManager;
import com.ultimatepvp.economy.EconomyManager;
import com.ultimatepvp.gui.GUIListener;
import com.ultimatepvp.gui.GUIManager;
import com.ultimatepvp.listeners.CombatListener;
import com.ultimatepvp.listeners.CommandListener;
import com.ultimatepvp.listeners.RegionListener;
import com.ultimatepvp.commands.PvPCommand;
import com.ultimatepvp.stats.StatsManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class UltimatePvP extends JavaPlugin {
    private CombatManager combatManager;
    private GraceManager graceManager;
    private AssistTracker assistTracker;
    private EconomyManager economyManager;
    private StatsManager statsManager;
    private GUIManager gUIManager;
    private PvPToggleManager pvPToggleManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        this.statsManager = new StatsManager(this);
        this.statsManager.initialize();
        
        this.economyManager = new EconomyManager(this);
        this.combatManager = new CombatManager(this);
        this.graceManager = new GraceManager(this);
        this.assistTracker = new AssistTracker(this);
        this.gUIManager = new GUIManager();
        this.pvPToggleManager = new PvPToggleManager(this);
        
        registerListeners();
        registerCommands();
        
        getLogger().info("UltimatePvP enabled successfully!");
    }

    @Override
    public void onDisable() {
        if (combatManager != null) {
            combatManager.shutdown();
        }
        if (pvPToggleManager != null) {
            pvPToggleManager.shutdown();
        }
        if (statsManager != null) {
            statsManager.close();
        }
        getLogger().info("UltimatePvP disabled successfully!");
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CommandListener(this), this);
        Bukkit.getPluginManager().registerEvents(new GUIListener(gUIManager), this);
        
        if (Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) {
            Bukkit.getPluginManager().registerEvents(new RegionListener(this), this);
        }
    }

    private void registerCommands() {
        getCommand("pvp").setExecutor(new PvPCommand(this));
    }
}