package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class VeinMinerModule extends Module {
    private boolean busy;

    public VeinMinerModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "vein-miner"; }
    @Override public String name() { return "Vein Miner"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.DIAMOND_PICKAXE; }
    @Override public String description() { return "Eğilerek (shift) cevher kırınca bağlı cevherlerin hepsini kırar."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-blocks","Maks. blok",Material.DIAMOND_PICKAXE,8,8,128));
    }

    private boolean isOre(Material m) {
        return m.name().endsWith("_ORE") || m == Material.ANCIENT_DEBRIS;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (busy) return;
        Player p = e.getPlayer();
        if (!p.isSneaking() || p.getGameMode() == GameMode.CREATIVE) return;
        Block origin = e.getBlock();
        Material type = origin.getType();
        if (!isOre(type)) return;
        ItemStack tool = p.getInventory().getItemInMainHand();
        if (!tool.getType().name().endsWith("_PICKAXE")) return;

        int max = plugin.getConfig().getInt("settings.vein-miner.max-blocks", 32);
        Set<Block> found = new LinkedHashSet<>();
        Deque<Block> queue = new ArrayDeque<>();
        found.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && found.size() < max) {
            Block b = queue.poll();
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        Block n = b.getRelative(dx, dy, dz);
                        if (found.size() < max && n.getType() == type && found.add(n)) queue.add(n);
                    }
        }

        busy = true;
        try {
            for (Block b : found) {
                if (b.equals(origin)) continue;
                ItemMeta meta = tool.getItemMeta();
                if (meta instanceof Damageable d) {
                    if (d.getDamage() + 1 >= tool.getType().getMaxDurability()) break;
                    d.setDamage(d.getDamage() + 1);
                    tool.setItemMeta(d);
                }
                b.breakNaturally(tool);
            }
            p.getInventory().setItemInMainHand(tool);
        } finally {
            busy = false;
        }
    }
}
