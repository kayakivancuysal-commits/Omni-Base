package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.*;

public class VanishModule extends Module implements CommandHandler {
    private final Set<UUID> vanished = new HashSet<>();

    public VanishModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "vanish"; }
    @Override public String name() { return "Vanish"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.GLASS; }
    @Override public String description() { return "/vanish ile yetkililer oyunculardan gizlenir."; }

    public boolean isVanished(Player p) {
        return vanished.contains(p.getUniqueId());
    }

    @Override
    public Set<String> commands() {
        return Set.of("vanish");
    }

    @Override
    protected void onDisable() {
        for (UUID u : vanished) {
            Player v = Bukkit.getPlayer(u);
            if (v != null) for (Player o : Bukkit.getOnlinePlayers()) o.showPlayer(plugin, v);
        }
        vanished.clear();
    }

    @Override
    public boolean handle(Player p, String cmd, String[] args) {
        if (!p.hasPermission("omnibase.staff")) {
            Text.send(p, "&cYetkin yok.");
            return true;
        }
        if (vanished.remove(p.getUniqueId())) {
            for (Player o : Bukkit.getOnlinePlayers()) o.showPlayer(plugin, p);
            Text.send(p, "&eArtık görünürsün.");
        } else {
            vanished.add(p.getUniqueId());
            for (Player o : Bukkit.getOnlinePlayers()) {
                if (!o.equals(p) && !o.hasPermission("omnibase.staff")) o.hidePlayer(plugin, p);
            }
            Text.send(p, "&aGörünmezsin.");
        }
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player joined = e.getPlayer();
        if (joined.hasPermission("omnibase.staff")) return;
        for (UUID u : vanished) {
            Player v = Bukkit.getPlayer(u);
            if (v != null) joined.hidePlayer(plugin, v);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        vanished.remove(e.getPlayer().getUniqueId());
    }
}
