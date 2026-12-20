package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.Recipe;

import java.util.EnumSet;
import java.util.Set;

public class RecipeBlockerModule extends Module {
    private final Set<Material> blocked = EnumSet.noneOf(Material.class);

    public RecipeBlockerModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "recipe-blocker"; }
    @Override public String name() { return "Tarif Kapatma"; }
    @Override public Category category() { return Category.ITEMS; }
    @Override public Material icon() { return Material.BARRIER; }
    @Override public String description() { return "Listedeki eşyaların üretim tarifini kapatır (sonuç hiç görünmez)."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onEnable() {
        blocked.clear();
        for (String n : plugin.getConfig().getStringList("settings.recipe-blocker.list")) {
            Material m = Material.matchMaterial(n);
            if (m != null) blocked.add(m);
        }
    }

    @EventHandler
    public void onPrepare(PrepareItemCraftEvent e) {
        Recipe r = e.getRecipe();
        if (r != null && blocked.contains(r.getResult().getType())) e.getInventory().setResult(null);
    }
}
