package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.EnumSet;
import java.util.Set;

public class AutoReplantModule extends Module {
    private static final Set<Material> CROPS = EnumSet.of(
            Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS, Material.NETHER_WART);

    public AutoReplantModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "auto-replant"; }
    @Override public String name() { return "Otomatik Ekim"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.WHEAT_SEEDS; }
    @Override public String description() { return "Olgun ürünü kırınca aynı ürün otomatik yeniden ekilir."; }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Block b = e.getBlock();
        Material t = b.getType();
        if (!CROPS.contains(t) || e.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        if (!(b.getBlockData() instanceof Ageable a) || a.getAge() < a.getMaximumAge()) return;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!b.getType().isAir()) return;
            Material below = b.getRelative(0, -1, 0).getType();
            if (t == Material.NETHER_WART ? below != Material.SOUL_SAND : below != Material.FARMLAND) return;
            b.setType(t);
            BlockData d = b.getBlockData();
            if (d instanceof Ageable na) {
                na.setAge(0);
                b.setBlockData(na);
            }
        });
    }
}
