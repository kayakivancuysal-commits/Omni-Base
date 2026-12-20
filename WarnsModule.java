package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class WarnsModule extends Module implements CommandHandler {
    private File file;
    private YamlConfiguration data;

    public WarnsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "warns"; }
    @Override public String name() { return "Uyarı Geçmişi"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.PAPER; }
    @Override public String description() { return "/warn, /warns, /clearwarns. Belirli uyarıda otomatik kick."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("kick-at", "Kaç uyarıda kick (0=kapalı)", Material.PAPER, 1, 0, 20));
    }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "warns.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    private void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("warns.yml kaydedilemedi: " + e.getMessage());
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("warn", "warns", "clearwarns");
    }

    private UUID uuidOf(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) return online.getUniqueId();
        OfflinePlayer op = Bukkit.getOfflinePlayerIfCached(name);
        return op == null ? null : op.getUniqueId();
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length < 1) { Text.send(p, "Kullanım: /" + cmd + " <oyuncu>" + (cmd.equals("warn") ? " <sebep>" : "")); return true; }
        UUID u = uuidOf(a[0]);
        if (u == null) { Text.send(p, "&cOyuncu bulunamadı."); return true; }
        String path = u.toString();
        switch (cmd) {
            case "warn" -> {
                String reason = a.length > 1 ? String.join(" ", Arrays.copyOfRange(a, 1, a.length)) : "Sebep belirtilmedi";
                List<String> list = new ArrayList<>(data.getStringList(path));
                list.add(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM HH:mm")) + " | " + p.getName() + " | " + reason);
                data.set(path, list);
                save();
                Text.send(p, "&aUyarıldı: &f" + a[0] + " &7(" + list.size() + " uyarı)");
                Player t = Bukkit.getPlayer(u);
                if (t != null) {
                    Text.send(t, "&cUyarıldın: &f" + reason);
                    int kickAt = plugin.getConfig().getInt("settings.warns.kick-at", 3);
                    if (kickAt > 0 && list.size() >= kickAt) t.kick(Text.c("&c" + list.size() + " uyarıya ulaştın.\n&7Son sebep: " + reason));
                }
            }
            case "warns" -> {
                List<String> list = data.getStringList(path);
                if (list.isEmpty()) { Text.send(p, "&7Uyarı yok."); return true; }
                for (String s : list) Text.send(p, "&f" + s);
            }
            case "clearwarns" -> {
                data.set(path, null);
                save();
                Text.send(p, "&eUyarılar temizlendi.");
            }
        }
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        List<String> out = new ArrayList<>();
        if (a.length == 1) for (Player o : Bukkit.getOnlinePlayers()) if (o.getName().toLowerCase().startsWith(a[0].toLowerCase())) out.add(o.getName());
        return out;
    }
}
