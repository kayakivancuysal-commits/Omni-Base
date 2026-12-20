package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitTask;

import java.util.EnumSet;
import java.util.Set;

public class BannedItemsModule extends Module {
    private final Set<Material> banned = EnumSet.noneOf(Material.class);
    private BukkitTask task;

    public BannedItemsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "banned-items"; }
    @Override public String name() { return "Yasaklı Eşyalar"; }
    @Override public Category category() { return Category.ITEMS; }
    @Override public Material icon() { return Material.BARRIER; }
    @Override public String description() { return "config.yml'deki listedeki eşyaları üretimden, kullanımdan ve envanterden kaldırır."; }

    @Override
    protected void onEnable() {
        banned.clear();
        for (String n : plugin.getConfig().getStringList("settings.banned-items.list")) {
            Material m = Material.matchMaterial(n);
            if (m != null) banned.add(m);
            else plugin.getLogger().warning("Bilinmeyen eşya (banned-items): " + n);
        }
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) scan(p);
        }, 100L, 100L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        banned.clear();
    }

    private void scan(Player p) {
        PlayerInventory inv = p.getInventory();
        ItemStack[] c = inv.getContents(); // zırh ve offhand dahil
        for (int i = 0; i < c.length; i++) {
            if (c[i] != null && banned.contains(c[i].getType())) inv.setItem(i, null);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraft(CraftItemEvent e) {
        if (e.getRecipe() != null && banned.contains(e.getRecipe().getResult().getType())) {
            e.setCancelled(true);
            Text.send(e.getWhoClicked(), "&cBu eşya sunucuda yasak.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        ItemStack it = e.getItem();
        if (it != null && banned.contains(it.getType()) && e.getAction().isRightClick()) {
            e.setCancelled(true);
            Text.send(e.getPlayer(), "&cBu eşya sunucuda yasak.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (banned.contains(e.getItemInHand().getType())) e.setCancelled(true);
    }
}
