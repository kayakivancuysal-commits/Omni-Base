package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** /waves start: bot dalgalarına karşı hayatta kal, bitirince ödül al. */
public class BotWavesModule extends Module implements CommandHandler {
    private static class Game {
        int wave = 0;
        long nextAt = 0;
        final Set<UUID> alive = new HashSet<>();
    }

    private final Map<UUID, Game> games = new HashMap<>();
    private BukkitTask task;

    public BotWavesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "bot-waves"; }
    @Override public String name() { return "Bot Dalgaları"; }
    @Override public Category category() { return Category.SMP; }
    @Override public Material icon() { return Material.IRON_SWORD; }
    @Override public String description() { return "/waves start: artan bot dalgalarına karşı dayan, ödül kazan."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-waves", "Dalga sayısı", Material.IRON_SWORD, 1, 1, 20));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        for (UUID id : new HashSet<>(games.keySet())) end(id);
    }

    @Override
    public Set<String> commands() {
        return Set.of("waves");
    }

    private void end(UUID player) {
        Game g = games.remove(player);
        if (g == null) return;
        for (UUID bot : g.alive) {
            Entity e = Bukkit.getEntity(bot);
            if (e != null) e.remove();
        }
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (a.length >= 1 && a[0].equalsIgnoreCase("stop")) {
            end(p.getUniqueId());
            Text.send(p, "&eDalgalar durduruldu.");
            return true;
        }
        if (a.length < 1 || !a[0].equalsIgnoreCase("start")) { Text.send(p, "Kullanım: /waves start | /waves stop"); return true; }
        if (!plugin.bots().available()) { Text.send(p, "&cBu sunucu sürümünde oyuncu görünümlü bot (Mannequin) yok."); return true; }
        if (games.containsKey(p.getUniqueId())) { Text.send(p, "&cZaten oynuyorsun."); return true; }
        games.put(p.getUniqueId(), new Game());
        Text.send(p, "&aBot dalgaları başlıyor! İlk dalga 5 saniye sonra.");
        games.get(p.getUniqueId()).nextAt = System.currentTimeMillis() + 5000L;
        return true;
    }

    private void tick() {
        long now = System.currentTimeMillis();
        int max = plugin.getConfig().getInt("settings.bot-waves.max-waves", 5);
        Iterator<Map.Entry<UUID, Game>> it = games.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            Player p = Bukkit.getPlayer(en.getKey());
            Game g = en.getValue();
            if (p == null || p.isDead()) {
                for (UUID bot : g.alive) {
                    Entity e = Bukkit.getEntity(bot);
                    if (e != null) e.remove();
                }
                it.remove();
                continue;
            }
            g.alive.removeIf(id -> {
                Entity e = Bukkit.getEntity(id);
                return e == null || !e.isValid() || e.isDead();
            });
            if (!g.alive.isEmpty() || now < g.nextAt) continue;
            if (g.wave >= max) {
                Text.send(p, "&6Tüm dalgaları geçtin! Ödülün envanterinde.");
                Util.give(p, plugin.getConfig().getStringList("settings.bot-waves.reward"));
                it.remove();
                continue;
            }
            g.wave++;
            int count = 2 + g.wave;
            int tier = Math.min(3, 1 + g.wave / 2);
            for (int i = 0; i < count; i++) {
                double ang = 2 * Math.PI * i / count;
                Location l = p.getLocation().add(Math.cos(ang) * 8, 0, Math.sin(ang) * 8);
                LivingEntity bot = plugin.bots().spawn(l, null, 0, tier, "Dalga " + g.wave);
                if (bot != null) g.alive.add(bot.getUniqueId());
            }
            g.nextAt = now + 5000L;
            Text.send(p, "&eDalga &f" + g.wave + "&e/" + max + " &7- &c" + count + " bot geliyor!");
        }
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        return a.length == 1 ? List.of("start", "stop") : List.of();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        end(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        end(e.getPlayer().getUniqueId());
    }
}
