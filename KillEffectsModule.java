package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;

public class KillEffectsModule extends Module {
    public KillEffectsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "kill-effects"; }
    @Override public String name() { return "Öldürme Efekti"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.LIGHTNING_ROD; }
    @Override public String description() { return "Bir oyuncuyu öldürünce ölen yerde hasarsız yıldırım efekti çıkar."; }
    @Override public boolean defaultOn() { return false; }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player v = e.getPlayer();
        if (v.getKiller() != null) v.getWorld().strikeLightningEffect(v.getLocation());
    }
}
