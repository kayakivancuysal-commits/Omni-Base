package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.scheduler.BukkitTask;

public class WeatherControlModule extends Module {
    private BukkitTask task;

    public WeatherControlModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "weather-control"; }
    @Override public String name() { return "Hava ve Zaman"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.SUNFLOWER; }
    @Override public String description() { return "Yağmuru engeller ve/veya zamanı hep gündüz tutar."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.flag("no-rain", "Yağmuru engelle", Material.WATER_BUCKET),
            Setting.flag("always-day", "Hep gündüz", Material.SUNFLOWER));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getConfig().getBoolean("settings.weather-control.always-day", false)) return;
            for (World w : Bukkit.getWorlds()) if (w.getEnvironment() == World.Environment.NORMAL) w.setTime(6000L);
        }, 100L, 100L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeather(WeatherChangeEvent e) {
        if (plugin.getConfig().getBoolean("settings.weather-control.no-rain", true) && e.toWeatherState()) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onThunder(ThunderChangeEvent e) {
        if (plugin.getConfig().getBoolean("settings.weather-control.no-rain", true) && e.toThunderState()) e.setCancelled(true);
    }
}
