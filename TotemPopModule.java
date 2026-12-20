package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TotemPopModule extends Module {
    private final Map<UUID, Integer> pops = new HashMap<>();

    public TotemPopModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "totem-pop"; }
    @Override public String name() { return "Totem Patlama Mesajı"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.TOTEM_OF_UNDYING; }
    @Override public String description() { return "Birinin totemi patlayınca yakındakilere bildirir ve sayar."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onDisable() {
        pops.clear();
    }

    @EventHandler(ignoreCancelled = true)
    public void onPop(EntityResurrectEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        int n = pops.merge(p.getUniqueId(), 1, Integer::sum);
        for (Player o : p.getWorld().getPlayers()) {
            if (o.getLocation().distanceSquared(p.getLocation()) <= 900) {
                Text.send(o, "&e" + p.getName() + " &7totemini patlattı! &8(#" + n + ")");
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        pops.remove(e.getPlayer().getUniqueId());
    }
}
