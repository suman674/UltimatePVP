package com.ultimatepvp.gui.impl;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.profiles.builder.XSkull;
import com.cryptomorin.xseries.profiles.objects.Profileable;
import com.ultimatepvp.UltimatePvP;
import com.ultimatepvp.gui.InventoryButton;
import com.ultimatepvp.gui.InventoryGUI;
import com.ultimatepvp.stats.StatsManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class StatsGUI extends InventoryGUI {
    private final UltimatePvP plugin;
    private final Player target;

    public StatsGUI(UltimatePvP plugin, Player target) {
        this.plugin = plugin;
        this.target = target;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 27, "§c§lYour PvP Statistics");
    }

    @Override
    public void decorate(Player player) {
        StatsManager.PlayerStats stats = plugin.getStatsManager().getStats(target.getUniqueId());
        
        if (stats == null) {
            stats = new StatsManager.PlayerStats(target.getName(), 0, 0, 0.0);
        }

        final StatsManager.PlayerStats finalStats = stats;

        this.addButton(13, new InventoryButton()
            .creator(p -> {
                ItemStack skull = XSkull.createItem().profile(Profileable.detect(target.getName())).apply();
                ItemMeta meta = skull.getItemMeta();
                meta.setDisplayName("§e§l" + target.getName());
                meta.setLore(Arrays.asList(
                    "",
                    "§7Kills: §a" + finalStats.getKills(),
                    "§7Deaths: §c" + finalStats.getDeaths(),
                    "§7K/D Ratio: §e" + String.format("%.2f", finalStats.getKd()),
                    ""
                ));
                skull.setItemMeta(meta);
                return skull;
            })
            .consumer(event -> {})
        );

        this.addButton(11, new InventoryButton()
            .creator(p -> createItem(XMaterial.DIAMOND_SWORD, "§a§lKills", "§7Total: §a" + finalStats.getKills()))
            .consumer(event -> {})
        );

        this.addButton(15, new InventoryButton()
            .creator(p -> createItem(XMaterial.SKELETON_SKULL, "§c§lDeaths", "§7Total: §c" + finalStats.getDeaths()))
            .consumer(event -> {})
        );

        super.decorate(player);
    }

    private ItemStack createItem(XMaterial material, String name, String lore) {
        ItemStack item = material.parseItem();
        if (item == null) {
            item = XMaterial.STONE.parseItem();
        }
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList("", lore, ""));
        item.setItemMeta(meta);
        return item;
    }
}