package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class LagMonitorModule extends Module implements CommandHandler {
    private BukkitTask task;
    private final Map<World, Integer> original = new HashMap<>();

    public LagMonitorModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "lag-monitor"; }
    @Override public String name() { return "Lag Koruması"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.CLOCK; }
    @Override public String description() { return "TPS düşünce simülasyon mesafesini otomatik azaltır, düzelince geri açar. /lag ile durum."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("min-tps","Min. TPS",Material.CLOCK,0.5,10,19.5),
            Setting.num("min-simulation-distance","Min. sim. mesafesi",Material.COMPASS,1,2,10));
    }

    @Override
    protected void onEnable() {
        original.clear();
        for (World w : Bukkit.getWorlds()) original.put(w, w.getSimulationDistance());
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::check, 200L, 200L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        for (var en : original.entrySet()) en.getKey().setSimulationDistance(en.getValue());
        original.clear();
    }

    private void check() {
        double tps = Bukkit.getTPS()[0];
        double low = plugin.getConfig().getDouble("settings.lag-monitor.min-tps", 17.0);
        int minSim = plugin.getConfig().getInt("settings.lag-monitor.min-simulation-distance", 4);
        for (World w : Bukkit.getWorlds()) {
            int base = original.computeIfAbsent(w, World::getSimulationDistance);
            int cur = w.getSimulationDistance();
            if (tps < low && cur > minSim) {
                w.setSimulationDistance(cur - 1);
                plugin.getLogger().info("TPS " + String.format(Locale.ROOT, "%.1f", tps) + ": " + w.getName() + " simülasyon mesafesi " + (cur - 1));
            } else if (tps > 19.5 && cur < base) {
                w.setSimulationDistance(cur + 1);
            }
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("lag");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        double[] t = Bukkit.getTPS();
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / 1048576;
        long max = rt.maxMemory() / 1048576;
        Text.send(p, String.format(Locale.ROOT, "&fTPS &7(1/5/15dk): &a%.1f &7/ &a%.1f &7/ &a%.1f", Math.min(20, t[0]), Math.min(20, t[1]), Math.min(20, t[2])));
        Text.send(p, String.format(Locale.ROOT, "&fMSPT: &a%.1f &7| &fBellek: &a%d/%d MB", Bukkit.getAverageTickTime(), used, max));
        for (World w : Bukkit.getWorlds()) {
            Text.send(p, "&b" + w.getName() + " &7- chunk: &f" + w.getLoadedChunks().length
                    + " &7| varlık: &f" + w.getEntities().size() + " &7| sim: &f" + w.getSimulationDistance());
        }
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        return List.of();
    }
}
