package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Set;

/** /ping ve /seen. */
public class InfoCommandsModule extends Module implements CommandHandler {
    public InfoCommandsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "info-commands"; }
    @Override public String name() { return "Ping ve Seen"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.COMPASS; }
    @Override public String description() { return "/ping ile gecikmeni, /seen <oyuncu> ile son görülmeyi gör."; }

    @Override
    public Set<String> commands() {
        return Set.of("ping", "seen");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (cmd.equals("ping")) {
            Player t = a.length > 0 ? Bukkit.getPlayerExact(a[0]) : p;
            if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
            Text.send(p, "&f" + t.getName() + " &7ping: &a" + t.getPing() + " ms");
            return true;
        }
        if (a.length < 1) { Text.send(p, "Kullanım: /seen <oyuncu>"); return true; }
        Player online = Bukkit.getPlayerExact(a[0]);
        if (online != null) { Text.send(p, "&f" + online.getName() + " &aşu an çevrimiçi."); return true; }
        OfflinePlayer op = Bukkit.getOfflinePlayerIfCached(a[0]);
        if (op == null || !op.hasPlayedBefore()) { Text.send(p, "&cBu oyuncu hiç girmemiş."); return true; }
        long mins = Math.max(0, (System.currentTimeMillis() - op.getLastSeen()) / 60000L);
        String when = mins >= 1440 ? (mins / 1440) + " gün" : mins >= 60 ? (mins / 60) + " saat" : mins + " dakika";
        Text.send(p, "&f" + a[0] + " &7en son &e" + when + " &7önce görüldü.");
        return true;
    }
}
