package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

public class SleepVoteModule extends Module {
    private BukkitTask task;

    public SleepVoteModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "sleep-vote"; }
    @Override public String name() { return "Uyku Oylaması"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.RED_BED; }
    @Override public String description() { return "Oyuncuların belirli yüzdesi uyuyunca gece geçer."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("percent", "Uyku yüzdesi", Material.RED_BED, 10, 10, 100));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            int pct = plugin.getConfig().getInt("settings.sleep-vote.percent", 50);
            for (World w : Bukkit.getWorlds()) {
                if (w.getEnvironment() != World.Environment.NORMAL) continue;
                long t = w.getTime();
                if (t < 12542 || t >= 23460) continue;
                int total = 0, sleeping = 0;
                for (Player p : w.getPlayers()) {
                    total++;
                    if (p.isSleeping()) sleeping++;
                }
                if (total == 0 || sleeping == 0 || sleeping * 100 / total < pct) continue;
                w.setFullTime(w.getFullTime() + (24000L - t));
                w.setStorm(false);
                w.setThundering(false);
                for (Player p : w.getPlayers()) Text.send(p, "&eGece geçti, günaydın!");
            }
        }, 40L, 40L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }
}
