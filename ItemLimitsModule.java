package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitTask;

import java.util.EnumMap;
import java.util.Map;

public class ItemLimitsModule extends Module {
    private final Map<Material, Integer> limits = new EnumMap<>(Material.class);
    private BukkitTask task;

    public ItemLimitsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "item-limits"; }
    @Override public String name() { return "Eşya Limitleri"; }
    @Override public Category category() { return Category.ITEMS; }
    @Override public Material icon() { return Material.HOPPER; }
    @Override public String description() { return "Envanterde taşınabilecek totem, elma gibi eşyalara üst sınır koyar."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onEnable() {
        limits.clear();
        ConfigurationSection s = plugin.getConfig().getConfigurationSection("settings.item-limits.limits");
        if (s != null) {
            for (String k : s.getKeys(false)) {
                Material m = Material.matchMaterial(k);
                if (m != null) limits.put(m, s.getInt(k));
            }
        }
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::scan, 40L, 40L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        limits.clear();
    }

    private void scan() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            PlayerInventory inv = p.getInventory();
            for (Map.Entry<Material, Integer> en : limits.entrySet()) {
                int count = 0;
                boolean removed = false;
                ItemStack[] c = inv.getContents();
                for (int i = 0; i < c.length; i++) {
                    ItemStack it = c[i];
                    if (it == null || it.getType() != en.getKey()) continue;
                    int room = en.getValue() - count;
                    if (room <= 0) {
                        inv.setItem(i, null);
                        removed = true;
                    } else if (it.getAmount() > room) {
                        it.setAmount(room);
                        inv.setItem(i, it);
                        count += room;
                        removed = true;
                    } else {
                        count += it.getAmount();
                    }
                }
                if (removed) Text.send(p, "&cEn fazla " + en.getValue() + " adet taşıyabilirsin: &f" + en.getKey().name());
            }
        }
    }
}
