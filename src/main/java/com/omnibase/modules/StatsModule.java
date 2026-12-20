package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class StatsModule extends Module implements CommandHandler {
    public StatsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "stats"; }
    @Override public String name() { return "İstatistikler"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.KNOWLEDGE_BOOK; }
    @Override public String description() { return "/stats [oyuncu]: öldürme, ölüm, K/D ve oynama süresi."; }

    @Override
    public Set<String> commands() {
        return Set.of("stats");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        Player t = a.length > 0 ? Bukkit.getPlayerExact(a[0]) : p;
        if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
        int kills = t.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = t.getStatistic(Statistic.DEATHS);
        int mobs = t.getStatistic(Statistic.MOB_KILLS);
        double hours = t.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20.0 / 3600.0;
        double kdr = deaths == 0 ? kills : (double) kills / deaths;
        Text.send(p, "&b" + t.getName() + " &7istatistikleri:");
        Text.send(p, String.format(Locale.ROOT, "&fÖldürme: &a%d &7| &fÖlüm: &c%d &7| &fK/D: &e%.2f", kills, deaths, kdr));
        Text.send(p, String.format(Locale.ROOT, "&fMob öldürme: &a%d &7| &fOynama: &e%.1f saat", mobs, hours));
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        List<String> out = new ArrayList<>();
        if (a.length == 1) for (Player o : Bukkit.getOnlinePlayers()) if (o.getName().toLowerCase().startsWith(a[0].toLowerCase())) out.add(o.getName());
        return out;
    }
}
