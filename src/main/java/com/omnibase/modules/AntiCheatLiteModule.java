package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Basit hile kontrolleri. Çoğu sadece yetkililere uyarı verir; ceza vermez. */
public class AntiCheatLiteModule extends Module {
    private final Map<UUID, Integer> clicks = new HashMap<>();
    private final Map<UUID, Integer> breaks = new HashMap<>();
    private final Map<String, Long> lastAlert = new HashMap<>();
    private BukkitTask task;

    public AntiCheatLiteModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "anticheat-lite"; }
    @Override public String name() { return "Anti-Cheat Lite"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.SPYGLASS; }
    @Override public String description() { return "Reach, auto-click, nuker ve hız şüphesini yetkililere bildirir."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-reach", "Maks. vuruş mesafesi", Material.STICK, 0.5, 4, 10),
            Setting.num("max-cps", "Maks. tık/sn", Material.LEVER, 2, 15, 60),
            Setting.num("max-breaks", "Maks. blok kırma/sn", Material.IRON_PICKAXE, 2, 6, 40),
            Setting.num("max-speed", "Maks. hız (blok/adım)", Material.FEATHER, 0.1, 0.5, 3));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            clicks.clear();
            breaks.clear();
        }, 20L, 20L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        clicks.clear();
        breaks.clear();
        lastAlert.clear();
    }

    private double cfg(String key, double def) {
        return plugin.getConfig().getDouble("settings.anticheat-lite." + key, def);
    }

    private void alert(Player p, String what) {
        String k = p.getUniqueId() + what;
        long now = System.currentTimeMillis();
        Long last = lastAlert.get(k);
        if (last != null && now - last < 5000) return;
        lastAlert.put(k, now);
        for (Player s : Bukkit.getOnlinePlayers()) {
            if (s.hasPermission("omnibase.staff")) Text.send(s, "&c[AC] &f" + p.getName() + " &7şüpheli: " + what);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player a) || a.getGameMode() != GameMode.SURVIVAL) return;
        if (!a.getWorld().equals(e.getEntity().getWorld())) return;
        double d = a.getLocation().distance(e.getEntity().getLocation());
        if (d > cfg("max-reach", 6.0)) {
            e.setCancelled(true);
            alert(a, String.format(java.util.Locale.ROOT, "reach %.1f blok", d));
        }
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent e) {
        Player p = e.getPlayer();
        int n = clicks.merge(p.getUniqueId(), 1, Integer::sum);
        if (n > cfg("max-cps", 30)) alert(p, "auto-click (" + n + " tık/sn)");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (p.getGameMode() != GameMode.SURVIVAL) return;
        int n = breaks.merge(p.getUniqueId(), 1, Integer::sum);
        if (n > cfg("max-breaks", 14)) {
            e.setCancelled(true);
            alert(p, "nuker (" + n + " blok/sn)");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (e.getTo() == null) return;
        if (p.getGameMode() != GameMode.SURVIVAL && p.getGameMode() != GameMode.ADVENTURE) return;
        if (p.isGliding() || p.isInsideVehicle() || p.isFlying() || p.getAllowFlight() || p.isRiptiding()) return;
        if (p.hasPotionEffect(PotionEffectType.SPEED) || p.getVelocity().lengthSquared() > 0.25) return;
        double dx = e.getTo().getX() - e.getFrom().getX();
        double dz = e.getTo().getZ() - e.getFrom().getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        if (h > cfg("max-speed", 1.0)) alert(p, String.format(java.util.Locale.ROOT, "hız %.2f blok/adım", h));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        clicks.remove(e.getPlayer().getUniqueId());
        breaks.remove(e.getPlayer().getUniqueId());
    }
}
