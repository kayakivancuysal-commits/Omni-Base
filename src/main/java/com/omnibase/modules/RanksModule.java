package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.*;

/** Rütbeler: sohbet formatı, tab listesi, kafa üstü nametag öneki ve isim altı can göstergesi. */
public class RanksModule extends Module implements CommandHandler {
    private record Rank(String name, String prefix, int priority) {}

    private final NamespacedKey key = new NamespacedKey(plugin, "rank");
    private final Map<String, Rank> ranks = new LinkedHashMap<>();
    private final Map<String, Team> teams = new HashMap<>();
    private Rank defaultRank;

    public RanksModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "ranks"; }
    @Override public String name() { return "Rütbe ve Sohbet"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.GOLDEN_HELMET; }
    @Override public String description() { return "Rütbe öneki: sohbet, tab ve kafa üstü. /rank set|list|info"; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.flag("health-below-name", "İsim altında can", Material.RED_DYE));
    }

    @Override
    protected void onEnable() {
        ranks.clear();
        teams.clear();
        ConfigurationSection s = plugin.getConfig().getConfigurationSection("settings.ranks.list");
        if (s != null) {
            for (String k : s.getKeys(false)) {
                ranks.put(k.toLowerCase(), new Rank(k.toLowerCase(), s.getString(k + ".prefix", ""), s.getInt(k + ".priority", 0)));
            }
        }
        String def = plugin.getConfig().getString("settings.ranks.default", "member").toLowerCase();
        defaultRank = ranks.computeIfAbsent(def, n -> new Rank(n, "&7", 0));

        Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
        int idx = 0;
        for (Rank r : ranks.values()) {
            String tn = "ob" + String.format(Locale.ROOT, "%03d", 999 - Math.max(0, Math.min(999, r.priority()))) + "_" + idx++;
            Team t = sb.getTeam(tn);
            if (t == null) t = sb.registerNewTeam(tn);
            t.prefix(Text.c(r.prefix()));
            teams.put(r.name(), t);
        }
        if (plugin.getConfig().getBoolean("settings.ranks.health-below-name", true)) {
            Objective o = sb.getObjective("ob_health");
            if (o == null) o = sb.registerNewObjective("ob_health", Criteria.HEALTH, Text.c("&c❤"), RenderType.HEARTS);
            o.setDisplaySlot(DisplaySlot.BELOW_NAME);
        }
        for (Player p : Bukkit.getOnlinePlayers()) apply(p);
    }

    @Override
    protected void onDisable() {
        Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team t : teams.values()) {
            try {
                t.unregister();
            } catch (IllegalStateException ignored) {
            }
        }
        teams.clear();
        Objective o = sb.getObjective("ob_health");
        if (o != null) o.unregister();
        for (Player p : Bukkit.getOnlinePlayers()) p.playerListName(null);
    }

    private Rank rankOf(Player p) {
        String n = p.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        Rank r = n == null ? null : ranks.get(n);
        return r == null ? defaultRank : r;
    }

    private void apply(Player p) {
        Rank r = rankOf(p);
        for (Team t : teams.values()) t.removeEntry(p.getName());
        Team t = teams.get(r.name());
        if (t != null) t.addEntry(p.getName());
        p.playerListName(Text.c(r.prefix()).append(p.displayName()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        apply(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        for (Team t : teams.values()) t.removeEntry(e.getPlayer().getName());
    }

    @EventHandler
    public void onChat(AsyncChatEvent e) {
        Rank r = rankOf(e.getPlayer());
        String sep = plugin.getConfig().getString("settings.ranks.chat-separator", " &8» &f");
        e.renderer(ChatRenderer.viewerUnaware((source, name, message) ->
                Text.c(r.prefix()).append(name).append(Text.c(sep)).append(message)));
    }

    @Override
    public Set<String> commands() {
        return Set.of("rank");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length == 0) { Text.send(p, "Kullanım: /rank set <oyuncu> <rütbe> | list | info [oyuncu]"); return true; }
        switch (a[0].toLowerCase()) {
            case "list" -> {
                StringBuilder sb = new StringBuilder();
                for (Rank r : ranks.values()) sb.append(r.name()).append(" ");
                Text.send(p, "Rütbeler: &f" + sb);
            }
            case "info" -> {
                Player t = a.length > 1 ? Bukkit.getPlayerExact(a[1]) : p;
                if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
                Text.send(p, "&f" + t.getName() + " &7rütbesi: &f" + rankOf(t).name());
            }
            case "set" -> {
                if (a.length < 3) { Text.send(p, "Kullanım: /rank set <oyuncu> <rütbe>"); return true; }
                Player t = Bukkit.getPlayerExact(a[1]);
                Rank r = ranks.get(a[2].toLowerCase());
                if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
                if (r == null) { Text.send(p, "&cBöyle bir rütbe yok. /rank list"); return true; }
                t.getPersistentDataContainer().set(key, PersistentDataType.STRING, r.name());
                apply(t);
                Text.send(p, "&a" + t.getName() + " rütbesi: &f" + r.name());
                Text.send(t, "&aRütben güncellendi: &f" + r.name());
            }
            default -> Text.send(p, "&cBilinmeyen alt komut.");
        }
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) return List.of("set", "list", "info");
        if (a.length == 2) {
            List<String> out = new ArrayList<>();
            for (Player o : Bukkit.getOnlinePlayers()) out.add(o.getName());
            return out;
        }
        if (a.length == 3 && a[0].equalsIgnoreCase("set")) return new ArrayList<>(ranks.keySet());
        return List.of();
    }
}
