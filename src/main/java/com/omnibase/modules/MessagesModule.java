package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/** /msg, /r ve /ignore. Mesaj metni düz yazı olarak gönderilir (renk kodu enjekte edilemez). */
public class MessagesModule extends Module implements CommandHandler {
    private final NamespacedKey ignoreKey = new NamespacedKey(plugin, "ignored");
    private final Map<UUID, UUID> last = new HashMap<>();

    public MessagesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "messages"; }
    @Override public String name() { return "Özel Mesaj"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.WRITABLE_BOOK; }
    @Override public String description() { return "/msg, /r (cevapla) ve /ignore (engelle)."; }

    @Override
    protected void onDisable() {
        last.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("msg", "r", "ignore");
    }

    private Set<String> ignored(Player p) {
        String s = p.getPersistentDataContainer().getOrDefault(ignoreKey, PersistentDataType.STRING, "");
        Set<String> set = new HashSet<>(Arrays.asList(s.split(",")));
        set.remove("");
        return set;
    }

    private void send(Player from, Player to, String text) {
        if (ignored(to).contains(from.getUniqueId().toString())) {
            Text.send(from, "&cBu oyuncu seni engellemiş.");
            return;
        }
        from.sendMessage(Text.c("&8[&7Sen &8-> &f" + to.getName() + "&8] &f").append(Component.text(text)));
        to.sendMessage(Text.c("&8[&f" + from.getName() + " &8-> &7Sen&8] &f").append(Component.text(text)));
        last.put(from.getUniqueId(), to.getUniqueId());
        last.put(to.getUniqueId(), from.getUniqueId());
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        switch (cmd) {
            case "msg" -> {
                if (a.length < 2) { Text.send(p, "Kullanım: /msg <oyuncu> <mesaj>"); return true; }
                Player t = Bukkit.getPlayerExact(a[0]);
                if (t == null || t.equals(p)) { Text.send(p, "&cOyuncu bulunamadı."); return true; }
                send(p, t, String.join(" ", Arrays.copyOfRange(a, 1, a.length)));
            }
            case "r" -> {
                if (a.length < 1) { Text.send(p, "Kullanım: /r <mesaj>"); return true; }
                UUID id = last.get(p.getUniqueId());
                Player t = id == null ? null : Bukkit.getPlayer(id);
                if (t == null) { Text.send(p, "&cCevaplayacak kimse yok."); return true; }
                send(p, t, String.join(" ", a));
            }
            case "ignore" -> {
                if (a.length < 1) { Text.send(p, "Kullanım: /ignore <oyuncu>"); return true; }
                Player t = Bukkit.getPlayerExact(a[0]);
                if (t == null || t.equals(p)) { Text.send(p, "&cOyuncu bulunamadı."); return true; }
                Set<String> set = ignored(p);
                String id = t.getUniqueId().toString();
                if (!set.remove(id)) {
                    set.add(id);
                    Text.send(p, "&e" + t.getName() + " engellendi.");
                } else {
                    Text.send(p, "&aEngel kaldırıldı: &f" + t.getName());
                }
                p.getPersistentDataContainer().set(ignoreKey, PersistentDataType.STRING, String.join(",", set));
            }
        }
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        last.remove(e.getPlayer().getUniqueId());
    }
}
