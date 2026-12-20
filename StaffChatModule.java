package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** /sc (yetkili sohbeti), /broadcast, /clearchat. */
public class StaffChatModule extends Module implements CommandHandler {
    private final Set<UUID> toggled = ConcurrentHashMap.newKeySet();

    public StaffChatModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "staff-chat"; }
    @Override public String name() { return "Yetkili Sohbeti"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.OAK_SIGN; }
    @Override public String description() { return "/sc <mesaj> veya /sc ile aç/kapa; /broadcast ve /clearchat."; }

    @Override
    protected void onDisable() {
        toggled.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("sc", "broadcast", "clearchat");
    }

    private void staffSend(Player from, String msg) {
        Component c = Text.c("&8[&cStaff&8] &7" + from.getName() + "&8: &f").append(Component.text(msg));
        for (Player s : Bukkit.getOnlinePlayers()) if (s.hasPermission("omnibase.staff")) s.sendMessage(c);
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        switch (cmd) {
            case "sc" -> {
                if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
                if (a.length == 0) {
                    if (!toggled.remove(p.getUniqueId())) {
                        toggled.add(p.getUniqueId());
                        Text.send(p, "&aYetkili sohbeti AÇIK. Yazdıkların sadece yetkililere gider.");
                    } else {
                        Text.send(p, "&eYetkili sohbeti KAPALI.");
                    }
                    return true;
                }
                staffSend(p, String.join(" ", a));
            }
            case "broadcast" -> {
                if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
                if (a.length == 0) { Text.send(p, "Kullanım: /broadcast <mesaj>"); return true; }
                Bukkit.broadcast(Text.c("&8[&bDuyuru&8] &f").append(Component.text(String.join(" ", a))));
            }
            case "clearchat" -> {
                if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
                for (Player o : Bukkit.getOnlinePlayers()) {
                    if (o.hasPermission("omnibase.staff")) continue;
                    for (int i = 0; i < 100; i++) o.sendMessage(Component.empty());
                }
                Bukkit.broadcast(Text.c("&8[&bSohbet&8] &eSohbet temizlendi."));
            }
        }
        return true;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        Player p = e.getPlayer();
        if (!toggled.contains(p.getUniqueId())) return;
        e.setCancelled(true);
        staffSend(p, net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(e.message()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        toggled.remove(e.getPlayer().getUniqueId());
    }
}
