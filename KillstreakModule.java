package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class KillstreakModule extends Module {
    private static final Set<Integer> MILESTONES = Set.of(3, 5, 10, 15, 20, 30);
    private final Map<UUID, Integer> streaks = new HashMap<>();

    public KillstreakModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "killstreak"; }
    @Override public String name() { return "Kill Streak"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.BLAZE_POWDER; }
    @Override public String description() { return "Ölmeden üst üste öldürmeleri duyurur ve altın elma ödülü verir."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onDisable() {
        streaks.clear();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player v = e.getPlayer();
        int lost = streaks.getOrDefault(v.getUniqueId(), 0);
        streaks.remove(v.getUniqueId());
        Player k = v.getKiller();
        if (lost >= 3 && k != null) {
            Bukkit.broadcast(Text.c("&8[&cStreak&8] &f" + k.getName() + " &7, &f" + v.getName() + " &7oyuncusunun " + lost + " serisini bitirdi!"));
        }
        if (k == null || k.equals(v)) return;
        int n = streaks.merge(k.getUniqueId(), 1, Integer::sum);
        if (MILESTONES.contains(n)) {
            Bukkit.broadcast(Text.c("&8[&cStreak&8] &f" + k.getName() + " &c" + n + " &7öldürme serisinde!"));
            k.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 1));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        streaks.remove(e.getPlayer().getUniqueId());
    }
}
