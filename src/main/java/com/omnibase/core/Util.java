package com.omnibase.core;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public final class Util {
    private Util() {}

    /** Hasarı veren oyuncuyu bulur (ok/kartopu dahil). */
    public static Player attacker(Entity damager) {
        if (damager instanceof Player p) return p;
        if (damager instanceof Projectile pr && pr.getShooter() instanceof Player p) return p;
        return null;
    }
}
