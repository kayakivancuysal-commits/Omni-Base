package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RespawnProtectionModule extends Module {
    private final Map<UUID, Long> until = new HashMap<>();

    public RespawnProtectionModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "respawn-protection"; }
    @Override public String name() { return "Doğma Koruması"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.TOTEM_OF_UNDYING; }
    @Override public String description() { return "Yeniden doğan oyuncu kısa süre hasar almaz (saldırırsa biter)."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("seconds", "Koruma süresi (sn)", Material.CLOCK, 1, 1, 30));
    }

    @Override
    protected void onDisable() {
        until.clear();
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        int secs = plugin.getConfig().getInt("settings.respawn-protection.seconds", 5);
        until.put(e.getPlayer().getUniqueId(), System.currentTimeMillis() + secs * 1000L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Long u = until.get(p.getUniqueId());
        if (u == null) return;
        if (System.currentTimeMillis() < u) e.setCancelled(true);
        else until.remove(p.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        Player a = Util.attacker(e.getDamager());
        if (a != null) until.remove(a.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        until.remove(e.getPlayer().getUniqueId());
    }
}
