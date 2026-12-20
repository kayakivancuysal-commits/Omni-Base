package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityChangeBlockEvent;

import java.util.Set;

public class NoMobGriefModule extends Module {
    private static final Set<EntityType> TYPES = Set.of(EntityType.ENDERMAN, EntityType.RAVAGER, EntityType.SILVERFISH);

    public NoMobGriefModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "no-mob-grief"; }
    @Override public String name() { return "Mob Grief Kapalı"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.ENDER_EYE; }
    @Override public String description() { return "Enderman, ravager ve silverfish blokları değiştirmez."; }
    @Override public boolean defaultOn() { return false; }

    @EventHandler(ignoreCancelled = true)
    public void onChange(EntityChangeBlockEvent e) {
        if (TYPES.contains(e.getEntityType())) e.setCancelled(true);
    }
}
