package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class BlockLogModule extends Module implements CommandHandler {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM HH:mm");

    private final Map<String, Deque<String>> log = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Deque<String>> eldest) {
            return size() > 20000;
        }
    };

    public BlockLogModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "block-log"; }
    @Override public String name() { return "Grief Kaydı"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.WRITABLE_BOOK; }
    @Override public String description() { return "Blokları kimin koyup kırdığını kaydeder. /blocklog ile baktığın bloğun geçmişi."; }

    @Override
    protected void onDisable() {
        log.clear();
    }

    private String key(Block b) {
        return b.getWorld().getName() + ":" + b.getX() + ":" + b.getY() + ":" + b.getZ();
    }

    private void record(Block b, Player p, String action, Material m) {
        Deque<String> d = log.computeIfAbsent(key(b), k -> new ArrayDeque<>());
        d.addFirst(LocalDateTime.now().format(FMT) + " " + p.getName() + " " + action + " " + m.name());
        while (d.size() > 10) d.removeLast();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        record(e.getBlock(), e.getPlayer(), "kırdı", e.getBlock().getType());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        record(e.getBlockPlaced(), e.getPlayer(), "koydu", e.getBlockPlaced().getType());
    }

    @Override
    public Set<String> commands() {
        return Set.of("blocklog");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        Block t = p.getTargetBlockExact(6);
        if (t == null) { Text.send(p, "&cBir bloğa bak."); return true; }
        Deque<String> d = log.get(key(t));
        if (d == null || d.isEmpty()) { Text.send(p, "&7Bu blok için kayıt yok (sunucu açıldığından beri)."); return true; }
        for (String s : d) Text.send(p, "&f" + s);
        return true;
    }
}
