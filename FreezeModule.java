package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FreezeModule extends Module implements CommandHandler {
    private final Set<UUID> frozen = ConcurrentHashMap.newKeySet();

    public FreezeModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "freeze"; }
    @Override public String name() { return "Dondurma"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.ICE; }
    @Override public String description() { return "/freeze <oyuncu> ile oyuncuyu olduğu yerde dondurur (hile kontrolü)."; }

    @Override
    protected void onDisable() {
        frozen.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("freeze");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length < 1) { Text.send(p, "Kullanım: /freeze <oyuncu>"); return true; }
        Player t = Bukkit.getPlayerExact(a[0]);
        if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
        if (frozen.remove(t.getUniqueId())) {
            Text.send(p, "&eÇözüldü: &f" + t.getName());
            Text.send(t, "&aArtık hareket edebilirsin.");
        } else {
            frozen.add(t.getUniqueId());
            Text.send(p, "&aDonduruldu: &f" + t.getName());
            Text.send(t, "&cDonduruldun! Bir yetkili seninle ilgilenecek, çıkma.");
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (!frozen.contains(e.getPlayer().getUniqueId())) return;
        Location f = e.getFrom(), t = e.getTo();
        if (t != null && (f.getX() != t.getX() || f.getY() != t.getY() || f.getZ() != t.getZ())) e.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        if (frozen.contains(e.getPlayer().getUniqueId())) {
            Bukkit.broadcast(Text.c("&c" + e.getPlayer().getName() + " donduruldukten sonra oyundan çıktı!"));
        }
    }
}
