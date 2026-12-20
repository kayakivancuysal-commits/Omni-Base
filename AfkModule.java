package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AfkModule extends Module {
    private final Map<UUID, Long> last = new ConcurrentHashMap<>();
    private final Set<UUID> afk = ConcurrentHashMap.newKeySet();
    private BukkitTask task;

    public AfkModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "afk"; }
    @Override public String name() { return "AFK Sistemi"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.CLOCK; }
    @Override public String description() { return "Hareketsiz oyuncuyu AFK ilan eder, istenirse atar."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("afk-seconds", "AFK süresi (sn)", Material.CLOCK, 30, 30, 3600),
            Setting.num("kick-seconds", "AFK kick (sn, 0=kapalı)", Material.BARRIER, 60, 0, 7200));
    }

    @Override
    protected void onEnable() {
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) last.put(p.getUniqueId(), now);
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::check, 100L, 100L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        last.clear();
        afk.clear();
    }

    private void check() {
        long now = System.currentTimeMillis();
        long afkMs = plugin.getConfig().getLong("settings.afk.afk-seconds", 300) * 1000L;
        long kickMs = plugin.getConfig().getLong("settings.afk.kick-seconds", 0) * 1000L;
        for (Player p : Bukkit.getOnlinePlayers()) {
            long idle = now - last.getOrDefault(p.getUniqueId(), now);
            if (idle >= afkMs && afk.add(p.getUniqueId())) {
                Bukkit.broadcast(Text.c("&7" + p.getName() + " artık AFK."));
            }
            if (kickMs > 0 && idle >= kickMs && !p.hasPermission("omnibase.staff")) {
                p.kick(Text.c("&cAFK olduğun için atıldın."));
            }
        }
    }

    private void active(Player p) {
        last.put(p.getUniqueId(), System.currentTimeMillis());
        if (afk.remove(p.getUniqueId())) Bukkit.broadcast(Text.c("&7" + p.getName() + " geri döndü."));
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (e.hasChangedPosition()) active(e.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncChatEvent e) {
        last.put(e.getPlayer().getUniqueId(), System.currentTimeMillis());
        afk.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        active(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        last.remove(e.getPlayer().getUniqueId());
        afk.remove(e.getPlayer().getUniqueId());
    }
}
