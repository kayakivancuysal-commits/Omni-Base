package com.omnibase.core;

import com.omnibase.OmniBasePlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public abstract class Module implements Listener {
    protected final OmniBasePlugin plugin;
    private boolean enabled;

    protected Module(OmniBasePlugin plugin) {
        this.plugin = plugin;
    }

    public abstract String id();
    public abstract String name();
    public abstract Category category();
    public abstract Material icon();
    public abstract String description();

    /** Panelde sağ tıkla açılan ayar sayfası için ayarlar. */
    public java.util.List<Setting> settings() {
        return java.util.List.of();
    }

    /** /rules sayfasında gösterilen mod kuralları. */
    public java.util.List<String> rules() {
        return java.util.List.of();
    }

    public boolean defaultOn() {
        return true;
    }

    protected void onEnable() {}
    protected void onDisable() {}

    public final void enable() {
        if (enabled) return;
        enabled = true;
        Bukkit.getPluginManager().registerEvents(this, plugin);
        onEnable();
    }

    public final void disable() {
        if (!enabled) return;
        enabled = false;
        HandlerList.unregisterAll(this);
        onDisable();
    }

    public final boolean isEnabled() {
        return enabled;
    }
}
