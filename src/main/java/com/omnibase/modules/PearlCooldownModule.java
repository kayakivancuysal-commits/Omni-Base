package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Material;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.ProjectileLaunchEvent;

public class PearlCooldownModule extends Module {
    public PearlCooldownModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "pearl-cooldown"; }
    @Override public String name() { return "Ender Pearl Bekleme"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.ENDER_PEARL; }
    @Override public String description() { return "Ender pearl atışları arasına ayarlanabilir bekleme süresi koyar."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("seconds","Bekleme (sn)",Material.ENDER_PEARL,1,0,60));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onLaunch(ProjectileLaunchEvent e) {
        if (e.getEntity() instanceof EnderPearl pearl && pearl.getShooter() instanceof Player p) {
            int secs = plugin.getConfig().getInt("settings.pearl-cooldown.seconds", 10);
            p.setCooldown(Material.ENDER_PEARL, secs * 20);
        }
    }
}
