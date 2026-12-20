package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathMessagesModule extends Module {
    public DeathMessagesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "death-messages"; }
    @Override public String name() { return "Ölüm Mesajları"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.SKELETON_SKULL; }
    @Override public String description() { return "Ölüm mesajlarını config'deki biçimle değiştirir."; }
    @Override public boolean defaultOn() { return false; }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent e) {
        Player v = e.getPlayer();
        Player k = v.getKiller();
        String fmt = k != null
                ? plugin.getConfig().getString("settings.death-messages.pvp", "&c%victim% &7oyuncusunu &c%killer% &7öldürdü")
                : plugin.getConfig().getString("settings.death-messages.other", "&c%victim% &7öldü");
        e.deathMessage(Text.c(fmt.replace("%victim%", v.getName()).replace("%killer%", k == null ? "" : k.getName())));
    }
}
