package com.omnibase.core;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public final class Util {
    private Util() {}

    /** Hasarı veren oyuncuyu bulur (ok/kartopu dahil). */
    public static Player attacker(Entity damager) {
        if (damager instanceof Player p) return p;
        if (damager instanceof Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }

    /** "MATERIAL:adet" listesini oyuncuya verir, sığmayanı yere atar. */
    public static void give(Player p, List<String> items) {
        for (String s : items) {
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
    }
}
