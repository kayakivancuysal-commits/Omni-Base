package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Locale;

public class TabListModule extends Module {
    private BukkitTask task;

    public TabListModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "tab-list"; }
    @Override public String name() { return "Tab Listesi"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.PAPER; }
    @Override public String description() { return "Tab listesine başlık/alt yazı: TPS, ping, online sayısı."; }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            String tps = String.format(Locale.ROOT, "%.1f", Math.min(20.0, Bukkit.getTPS()[0]));
            String online = String.valueOf(Bukkit.getOnlinePlayers().size());
            String h = plugin.getConfig().getString("settings.tab-list.header", "");
            String f = plugin.getConfig().getString("settings.tab-list.footer", "");
            for (Player p : Bukkit.getOnlinePlayers()) {
                String ping = String.valueOf(p.getPing());
                p.sendPlayerListHeaderAndFooter(
                        Text.c(h.replace("%tps%", tps).replace("%online%", online).replace("%ping%", ping)),
                        Text.c(f.replace("%tps%", tps).replace("%online%", online).replace("%ping%", ping)));
            }
        }, 20L, 100L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        for (Player p : Bukkit.getOnlinePlayers()) p.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
    }
}
