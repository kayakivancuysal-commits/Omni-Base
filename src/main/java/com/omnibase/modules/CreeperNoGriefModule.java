package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityExplodeEvent;

public class CreeperNoGriefModule extends Module {
    public CreeperNoGriefModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "creeper-no-grief"; }
    @Override public String name() { return "Creeper Blok Kırmasın"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.CREEPER_HEAD; }
    @Override public String description() { return "Creeper patlamaları blokları yok etmez."; }

    @Override
    public boolean defaultOn() {
        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent e) {
        if (e.getEntityType() == EntityType.CREEPER) e.blockList().clear();
    }
}
