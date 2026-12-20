package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public class AnnouncementsModule extends Module {
    private BukkitTask task;
    private int idx;

    public AnnouncementsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "announcements"; }
    @Override public String name() { return "Otomatik Duyurular"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.BELL; }
    @Override public String description() { return "config.yml'deki mesajları belirli aralıkla duyurur."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("interval-seconds","Aralık (sn)",Material.BELL,30,30,3600));
    }

    @Override
    protected void onEnable() {
        long period = Math.max(10, plugin.getConfig().getInt("settings.announcements.interval-seconds", 300)) * 20L;
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            List<String> msgs = plugin.getConfig().getStringList("settings.announcements.messages");
            if (msgs.isEmpty()) return;
            String msg = msgs.get(idx++ % msgs.size());
            Bukkit.broadcast(Text.c("&8[&bDuyuru&8] &f" + msg));
        }, period, period);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }
}
