package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class DeathChestModule extends Module {
    private record Owner(UUID uuid, long until) {}

    private final Map<Block, Owner> chests = new HashMap<>();

    public DeathChestModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "death-chest"; }
    @Override public String name() { return "Ölüm Sandığı"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.CHEST; }
    @Override public String description() { return "Öldüğünde eşyaların sandığa konur, bir süre sadece sana açık."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("protect-seconds","Koruma (sn)",Material.CHEST,10,0,600));
    }

    @Override
    protected void onDisable() {
        chests.clear();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (e.getKeepInventory() || e.getDrops().isEmpty()) return;
        Player p = e.getPlayer();
        Block b = p.getLocation().getBlock();
        if (!b.getType().isAir() && !b.isReplaceable()) b = b.getRelative(0, 1, 0);
        if (!b.getType().isAir() && !b.isReplaceable()) return;

        b.setType(Material.CHEST);
        Chest chest = (Chest) b.getState();
        Inventory inv = chest.getBlockInventory();
        for (ItemStack it : new ArrayList<>(e.getDrops())) {
            Map<Integer, ItemStack> left = inv.addItem(it);
            for (ItemStack rest : left.values()) b.getWorld().dropItemNaturally(b.getLocation(), rest);
        }
        e.getDrops().clear();

        int secs = plugin.getConfig().getInt("settings.death-chest.protect-seconds", 60);
        chests.put(b, new Owner(p.getUniqueId(), System.currentTimeMillis() + secs * 1000L));
        Text.send(p, "&eEşyaların sandıkta: &f" + b.getX() + " " + b.getY() + " " + b.getZ());
    }

    private boolean blocked(Player p, Block b) {
        Owner o = chests.get(b);
        if (o == null) return false;
        if (System.currentTimeMillis() > o.until()) {
            chests.remove(b);
            return false;
        }
        return !o.uuid().equals(p.getUniqueId()) && !p.hasPermission("omnibase.deathchest.bypass");
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null) return;
        if (blocked(e.getPlayer(), e.getClickedBlock())) {
            e.setCancelled(true);
            Text.send(e.getPlayer(), "&cBu sandık şu an korumalı.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (blocked(e.getPlayer(), e.getBlock())) {
            e.setCancelled(true);
            Text.send(e.getPlayer(), "&cBu sandık şu an korumalı.");
        }
    }
}
