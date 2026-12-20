package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/** İlk kez giren oyuncuya config'deki "starter" kitini verir. */
public class FirstJoinKitModule extends Module {
    public FirstJoinKitModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "first-join-kit"; }
    @Override public String name() { return "İlk Giriş Kiti"; }
    @Override public Category category() { return Category.KITS; }
    @Override public Material icon() { return Material.CHEST_MINECART; }
    @Override public String description() { return "Sunucuya ilk kez giren oyuncuya starter kitini verir."; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (p.hasPlayedBefore()) return;
        for (String s : plugin.getConfig().getStringList("settings.kits.kits.starter")) {
            String[] parts = s.split(":");
            Material m = Material.matchMaterial(parts[0]);
            if (m == null) continue;
            int amount = 1;
            if (parts.length > 1) {
                try {
                    amount = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException ignored) {
                }
            }
            Map<Integer, ItemStack> left = p.getInventory().addItem(new ItemStack(m, amount));
            for (ItemStack rest : left.values()) p.getWorld().dropItemNaturally(p.getLocation(), rest);
        }
        Text.send(p, "&aHoş geldin! Başlangıç kitin envanterine eklendi.");
    }
}
