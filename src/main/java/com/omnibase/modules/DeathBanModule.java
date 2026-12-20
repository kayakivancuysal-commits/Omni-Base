package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Death Ban: ölen oyuncu belirli süre sunucuya giremez. */
public class DeathBanModule extends Module {
    private final Map<UUID, Long> bans = new ConcurrentHashMap<>();
    private File file;

    public DeathBanModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "death-ban"; }
    @Override public String name() { return "Death Ban"; }
    @Override public Category category() { return Category.SMP; }
    @Override public Material icon() { return Material.WITHER_SKELETON_SKULL; }
    @Override public String description() { return "Ölen oyuncu belirli bir süre sunucuya giremez."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("minutes", "Ban süresi (dk)", Material.CLOCK, 5, 1, 1440));
    }
    @Override public List<String> rules() {
        return List.of("Ölürsen bir süre sunucuya giremezsin.");
    }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "deathban.yml");
        bans.clear();
        YamlConfiguration y = YamlConfiguration.loadConfiguration(file);
        for (String k : y.getKeys(false)) {
            try {
                bans.put(UUID.fromString(k), y.getLong(k));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private synchronized void save() {
        YamlConfiguration y = new YamlConfiguration();
        for (var en : bans.entrySet()) y.set(en.getKey().toString(), en.getValue());
        try {
            y.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("deathban.yml kaydedilemedi: " + e.getMessage());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getPlayer();
        if (p.hasPermission("omnibase.deathban.bypass")) return;
        long mins = plugin.getConfig().getLong("settings.death-ban.minutes", 30);
        if (mins <= 0) return;
        bans.put(p.getUniqueId(), System.currentTimeMillis() + mins * 60_000L);
        save();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline()) p.kick(Text.c("&cÖldün!\n&7" + mins + " dakika sonra tekrar girebilirsin."));
        }, 40L);
    }

    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent e) {
        Long until = bans.get(e.getUniqueId());
        if (until == null) return;
        long left = until - System.currentTimeMillis();
        if (left > 0) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                    Text.c("&cDeath Ban aktif!\n&7Kalan: " + (left / 60000 + 1) + " dk"));
        } else {
            bans.remove(e.getUniqueId());
            save();
        }
    }
}
