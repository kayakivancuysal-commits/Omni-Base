package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class TeleportsModule extends Module implements CommandHandler {
    private record Request(UUID from, long expires) {}

    private final Map<UUID, Request> requests = new HashMap<>(); // hedef -> istek
    private final Map<UUID, Location> backLoc = new HashMap<>();
    private File file;
    private YamlConfiguration warps;

    public TeleportsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "teleports"; }
    @Override public String name() { return "Işınlanma"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.ENDER_PEARL; }
    @Override public String description() { return "/tpa /tpaccept /tpdeny /back /spawn /rtp /warp"; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("warmup-seconds","Bekleme (sn)",Material.CLOCK,1,0,15),
            Setting.num("rtp-radius","RTP yarıçapı",Material.MAP,500,500,30000));
    }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "warps.yml");
        warps = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    protected void onDisable() {
        requests.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("tpa", "tpaccept", "tpdeny", "back", "spawn", "rtp", "warp", "setwarp", "delwarp");
    }

    private void saveWarps() {
        try {
            warps.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("warps.yml kaydedilemedi: " + e.getMessage());
        }
    }

    /** Bekleme süreli ışınlanma: hareket edersen iptal olur. */
    private void tp(Player p, Location dest) {
        int secs = plugin.getConfig().getInt("settings.teleports.warmup-seconds", 3);
        if (secs <= 0 || p.hasPermission("omnibase.admin")) {
            p.teleportAsync(dest);
            return;
        }
        Location start = p.getLocation();
        Text.send(p, "&eIşınlanıyorsun, " + secs + " saniye kıpırdama...");
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            Location now = p.getLocation();
            if (!Objects.equals(now.getWorld(), start.getWorld()) || now.distanceSquared(start) > 1.5) {
                Text.send(p, "&cHareket ettin, ışınlanma iptal.");
                return;
            }
            p.teleportAsync(dest);
        }, secs * 20L);
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        switch (cmd) {
            case "tpa" -> {
                if (a.length < 1) { Text.send(p, "Kullanım: /tpa <oyuncu>"); return true; }
                Player t = Bukkit.getPlayerExact(a[0]);
                if (t == null || t.equals(p)) { Text.send(p, "&cOyuncu bulunamadı."); return true; }
                requests.put(t.getUniqueId(), new Request(p.getUniqueId(), System.currentTimeMillis() + 60_000L));
                Text.send(p, "&aIstek gönderildi: &f" + t.getName());
                Text.send(t, "&e" + p.getName() + " sana ışınlanmak istiyor. &f/tpaccept &7veya &f/tpdeny");
            }
            case "tpaccept" -> {
                Request r = requests.remove(p.getUniqueId());
                if (r == null || System.currentTimeMillis() > r.expires()) { Text.send(p, "&cBekleyen istek yok."); return true; }
                Player from = Bukkit.getPlayer(r.from());
                if (from == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
                Text.send(p, "&aIstek kabul edildi.");
                tp(from, p.getLocation());
            }
            case "tpdeny" -> {
                Request r = requests.remove(p.getUniqueId());
                if (r == null) { Text.send(p, "&cBekleyen istek yok."); return true; }
                Player from = Bukkit.getPlayer(r.from());
                if (from != null) Text.send(from, "&c" + p.getName() + " isteğini reddetti.");
                Text.send(p, "&eIstek reddedildi.");
            }
            case "back" -> {
                Location l = backLoc.get(p.getUniqueId());
                if (l == null) { Text.send(p, "&cDönülecek konum yok."); return true; }
                tp(p, l);
            }
            case "spawn" -> tp(p, p.getWorld().getSpawnLocation());
            case "rtp" -> rtp(p);
            case "warp" -> {
                if (a.length < 1) {
                    ConfigurationSection s = warps.getConfigurationSection("warps");
                    Text.send(p, "Warp'lar: &f" + (s == null ? "yok" : String.join(", ", s.getKeys(false))));
                    return true;
                }
                Location l = warps.getLocation("warps." + a[0].toLowerCase());
                if (l == null) { Text.send(p, "&cBöyle bir warp yok."); return true; }
                tp(p, l);
            }
            case "setwarp" -> {
                if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
                if (a.length < 1 || !a[0].matches("[A-Za-z0-9_-]{1,16}")) { Text.send(p, "Kullanım: /setwarp <ad>"); return true; }
                warps.set("warps." + a[0].toLowerCase(), p.getLocation());
                saveWarps();
                Text.send(p, "&aWarp oluşturuldu: &f" + a[0]);
            }
            case "delwarp" -> {
                if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
                if (a.length < 1 || warps.get("warps." + a[0].toLowerCase()) == null) { Text.send(p, "&cBöyle bir warp yok."); return true; }
                warps.set("warps." + a[0].toLowerCase(), null);
                saveWarps();
                Text.send(p, "&eWarp silindi.");
            }
        }
        return true;
    }

    private void rtp(Player p) {
        World w = p.getWorld();
        if (w.getEnvironment() != World.Environment.NORMAL) {
            Text.send(p, "&cRTP sadece normal dünyada çalışır.");
            return;
        }
        Text.send(p, "&eUygun konum aranıyor...");
        tryRtp(p, w, 0);
    }

    private void tryRtp(Player p, World w, int attempt) {
        if (attempt >= 10) {
            Text.send(p, "&cUygun konum bulunamadı, tekrar dene.");
            return;
        }
        int r = plugin.getConfig().getInt("settings.teleports.rtp-radius", 3000);
        Location c = w.getSpawnLocation();
        int x = c.getBlockX() + ThreadLocalRandom.current().nextInt(-r, r + 1);
        int z = c.getBlockZ() + ThreadLocalRandom.current().nextInt(-r, r + 1);
        w.getChunkAtAsync(x >> 4, z >> 4).thenAccept(chunk -> Bukkit.getScheduler().runTask(plugin, () -> {
            int y = w.getHighestBlockYAt(x, z);
            Location dest = new Location(w, x + 0.5, y + 1, z + 0.5);
            if (w.getBlockAt(x, y, z).isLiquid() || !w.getWorldBorder().isInside(dest)) {
                tryRtp(p, w, attempt + 1);
                return;
            }
            if (p.isOnline()) tp(p, dest);
        }));
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        backLoc.put(e.getPlayer().getUniqueId(), e.getFrom());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        backLoc.put(e.getPlayer().getUniqueId(), e.getPlayer().getLocation());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        requests.remove(e.getPlayer().getUniqueId());
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1 && (cmd.equals("tpa"))) {
            List<String> out = new ArrayList<>();
            for (Player o : Bukkit.getOnlinePlayers()) if (o.getName().toLowerCase().startsWith(a[0].toLowerCase())) out.add(o.getName());
            return out;
        }
        if (a.length == 1 && cmd.equals("warp")) {
            ConfigurationSection s = warps.getConfigurationSection("warps");
            return s == null ? List.of() : new ArrayList<>(s.getKeys(false));
        }
        return List.of();
    }
}
