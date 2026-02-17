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
import java.util.List;

public class LeaderboardGUI extends InventoryGUI {
    private final UltimatePvP plugin;

    public LeaderboardGUI(UltimatePvP plugin) {
        this.plugin = plugin;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 27, "§6§lTop 10 Players");
    }

    @Override
    public void decorate(Player player) {
        List<StatsManager.PlayerStats> topPlayers = plugin.getStatsManager().getTopPlayers(10);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21};

        for (int i = 0; i < Math.min(topPlayers.size(), 10); i++) {
            final int rank = i + 1;
            final StatsManager.PlayerStats stats = topPlayers.get(i);
            final int slot = slots[i];

            this.addButton(slot, new InventoryButton()
                .creator(p -> {
                    ItemStack skull = XSkull.createItem().profile(Profileable.detect(stats.getName())).apply();
                    ItemMeta meta = skull.getItemMeta();
                    
                    String displayName = switch (rank) {
                        case 1 -> "§6§l#1 " + stats.getName();
                        case 2 -> "§7§l#2 " + stats.getName();
                        case 3 -> "§c§l#3 " + stats.getName();
                        default -> "§e§l#" + rank + " §r§e" + stats.getName();
                    };
                    
                    meta.setDisplayName(displayName);
                    meta.setLore(Arrays.asList(
                        "",
                        "§7Kills: §a" + stats.getKills(),
                        "§7Deaths: §c" + stats.getDeaths(),
                        "§7K/D: §e" + String.format("%.2f", stats.getKd()),
                        ""
                    ));
                    skull.setItemMeta(meta);
                    return skull;
                })
                .consumer(event -> {})
            );
        }

        this.addButton(22, new InventoryButton()
            .creator(p -> createItem(XMaterial.BARRIER, "§c§lClose", "§7Click to close"))
            .consumer(event -> event.getWhoClicked().closeInventory())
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