package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;

public class WelcomeModule extends Module {
    public WelcomeModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "welcome"; }
    @Override public String name() { return "Hoş Geldin"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.NOTE_BLOCK; }
    @Override public String description() { return "Giriş mesajı ve giriş sesi."; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        String msg = plugin.getConfig().getString("settings.welcome.message", "&e%player% katıldı!")
                .replace("%player%", p.getName());
        e.joinMessage(Text.c(msg));
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
    }
}
