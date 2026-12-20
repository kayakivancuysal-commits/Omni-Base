package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.entity.Player;

public class DamageLimitModule extends Module {
    public DamageLimitModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "damage-limit"; }
    @Override public String name() { return "Hasar Limiti"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.MACE; }
    @Override public String description() { return "Oyuncudan oyuncuya tek vuruş hasarına üst sınır koyar (mace dahil)."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max","Maks. hasar",Material.MACE,1,2,40));
    }
    @Override public boolean defaultOn() { return false; }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        if (Util.attacker(e.getDamager()) == null) return;
        double max = plugin.getConfig().getDouble("settings.damage-limit.max", 14.0);
        if (e.getDamage() > max) e.setDamage(max);
    }
}
