package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.function.Function;

/** Dahili World Edit: /we komutu ve odun balta wand'ı. Büyük işler tick'lere bölünür. */
public class WorldEditModule extends Module implements CommandHandler {
    private record Snap(Location loc, BlockData data) {}
    private record Clip(int dx, int dy, int dz, BlockData data) {}

    private final Map<UUID, Location> pos1 = new HashMap<>();
    private final Map<UUID, Location> pos2 = new HashMap<>();
    private final Map<UUID, List<Clip>> clipboard = new HashMap<>();
    private final Map<UUID, Deque<List<Snap>>> undo = new HashMap<>();
    private final NamespacedKey wandKey = new NamespacedKey(plugin, "we_wand");

    public WorldEditModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "worldedit"; }
    @Override public String name() { return "Dahili World Edit"; }
    @Override public Category category() { return Category.WORLD; }
    @Override public Material icon() { return Material.WOODEN_AXE; }
    @Override public String description() { return "/we wand, set, replace, sphere, copy, paste, undo. Büyük işler lag yapmaz."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-blocks","Maks. blok",Material.WOODEN_AXE,100000,10000,2000000));
    }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onDisable() {
        pos1.clear();
        pos2.clear();
        clipboard.clear();
        undo.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("we");
    }

    private BlockData parse(String s) {
        Material m = Material.matchMaterial(s);
        if (m == null || !m.isBlock()) return null;
        return m.createBlockData();
    }

    private List<Block> region(Player p) {
        Location a = pos1.get(p.getUniqueId());
        Location b = pos2.get(p.getUniqueId());
        if (a == null || b == null) {
            Text.send(p, "&cÖnce iki nokta seç (wand ile sol/sağ tık veya /we pos1, /we pos2).");
            return null;
        }
        if (!Objects.equals(a.getWorld(), b.getWorld())) {
            Text.send(p, "&cNoktalar farklı dünyalarda.");
            return null;
        }
        World w = a.getWorld();
        int x1 = Math.min(a.getBlockX(), b.getBlockX()), x2 = Math.max(a.getBlockX(), b.getBlockX());
        int y1 = Math.max(w.getMinHeight(), Math.min(a.getBlockY(), b.getBlockY()));
        int y2 = Math.min(w.getMaxHeight() - 1, Math.max(a.getBlockY(), b.getBlockY()));
        int z1 = Math.min(a.getBlockZ(), b.getBlockZ()), z2 = Math.max(a.getBlockZ(), b.getBlockZ());
        long size = (long) (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        int max = plugin.getConfig().getInt("settings.worldedit.max-blocks", 500000);
        if (size > max) {
            Text.send(p, "&cBölge çok büyük (" + size + "). Sınır: " + max);
            return null;
        }
        List<Block> list = new ArrayList<>((int) size);
        for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) list.add(w.getBlockAt(x, y, z));
        return list;
    }

    /** Blokları tick başına en fazla ~20ms harcayarak değiştirir. */
    private void apply(Player p, List<Block> blocks, Function<Block, BlockData> fn, boolean record) {
        List<Snap> snaps = new ArrayList<>();
        UUID id = p.getUniqueId();
        new BukkitRunnable() {
            int i = 0;

            @Override
            public void run() {
                long start = System.nanoTime();
                while (i < blocks.size() && System.nanoTime() - start < 20_000_000L) {
                    Block b = blocks.get(i++);
                    BlockData nd = fn.apply(b);
                    if (nd == null || b.getBlockData().equals(nd)) continue;
                    if (record) snaps.add(new Snap(b.getLocation(), b.getBlockData()));
                    b.setBlockData(nd, false);
                }
                if (i >= blocks.size()) {
                    cancel();
                    if (record) {
                        Deque<List<Snap>> d = undo.computeIfAbsent(id, k -> new ArrayDeque<>());
                        d.push(snaps);
                        while (d.size() > 5) d.removeLast();
                    }
                    Player pl = org.bukkit.Bukkit.getPlayer(id);
                    if (pl != null) Text.send(pl, "&aTamamlandı: &f" + (record ? snaps.size() : blocks.size()) + " &7blok.");
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.worldedit")) { Text.send(p, "&cYetkin yok."); return true; }
        UUID id = p.getUniqueId();
        String sub = a.length == 0 ? "" : a[0].toLowerCase();
        switch (sub) {
            case "wand" -> {
                ItemStack axe = Panel.item(Material.WOODEN_AXE, "&dOmniBase Wand",
                        List.of("&7Sol tık: pozisyon 1", "&7Sağ tık: pozisyon 2"), true);
                ItemMeta m = axe.getItemMeta();
                m.getPersistentDataContainer().set(wandKey, PersistentDataType.BYTE, (byte) 1);
                axe.setItemMeta(m);
                p.getInventory().addItem(axe);
                Text.send(p, "&aWand verildi.");
            }
            case "pos1" -> {
                pos1.put(id, p.getLocation().getBlock().getLocation());
                Text.send(p, "&dPozisyon 1 ayarlandı.");
            }
            case "pos2" -> {
                pos2.put(id, p.getLocation().getBlock().getLocation());
                Text.send(p, "&dPozisyon 2 ayarlandı.");
            }
            case "set" -> {
                if (a.length < 2) { Text.send(p, "Kullanım: /we set <blok>"); return true; }
                BlockData d = parse(a[1]);
                if (d == null) { Text.send(p, "&cGeçersiz blok."); return true; }
                List<Block> r = region(p);
                if (r != null) apply(p, r, b -> d, true);
            }
            case "replace" -> {
                if (a.length < 3) { Text.send(p, "Kullanım: /we replace <eski> <yeni>"); return true; }
                Material from = Material.matchMaterial(a[1]);
                BlockData to = parse(a[2]);
                if (from == null || to == null) { Text.send(p, "&cGeçersiz blok."); return true; }
                List<Block> r = region(p);
                if (r != null) apply(p, r, b -> b.getType() == from ? to : null, true);
            }
            case "sphere" -> {
                if (a.length < 3) { Text.send(p, "Kullanım: /we sphere <blok> <yarıçap>"); return true; }
                BlockData d = parse(a[1]);
                int rad;
                try {
                    rad = Math.max(1, Math.min(50, Integer.parseInt(a[2])));
                } catch (NumberFormatException e) {
                    Text.send(p, "&cGeçersiz yarıçap.");
                    return true;
                }
                if (d == null) { Text.send(p, "&cGeçersiz blok."); return true; }
                Block c = p.getLocation().getBlock();
                List<Block> list = new ArrayList<>();
                for (int x = -rad; x <= rad; x++) for (int y = -rad; y <= rad; y++) for (int z = -rad; z <= rad; z++) {
                    if (x * x + y * y + z * z <= rad * rad) list.add(c.getRelative(x, y, z));
                }
                apply(p, list, b -> d, true);
            }
            case "copy" -> {
                List<Block> r = region(p);
                if (r == null) return true;
                Block o = p.getLocation().getBlock();
                List<Clip> clip = new ArrayList<>(r.size());
                for (Block b : r) clip.add(new Clip(b.getX() - o.getX(), b.getY() - o.getY(), b.getZ() - o.getZ(), b.getBlockData()));
                clipboard.put(id, clip);
                Text.send(p, "&aKopyalandı: &f" + clip.size() + " &7blok.");
            }
            case "paste" -> {
                List<Clip> clip = clipboard.get(id);
                if (clip == null) { Text.send(p, "&cPano boş. Önce /we copy"); return true; }
                Block o = p.getLocation().getBlock();
                List<Block> targets = new ArrayList<>(clip.size());
                Map<Block, BlockData> map = new HashMap<>();
                for (Clip c : clip) {
                    Block t = o.getWorld().getBlockAt(o.getX() + c.dx(), o.getY() + c.dy(), o.getZ() + c.dz());
                    targets.add(t);
                    map.put(t, c.data());
                }
                apply(p, targets, map::get, true);
            }
            case "undo" -> {
                Deque<List<Snap>> d = undo.get(id);
                if (d == null || d.isEmpty()) { Text.send(p, "&cGeri alınacak işlem yok."); return true; }
                List<Snap> snaps = d.pop();
                List<Block> blocks = new ArrayList<>(snaps.size());
                Map<Block, BlockData> map = new HashMap<>();
                for (int i = snaps.size() - 1; i >= 0; i--) {
                    Block b = snaps.get(i).loc().getBlock();
                    blocks.add(b);
                    map.put(b, snaps.get(i).data());
                }
                apply(p, blocks, map::get, false);
            }
            default -> Text.send(p, "Komutlar: &fwand, pos1, pos2, set, replace, sphere, copy, paste, undo");
        }
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) {
            return List.of("wand", "pos1", "pos2", "set", "replace", "sphere", "copy", "paste", "undo").stream()
                    .filter(s -> s.startsWith(a[0].toLowerCase())).toList();
        }
        return List.of();
    }

    private boolean isWand(ItemStack it) {
        return it != null && it.getType() == Material.WOODEN_AXE && it.hasItemMeta()
                && it.getItemMeta().getPersistentDataContainer().has(wandKey, PersistentDataType.BYTE);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || e.getClickedBlock() == null || !isWand(e.getItem())) return;
        Player p = e.getPlayer();
        if (!p.hasPermission("omnibase.worldedit")) return;
        Location l = e.getClickedBlock().getLocation();
        if (e.getAction() == Action.LEFT_CLICK_BLOCK) {
            e.setCancelled(true);
            pos1.put(p.getUniqueId(), l);
            Text.send(p, "&dPozisyon 1: &f" + l.getBlockX() + " " + l.getBlockY() + " " + l.getBlockZ());
        } else if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            pos2.put(p.getUniqueId(), l);
            Text.send(p, "&dPozisyon 2: &f" + l.getBlockX() + " " + l.getBlockY() + " " + l.getBlockZ());
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (isWand(e.getPlayer().getInventory().getItemInMainHand())) e.setCancelled(true);
    }
}
