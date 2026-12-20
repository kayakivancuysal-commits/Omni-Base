package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class EnchantLimitModule extends Module {
    public EnchantLimitModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "enchant-limits"; }
    @Override public String name() { return "Büyü Limiti"; }
    @Override public Category category() { return Category.ITEMS; }
    @Override public Material icon() { return Material.ENCHANTING_TABLE; }
    @Override public String description() { return "Büyü seviyelerine üst sınır koyar (örn. en fazla IV)."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-level","Maks. büyü seviyesi",Material.ENCHANTING_TABLE,1,1,10));
    }
    @Override public boolean defaultOn() { return false; }

    private int max() {
        return plugin.getConfig().getInt("settings.enchant-limits.max-level", 4);
    }

    @EventHandler
    public void onAnvil(PrepareAnvilEvent e) {
        ItemStack r = e.getResult();
        if (r == null) return;
        int max = max();
        boolean changed = false;
        for (Map.Entry<Enchantment, Integer> en : new HashMap<>(r.getEnchantments()).entrySet()) {
            if (en.getValue() > max) {
                r.addUnsafeEnchantment(en.getKey(), max);
                changed = true;
            }
        }
        if (changed) e.setResult(r);
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent e) {
        int max = max();
        e.getEnchantsToAdd().replaceAll((k, v) -> Math.min(v, max));
    }
}
