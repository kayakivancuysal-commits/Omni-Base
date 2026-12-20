package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class RedstoneLimiterModule extends Module {
    private final Map<Long, Integer> counts = new HashMap<>();
    private BukkitTask task;

    public RedstoneLimiterModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "redstone-limiter"; }
    @Override public String name() { return "Redstone Limiti"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.REDSTONE; }
    @Override public String description() { return "Saniyede aşırı redstone değişimi yapan chunk'larda (clock) devreyi keser."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-per-second", "Chunk başına değişim/sn", Material.REDSTONE_TORCH, 250, 250, 20000));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, counts::clear, 20L, 20L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        counts.clear();
    }

    @EventHandler
    public void onRedstone(BlockRedstoneEvent e) {
        Block b = e.getBlock();
        long k = (((long) (b.getX() >> 4)) << 32) | ((b.getZ() >> 4) & 0xffffffffL);
        int n = counts.merge(k, 1, Integer::sum);
        int max = plugin.getConfig().getInt("settings.redstone-limiter.max-per-second", 1500);
        if (n > max) e.setNewCurrent(0);
    }
}
