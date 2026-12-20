package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Bir chunk'ta aynı türden fazla mob birikirse fazlasını siler (isimli, evcil, bağlı, köylü hariç). */
public class EntityCleanerModule extends Module {
    private BukkitTask task;
    private final NamespacedKey botKey = new NamespacedKey(plugin, "bot");

    public EntityCleanerModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "entity-cleaner"; }
    @Override public String name() { return "Mob Temizleyici"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.IRON_SWORD; }
    @Override public String description() { return "Chunk'larda biriken fazla mob'ları düzenli aralıkla siler."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("interval-seconds", "Aralık (sn)", Material.CLOCK, 30, 30, 900),
            Setting.num("per-chunk", "Chunk başına tür sınırı", Material.SPAWNER, 5, 10, 200));
    }

    @Override
    protected void onEnable() {
        long period = Math.max(30, plugin.getConfig().getLong("settings.entity-cleaner.interval-seconds", 60)) * 20L;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::clean, period, period);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }

    private boolean protectedMob(LivingEntity le) {
        return le instanceof Player || le instanceof ArmorStand || le instanceof Villager
                || (le instanceof Tameable t && t.isTamed())
                || le.isLeashed() || le.customName() != null
                || le.getPersistentDataContainer().has(botKey, PersistentDataType.BYTE);
    }

    private void clean() {
        int cap = plugin.getConfig().getInt("settings.entity-cleaner.per-chunk", 40);
        int removed = 0;
        for (World w : Bukkit.getWorlds()) {
            for (Chunk c : w.getLoadedChunks()) {
                Map<EntityType, List<LivingEntity>> byType = new EnumMap<>(EntityType.class);
                for (Entity en : c.getEntities()) {
                    if (en instanceof LivingEntity le && !protectedMob(le)) {
                        byType.computeIfAbsent(le.getType(), k -> new ArrayList<>()).add(le);
                    }
                }
                for (List<LivingEntity> list : byType.values()) {
                    for (int i = cap; i < list.size(); i++) {
                        list.get(i).remove();
                        removed++;
                    }
                }
            }
        }
        if (removed > 0) plugin.getLogger().info("Mob temizleyici: " + removed + " fazla mob silindi.");
    }
}
