package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TeamsModule extends Module implements CommandHandler {
    static class Team {
        String name;
        UUID owner;
        Set<UUID> members = new LinkedHashSet<>();
        boolean ff = false;
    }

    private final Map<String, Team> teams = new HashMap<>();
    private final Map<UUID, String> invites = new HashMap<>();
    private File file;

    public TeamsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "teams"; }
    @Override public String name() { return "Takımlar"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.WHITE_BANNER; }
    @Override public String description() { return "/team ile takım kur, davet et, friendly fire ayarla."; }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "teams.yml");
        teams.clear();
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection s = y.getConfigurationSection("teams");
        if (s == null) return;
        for (String key : s.getKeys(false)) {
            try {
                Team t = new Team();
                t.name = s.getString(key + ".name", key);
                t.owner = UUID.fromString(Objects.requireNonNull(s.getString(key + ".owner")));
                for (String m : s.getStringList(key + ".members")) t.members.add(UUID.fromString(m));
                t.ff = s.getBoolean(key + ".ff", false);
                teams.put(key, t);
            } catch (Exception ex) {
                plugin.getLogger().warning("Takım okunamadı: " + key);
            }
        }
    }

    @Override
    protected void onDisable() {
        invites.clear();
    }

    private void save() {
        YamlConfiguration y = new YamlConfiguration();
        for (var en : teams.entrySet()) {
            Team t = en.getValue();
            String k = "teams." + en.getKey();
            y.set(k + ".name", t.name);
            y.set(k + ".owner", t.owner.toString());
            y.set(k + ".members", t.members.stream().map(UUID::toString).toList());
            y.set(k + ".ff", t.ff);
        }
        try {
            y.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("teams.yml kaydedilemedi: " + e.getMessage());
        }
    }

    private Team teamOf(UUID u) {
        for (Team t : teams.values()) if (t.members.contains(u)) return t;
        return null;
    }

    private void tell(Team t, String msg) {
        for (UUID u : t.members) {
            Player p = Bukkit.getPlayer(u);
            if (p != null) Text.send(p, msg);
        }
    }

    private String nameOf(UUID u) {
        String n = Bukkit.getOfflinePlayer(u).getName();
        return n == null ? u.toString().substring(0, 8) : n;
    }

    @Override
    public Set<String> commands() {
        return Set.of("team");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (a.length == 0) {
            Text.send(p, "Kullanım: /team create|invite|accept|leave|kick|disband|ff|info");
            return true;
        }
        Team mine = teamOf(p.getUniqueId());
        switch (a[0].toLowerCase()) {
            case "create" -> {
                if (mine != null) { Text.send(p, "&cZaten bir takımdasın."); return true; }
                if (a.length < 2 || !a[1].matches("[A-Za-z0-9_]{3,16}")) {
                    Text.send(p, "&cKullanım: /team create <ad> (3-16 harf/rakam)");
                    return true;
                }
                String key = a[1].toLowerCase();
                if (teams.containsKey(key)) { Text.send(p, "&cBu isim alınmış."); return true; }
                Team t = new Team();
                t.name = a[1];
                t.owner = p.getUniqueId();
                t.members.add(p.getUniqueId());
                teams.put(key, t);
                save();
                Text.send(p, "&aTakım kuruldu: &f" + t.name);
            }
            case "invite" -> {
                if (mine == null || !mine.owner.equals(p.getUniqueId())) { Text.send(p, "&cSadece takım sahibi davet edebilir."); return true; }
                if (a.length < 2) { Text.send(p, "&cKullanım: /team invite <oyuncu>"); return true; }
                Player t = Bukkit.getPlayerExact(a[1]);
                if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
                if (teamOf(t.getUniqueId()) != null) { Text.send(p, "&cO oyuncu zaten bir takımda."); return true; }
                invites.put(t.getUniqueId(), mine.name.toLowerCase());
                Text.send(p, "&aDavet gönderildi: &f" + t.getName());
                Text.send(t, "&e" + p.getName() + " seni &f" + mine.name + " &etakımına davet etti. Kabul: &f/team accept");
            }
            case "accept" -> {
                String key = invites.remove(p.getUniqueId());
                Team t = key == null ? null : teams.get(key);
                if (t == null) { Text.send(p, "&cBekleyen davetin yok."); return true; }
                if (mine != null) { Text.send(p, "&cZaten bir takımdasın."); return true; }
                t.members.add(p.getUniqueId());
                save();
                tell(t, "&a" + p.getName() + " takıma katıldı.");
            }
            case "leave" -> {
                if (mine == null) { Text.send(p, "&cBir takımda değilsin."); return true; }
                if (mine.owner.equals(p.getUniqueId())) { Text.send(p, "&cSahip ayrılamaz. /team disband kullan."); return true; }
                mine.members.remove(p.getUniqueId());
                save();
                Text.send(p, "&eTakımdan ayrıldın.");
                tell(mine, "&e" + p.getName() + " takımdan ayrıldı.");
            }
            case "kick" -> {
                if (mine == null || !mine.owner.equals(p.getUniqueId())) { Text.send(p, "&cSadece takım sahibi atabilir."); return true; }
                if (a.length < 2) { Text.send(p, "&cKullanım: /team kick <oyuncu>"); return true; }
                UUID target = null;
                for (UUID u : mine.members) if (nameOf(u).equalsIgnoreCase(a[1])) target = u;
                if (target == null || target.equals(p.getUniqueId())) { Text.send(p, "&cBöyle bir üye yok."); return true; }
                mine.members.remove(target);
                save();
                tell(mine, "&e" + a[1] + " takımdan atıldı.");
                Player tp = Bukkit.getPlayer(target);
                if (tp != null) Text.send(tp, "&cTakımdan atıldın.");
            }
            case "disband" -> {
                if (mine == null || !mine.owner.equals(p.getUniqueId())) { Text.send(p, "&cSadece takım sahibi dağıtabilir."); return true; }
                tell(mine, "&cTakım dağıtıldı.");
                teams.remove(mine.name.toLowerCase());
                save();
            }
            case "ff" -> {
                if (mine == null || !mine.owner.equals(p.getUniqueId())) { Text.send(p, "&cSadece takım sahibi değiştirebilir."); return true; }
                mine.ff = !mine.ff;
                save();
                tell(mine, "Friendly fire: " + (mine.ff ? "&aAÇIK" : "&cKAPALI"));
            }
            case "info" -> {
                if (mine == null) { Text.send(p, "&cBir takımda değilsin."); return true; }
                StringBuilder sb = new StringBuilder();
                for (UUID u : mine.members) sb.append(nameOf(u)).append(" ");
                Text.send(p, "&f" + mine.name + " &7| Sahip: &f" + nameOf(mine.owner)
                        + " &7| FF: " + (mine.ff ? "&aAçık" : "&cKapalı") + " &7| Üyeler: &f" + sb);
            }
            default -> Text.send(p, "&cBilinmeyen alt komut.");
        }
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) {
            List<String> out = new ArrayList<>();
            for (String s : List.of("create", "invite", "accept", "leave", "kick", "disband", "ff", "info"))
                if (s.startsWith(a[0].toLowerCase())) out.add(s);
            return out;
        }
        return List.of();
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        Player attacker = Util.attacker(e.getDamager());
        if (attacker == null || attacker.equals(victim)) return;
        Team t = teamOf(attacker.getUniqueId());
        if (t != null && !t.ff && t.members.contains(victim.getUniqueId())) {
            e.setCancelled(true);
            Text.send(attacker, "&cTakım arkadaşına vuramazsın. (/team ff)");
        }
    }
}
