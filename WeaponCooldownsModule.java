package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.EnumMap;
import java.util.Map;

public class WeaponCooldownsModule extends Module {
    private final Map<Material, Integer> cooldowns = new EnumMap<>(Material.class);

    public WeaponCooldownsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "weapon-cooldowns"; }
    @Override public String name() { return "Silah Beklemeleri"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.NETHERITE_SWORD; }
    @Override public String description() { return "Mace gibi silahlara vuruş sonrası bekleme süresi koyar (config'de liste)."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onEnable() {
        cooldowns.clear();
        ConfigurationSection s = plugin.getConfig().getConfigurationSection("settings.weapon-cooldowns.list");
        if (s == null) return;
        for (String k : s.getKeys(false)) {
            Material m = Material.matchMaterial(k);
            if (m != null) cooldowns.put(m, s.getInt(k));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player p)) return;
        Material m = p.getInventory().getItemInMainHand().getType();
        Integer secs = cooldowns.get(m);
        if (secs != null && secs > 0) p.setCooldown(m, secs * 20);
    }
}
