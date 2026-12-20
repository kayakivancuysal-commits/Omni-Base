package com.omnibase.core;

import org.bukkit.Material;

/** Panelde düzenlenebilen bir ayar. key, "settings.<modül-id>." altındaki yoldur. */
public record Setting(String key, String label, Material icon, double step, double min, double max, boolean bool) {
    public static Setting num(String key, String label, Material icon, double step, double min, double max) {
        return new Setting(key, label, icon, step, min, max, false);
    }

    public static Setting flag(String key, String label, Material icon) {
        return new Setting(key, label, icon, 0, 0, 0, true);
    }
}
