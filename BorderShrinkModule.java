package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

/** Border Shrink SMP: dünya sınırı düzenli aralıklarla küçülür. */
public class BorderShrinkModule extends Module {
    private BukkitTask task;

    public BorderShrinkModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "border-shrink"; }
    @Override public String name() { return "Daralan Sınır"; }
    @Override public Category category() { return Category.SMP; }
    @Override public Material icon() { return Material.BARRIER; }
    @Override public String description() { return "Dünya sınırı belirli aralıklarla küçülür."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("interval-minutes", "Aralık (dk)", Material.CLOCK, 10, 10, 1440),
            Setting.num("shrink-blocks", "Küçülme (blok)", Material.IRON_BARS, 10, 10, 1000),
            Setting.num("min-size", "Min. boyut", Material.BEDROCK, 50, 50, 10000));
    }
    @Override public List<String> rules() {
        return List.of("Dünya sınırı düzenli aralıklarla küçülür, merkeze yakın kal.");
    }

    @Override
    protected void onEnable() {
        long period = Math.max(1, plugin.getConfig().getLong("settings.border-shrink.interval-minutes", 60)) * 60L * 20L;
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            World w = Bukkit.getWorlds().get(0);
            WorldBorder b = w.getWorldBorder();
            double min = plugin.getConfig().getDouble("settings.border-shrink.min-size", 200);
            double step = plugin.getConfig().getDouble("settings.border-shrink.shrink-blocks", 50);
            double size = b.getSize();
            if (size <= min) return;
            double target = Math.max(min, size - step);
            b.setSize(target, 60L);
            Bukkit.broadcast(Text.c("&8[&bSınır&8] &eDünya sınırı 60 saniyede &f" + (int) target + " &eblok çapına küçülüyor!"));
        }, period, period);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }
}
