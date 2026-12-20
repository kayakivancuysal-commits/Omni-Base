package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PunishmentsModule extends Module implements CommandHandler {
    private record Pun(long until, String reason) {
        boolean active() {
            return until < 0 || System.currentTimeMillis() < until;
        }
    }

    private final Map<UUID, Pun> bans = new ConcurrentHashMap<>();
    private final Map<UUID, Pun> mutes = new ConcurrentHashMap<>();
    private File file;

    public PunishmentsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "punishments"; }
    @Override public String name() { return "Cezalar"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.IRON_BARS; }
    @Override public String description() { return "/punish ban|mute|kick, /unpunish. Süreli ve kalıcı cezalar."; }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "punish.yml");
        bans.clear();
        mutes.clear();
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
        load(y, "bans", bans);
        load(y, "mutes", mutes);
    }

    private void load(YamlConfiguration y, String root, Map<UUID, Pun> into) {
        ConfigurationSection s = y.getConfigurationSection(root);
        if (s == null) return;
        for (String k : s.getKeys(false)) {
            try {
                into.put(UUID.fromString(k), new Pun(s.getLong(k + ".until", -1), s.getString(k + ".reason", "-")));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private synchronized void save() {
        YamlConfiguration y = new YamlConfiguration();
        for (var en : bans.entrySet()) {
            y.set("bans." + en.getKey() + ".until", en.getValue().until());
            y.set("bans." + en.getKey() + ".reason", en.getValue().reason());
        }
        for (var en : mutes.entrySet()) {
            y.set("mutes." + en.getKey() + ".until", en.getValue().until());
            y.set("mutes." + en.getKey() + ".reason", en.getValue().reason());
        }
        try {
            y.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("punish.yml kaydedilemedi: " + e.getMessage());
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("punish", "unpunish");
    }

    private static final Pattern DUR = Pattern.compile("(\\d+)([smhd])");

    /** perm = -1, geçersiz = null, diğerleri bitiş zamanı (ms). */
    private Long parse(String s) {
        if (s.equalsIgnoreCase("perm")) return -1L;
        Matcher m = DUR.matcher(s.toLowerCase());
        if (!m.matches()) return null;
        long n = Long.parseLong(m.group(1));
        long mult = switch (m.group(2)) {
            case "s" -> 1000L;
            case "m" -> 60_000L;
            case "h" -> 3_600_000L;
            default -> 86_400_000L;
        };
        return System.currentTimeMillis() + n * mult;
    }

    private String left(long until) {
        if (until < 0) return "kalıcı";
        long mins = Math.max(1, (until - System.currentTimeMillis()) / 60000);
        return mins + " dk";
    }

    private UUID uuidOf(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) return online.getUniqueId();
        OfflinePlayer op = Bukkit.getOfflinePlayerIfCached(name);
        return op == null ? null : op.getUniqueId();
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) {
            Text.send(p, "&cYetkin yok.");
            return true;
        }
        if (cmd.equals("unpunish")) {
            if (a.length < 2) { Text.send(p, "Kullanım: /unpunish <ban|mute> <oyuncu>"); return true; }
            UUID u = uuidOf(a[1]);
            if (u == null) { Text.send(p, "&cOyuncu bulunamadı."); return true; }
            Pun removed = a[0].equalsIgnoreCase("ban") ? bans.remove(u) : mutes.remove(u);
            save();
            Text.send(p, removed == null ? "&cAktif ceza yok." : "&aCeza kaldırıldı.");
            return true;
        }
        if (a.length < 2) {
            Text.send(p, "Kullanım: /punish ban|mute <oyuncu> <süre: 10m 2h 7d perm> [sebep] | /punish kick <oyuncu> [sebep]");
            return true;
        }
        String type = a[0].toLowerCase();
        UUID u = uuidOf(a[1]);
        if (u == null) { Text.send(p, "&cOyuncu bulunamadı (hiç girmemiş olabilir)."); return true; }
        Player online = Bukkit.getPlayer(u);

        if (type.equals("kick")) {
            String reason = a.length > 2 ? String.join(" ", Arrays.copyOfRange(a, 2, a.length)) : "Sebep belirtilmedi";
            if (online == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
            online.kick(Text.c("&cAtıldın!\n&7Sebep: " + reason));
            Text.send(p, "&aAtıldı: &f" + a[1]);
            return true;
        }
        if (!type.equals("ban") && !type.equals("mute")) { Text.send(p, "&cTür: ban, mute veya kick"); return true; }
        if (a.length < 3) { Text.send(p, "&cSüre gir: 10m, 2h, 7d veya perm"); return true; }
        Long until = parse(a[2]);
        if (until == null) { Text.send(p, "&cGeçersiz süre."); return true; }
        String reason = a.length > 3 ? String.join(" ", Arrays.copyOfRange(a, 3, a.length)) : "Sebep belirtilmedi";
        Pun pun = new Pun(until, reason);
        if (type.equals("ban")) {
            bans.put(u, pun);
            if (online != null) online.kick(Text.c("&cBanlandın!\n&7Sebep: " + reason + "\n&7Süre: " + left(until)));
        } else {
            mutes.put(u, pun);
            if (online != null) Text.send(online, "&cSusturuldun. Sebep: &f" + reason + " &7(" + left(until) + ")");
        }
        save();
        Text.send(p, "&aUygulandı: &f" + type + " " + a[1] + " &7(" + left(until) + ")");
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) {
            List<String> t = cmd.equals("punish") ? List.of("ban", "mute", "kick") : List.of("ban", "mute");
            return t.stream().filter(s -> s.startsWith(a[0].toLowerCase())).toList();
        }
        if (a.length == 2) {
            List<String> out = new ArrayList<>();
            for (Player o : Bukkit.getOnlinePlayers()) if (o.getName().toLowerCase().startsWith(a[1].toLowerCase())) out.add(o.getName());
            return out;
        }
        return List.of();
    }

    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent e) {
        Pun b = bans.get(e.getUniqueId());
        if (b == null) return;
        if (b.active()) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                    Text.c("&cBanlısın!\n&7Sebep: " + b.reason() + "\n&7Kalan: " + left(b.until())));
        } else {
            bans.remove(e.getUniqueId());
            save();
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent e) {
        Pun m = mutes.get(e.getPlayer().getUniqueId());
        if (m == null) return;
        if (m.active()) {
            e.setCancelled(true);
            Text.send(e.getPlayer(), "&cSusturuldun. Kalan: &f" + left(m.until()));
        } else {
            mutes.remove(e.getPlayer().getUniqueId());
            save();
        }
    }
}
