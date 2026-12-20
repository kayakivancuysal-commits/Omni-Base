package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CommandSpyModule extends Module implements CommandHandler {
    private final Set<UUID> spies = ConcurrentHashMap.newKeySet();

    public CommandSpyModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "command-spy"; }
    @Override public String name() { return "Komut Casusu"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.ENDER_EYE; }
    @Override public String description() { return "/cspy ile oyuncuların yazdığı komutları görürsün."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onDisable() {
        spies.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("cspy");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        if (spies.remove(p.getUniqueId())) {
            Text.send(p, "&eKomut casusu KAPALI.");
        } else {
            spies.add(p.getUniqueId());
            Text.send(p, "&aKomut casusu AÇIK.");
        }
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player sender = e.getPlayer();
        if (sender.hasPermission("omnibase.staff")) return;
        Component c = Text.c("&8[&6Spy&8] &7" + sender.getName() + "&8: &f").append(Component.text(e.getMessage()));
        for (UUID id : spies) {
            Player s = Bukkit.getPlayer(id);
            if (s != null) s.sendMessage(c);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        spies.remove(e.getPlayer().getUniqueId());
    }
}
