package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

import java.util.EnumSet;
import java.util.Set;

public class MobLimiterModule extends Module {
    private static final Set<SpawnReason> LIMITED = EnumSet.of(SpawnReason.NATURAL, SpawnReason.SPAWNER, SpawnReason.BREEDING, SpawnReason.EGG);

    public MobLimiterModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "mob-limiter"; }
    @Override public String name() { return "Mob Limiti"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.SPAWNER; }
    @Override public String description() { return "Bir chunk'ta aynı türden çok mob olmasını engeller (çiftlik lag'ı)."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("per-chunk","Chunk başına mob",Material.SPAWNER,2,4,100));
    }
    @Override public boolean defaultOn() { return false; }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent e) {
        if (!LIMITED.contains(e.getSpawnReason())) return;
        int max = plugin.getConfig().getInt("settings.mob-limiter.per-chunk", 24);
        EntityType type = e.getEntityType();
        Chunk c = e.getLocation().getChunk();
        int n = 0;
        for (Entity en : c.getEntities()) if (en.getType() == type) n++;
        if (n >= max) e.setCancelled(true);
    }
}
