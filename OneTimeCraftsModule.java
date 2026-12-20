package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class OneTimeCraftsModule extends Module {
    private final NamespacedKey key = new NamespacedKey(plugin, "crafted");

    public OneTimeCraftsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "one-time-crafts"; }
    @Override public String name() { return "Tek Seferlik Üretim"; }
    @Override public Category category() { return Category.ITEMS; }
    @Override public Material icon() { return Material.CRAFTING_TABLE; }
    @Override public String description() { return "Seçili eşyalar oyuncu başına sadece bir kez üretilebilir."; }
    @Override public boolean defaultOn() { return false; }

    @EventHandler(ignoreCancelled = true)
    public void onCraft(CraftItemEvent e) {
        if (!(e.getWhoClicked() instanceof Player p) || e.getRecipe() == null) return;
        String result = e.getRecipe().getResult().getType().name();
        if (!plugin.getConfig().getStringList("settings.one-time-crafts.items").contains(result)) return;
        if (e.isShiftClick()) {
            e.setCancelled(true);
            Text.send(p, "&cBu eşyayı shift ile üretemezsin, normal tıkla.");
            return;
        }
        PersistentDataContainer pdc = p.getPersistentDataContainer();
        String have = pdc.getOrDefault(key, PersistentDataType.STRING, "");
        Set<String> set = new HashSet<>(Arrays.asList(have.split(",")));
        if (set.contains(result)) {
            e.setCancelled(true);
            Text.send(p, "&cBu eşyayı daha önce ürettin, tekrar üretemezsin.");
            return;
        }
        set.add(result);
        pdc.set(key, PersistentDataType.STRING, String.join(",", set));
    }
}
