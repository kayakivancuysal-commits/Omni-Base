package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ElytraRulesModule extends Module {
    public ElytraRulesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "elytra-rules"; }
    @Override public String name() { return "Elytra Kuralları"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.ELYTRA; }
    @Override public String description() { return "Havada roket kullanımına bekleme süresi koyar (0 = tamamen yasak)."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("boost-cooldown-seconds", "Roket bekleme (sn, 0=yasak)", Material.FIREWORK_ROCKET, 1, 0, 60));
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (!e.getAction().isRightClick()) return;
        ItemStack it = e.getItem();
        if (it == null || it.getType() != Material.FIREWORK_ROCKET) return;
        Player p = e.getPlayer();
        if (!p.isGliding()) return;
        int secs = plugin.getConfig().getInt("settings.elytra-rules.boost-cooldown-seconds", 5);
        if (secs <= 0) {
            e.setCancelled(true);
            Text.send(p, "&cHavada roket kullanımı yasak.");
            return;
        }
        if (p.hasCooldown(Material.FIREWORK_ROCKET)) {
            e.setCancelled(true);
            return;
        }
        p.setCooldown(Material.FIREWORK_ROCKET, secs * 20);
    }
}
