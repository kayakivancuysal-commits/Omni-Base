package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class SpawnProtectionModule extends Module {
    public SpawnProtectionModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "spawn-protection"; }
    @Override public String name() { return "Spawn Koruması"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.SHIELD; }
    @Override public String description() { return "Spawn çevresinde blok kırma/koyma ve PvP'yi engeller (yetkililer hariç)."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("radius", "Yarıçap (blok)", Material.SHIELD, 4, 4, 200));
    }

    private boolean inSpawn(Location l) {
        World w = l.getWorld();
        if (w == null || w.getEnvironment() != World.Environment.NORMAL) return false;
        Location s = w.getSpawnLocation();
        double r = plugin.getConfig().getDouble("settings.spawn-protection.radius", 16);
        double dx = l.getX() - s.getX();
        double dz = l.getZ() - s.getZ();
        return dx * dx + dz * dz <= r * r;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (e.getPlayer().hasPermission("omnibase.staff") || !inSpawn(e.getBlock().getLocation())) return;
        e.setCancelled(true);
        Text.send(e.getPlayer(), "&cSpawn bölgesi korumalı.");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (e.getPlayer().hasPermission("omnibase.staff") || !inSpawn(e.getBlock().getLocation())) return;
        e.setCancelled(true);
        Text.send(e.getPlayer(), "&cSpawn bölgesi korumalı.");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPvp(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        if (Util.attacker(e.getDamager()) == null) return;
        if (inSpawn(victim.getLocation())) e.setCancelled(true);
    }
}
