package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public class HeadDropsModule extends Module {
    public HeadDropsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "head-drops"; }
    @Override public String name() { return "Kafa Düşürme"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.PLAYER_HEAD; }
    @Override public String description() { return "Bir oyuncuyu öldürünce kafası düşer."; }
    @Override public boolean defaultOn() { return false; }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getPlayer();
        if (victim.getKiller() == null) return;
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(victim);
        meta.displayName(Text.c("&e" + victim.getName() + " &7kafası"));
        head.setItemMeta(meta);
        e.getDrops().add(head);
    }
}
