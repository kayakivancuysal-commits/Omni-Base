package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class PregenModule extends Module implements CommandHandler {
    private BukkitTask task;
    private final Deque<int[]> queue = new ArrayDeque<>();
    private final AtomicInteger pending = new AtomicInteger();
    private final AtomicInteger done = new AtomicInteger();
    private int total;
    private int nextReport;
    private UUID starter;
    private World world;

    public PregenModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "pregen"; }
    @Override public String name() { return "Dünya Ön-Üretimi"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.MAP; }
    @Override public String description() { return "/pregen <yarıçap> ile chunk'ları önceden üretir, /pregen stop ile durdurur."; }

    @Override
    protected void onDisable() {
        stop();
    }

    private void stop() {
        if (task != null) task.cancel();
        task = null;
        queue.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("pregen");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length > 0 && a[0].equalsIgnoreCase("stop")) {
            stop();
            Text.send(p, "&eÖn-üretim durduruldu.");
            return true;
        }
        if (task != null) { Text.send(p, "&cZaten çalışıyor. Durdurmak için /pregen stop"); return true; }
        if (a.length < 1) { Text.send(p, "Kullanım: /pregen <yarıçap blok> | /pregen stop"); return true; }
        int radius;
        try {
            radius = Integer.parseInt(a[0]);
        } catch (NumberFormatException e) {
            Text.send(p, "&cGeçersiz sayı.");
            return true;
        }
        radius = Math.max(16, Math.min(radius, 20000));
        world = p.getWorld();
        starter = p.getUniqueId();
        int cr = radius / 16;
        int cx = world.getSpawnLocation().getBlockX() >> 4;
        int cz = world.getSpawnLocation().getBlockZ() >> 4;
        queue.clear();
        for (int x = -cr; x <= cr; x++) for (int z = -cr; z <= cr; z++) queue.add(new int[]{cx + x, cz + z});
        total = queue.size();
        done.set(0);
        pending.set(0);
        nextReport = 10;
        Text.send(p, "&aÖn-üretim başladı: &f" + total + " &7chunk (" + world.getName() + ")");
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 5L, 5L);
        return true;
    }

    private void tick() {
        if (queue.isEmpty() && pending.get() == 0) {
            Player s = Bukkit.getPlayer(starter);
            if (s != null) Text.send(s, "&aÖn-üretim tamamlandı!");
            stop();
            return;
        }
        for (int i = 0; i < 2 && pending.get() < 8 && !queue.isEmpty(); i++) {
            int[] c = queue.poll();
            pending.incrementAndGet();
            world.getChunkAtAsync(c[0], c[1], true).whenComplete((ch, ex) -> {
                pending.decrementAndGet();
                done.incrementAndGet();
            });
        }
        int pct = done.get() * 100 / Math.max(1, total);
        if (pct >= nextReport) {
            Player s = Bukkit.getPlayer(starter);
            if (s != null) Text.send(s, "&7Ön-üretim: &f%" + pct);
            nextReport += 10;
        }
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        return a.length == 1 ? List.of("stop", "500", "1000", "2000") : List.of();
    }
}
