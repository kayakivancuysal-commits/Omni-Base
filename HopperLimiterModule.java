package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.block.Hopper;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;

public class HopperLimiterModule extends Module {
    public HopperLimiterModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "hopper-limiter"; }
    @Override public String name() { return "Hopper Limiti"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.HOPPER; }
    @Override public String description() { return "Bir chunk'a konabilecek hopper sayısını sınırlar."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("per-chunk", "Chunk başına hopper", Material.HOPPER, 4, 4, 256));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (e.getBlockPlaced().getType() != Material.HOPPER) return;
        int max = plugin.getConfig().getInt("settings.hopper-limiter.per-chunk", 32);
        Chunk c = e.getBlockPlaced().getChunk();
        int n = 0;
        for (BlockState st : c.getTileEntities(false)) if (st instanceof Hopper) n++;
        if (n >= max) {
            e.setCancelled(true);
            Text.send(e.getPlayer(), "&cBu chunk'ta en fazla " + max + " hopper olabilir.");
        }
    }
}
