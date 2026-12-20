package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Set;

/** Belirli saatte bir uyarı verip sunucuyu kapatır. Sunucunun kapanınca kendini yeniden başlatan bir betiği olmalı. */
public class AutoRestartModule extends Module {
    private static final Set<Integer> WARN = Set.of(600, 300, 120, 60, 30, 10, 5, 4, 3, 2, 1);
    private BukkitTask task;
    private long left;

    public AutoRestartModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "auto-restart"; }
    @Override public String name() { return "Otomatik Yeniden Başlatma"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.REPEATER; }
    @Override public String description() { return "Her N saatte bir geri sayımla sunucuyu kapatır (yeniden başlatma betiği gerekir)."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("hours", "Aralık (saat)", Material.CLOCK, 1, 1, 48));
    }

    @Override
    protected void onEnable() {
        left = plugin.getConfig().getLong("settings.auto-restart.hours", 6) * 3600L;
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            left--;
            if (left > 0 && left <= Integer.MAX_VALUE && WARN.contains((int) left)) {
                String t = left >= 60 ? (left / 60) + " dakika" : left + " saniye";
                Bukkit.broadcast(Text.c("&8[&cRestart&8] &eSunucu &f" + t + " &esonra yeniden başlayacak!"));
            }
            if (left <= 0) {
                for (Player p : Bukkit.getOnlinePlayers()) p.kick(Text.c("&eSunucu yeniden başlatılıyor.\n&7Birazdan tekrar girebilirsin."));
                Bukkit.shutdown();
            }
        }, 20L, 20L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }
}
