package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockIgniteEvent.IgniteCause;

public class NoFireSpreadModule extends Module {
    public NoFireSpreadModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "no-fire-spread"; }
    @Override public String name() { return "Yangın Yayılmasın"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.FLINT_AND_STEEL; }
    @Override public String description() { return "Ateş yayılmaz ve blokları yakmaz (lav ateşi dahil)."; }
    @Override public boolean defaultOn() { return false; }

    @EventHandler(ignoreCancelled = true)
    public void onBurn(BlockBurnEvent e) {
        e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent e) {
        if (e.getCause() == IgniteCause.SPREAD || e.getCause() == IgniteCause.LAVA) e.setCancelled(true);
    }
}
