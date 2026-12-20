package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Unstable SMP modu: özel eşyalar (Orbital Strike Rod, Null Horn, Orbital Nuke).
 * Eşyalar bu eklentinin kendi tasarımıdır; /unstable give ile verilir.
 */
public class UnstableSmpModule extends Module implements CommandHandler {
    private final NamespacedKey key = new NamespacedKey(plugin, "unstable_item");

    public UnstableSmpModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "unstable-smp"; }
    @Override public String name() { return "Unstable SMP"; }
    @Override public Category category() { return Category.SMP; }
    @Override public Material icon() { return Material.NETHER_STAR; }
    @Override public String description() { return "Orbital Strike Rod, Null Horn ve Orbital Nuke eşyaları. /unstable give"; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.flag("break-blocks","Blok kırma",Material.TNT),
            Setting.num("orbital-cooldown-seconds","Orbital bekleme (sn)",Material.BLAZE_ROD,5,5,300),
            Setting.num("orbital-power","Orbital gücü",Material.FIRE_CHARGE,0.5,1,10),
            Setting.num("nuke-power","Nuke gücü",Material.NETHER_STAR,1,5,40));
    }

    @Override public java.util.List<String> rules() {
        return java.util.List.of("Özel eşyalar (Orbital Rod, Null Horn, Nuke) adminler tarafından verilir.");
    }

    @Override
    public Set<String> commands() {
        return Set.of("unstable");
    }

    private ItemStack make(String id) {
        ItemStack it;
        switch (id) {
            case "orbital" -> it = Panel.item(Material.BLAZE_ROD, "&6Orbital Strike Rod",
                    List.of("&7Sağ tık: baktığın yere yörünge saldırısı", "&7Bekleme süresi var"), true);
            case "nullhorn" -> it = Panel.item(Material.GOAT_HORN, "&5Null Horn",
                    List.of("&7Sağ tık: yakındaki oyuncuların efektlerini siler", "&7ve pearl/chorus'larını bir süre kilitler"), true);
            case "nuke" -> it = Panel.item(Material.NETHER_STAR, "&4Orbital Nuke",
                    List.of("&7Sağ tık: 10 saniye sonra dev patlama", "&cTek kullanımlık"), true);
            default -> {
                return null;
            }
        }
        ItemMeta m = it.getItemMeta();
        m.getPersistentDataContainer().set(key, PersistentDataType.STRING, id);
        it.setItemMeta(m);
        return it;
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length < 2 || !a[0].equalsIgnoreCase("give")) { Text.send(p, "Kullanım: /unstable give <orbital|nullhorn|nuke> [oyuncu]"); return true; }
        ItemStack it = make(a[1].toLowerCase());
        if (it == null) { Text.send(p, "&cEşya: orbital, nullhorn, nuke"); return true; }
        Player t = a.length > 2 ? Bukkit.getPlayerExact(a[2]) : p;
        if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
        t.getInventory().addItem(it);
        Text.send(p, "&aVerildi: &f" + a[1] + " &7-> " + t.getName());
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) return List.of("give");
        if (a.length == 2) return List.of("orbital", "nullhorn", "nuke");
        return List.of();
    }

    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || !e.getAction().isRightClick()) return;
        ItemStack it = e.getItem();
        if (it == null || !it.hasItemMeta()) return;
        String id = it.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (id == null) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        switch (id) {
            case "orbital" -> orbital(p);
            case "nullhorn" -> nullHorn(p);
            case "nuke" -> nuke(p, it);
        }
    }

    private void orbital(Player p) {
        if (p.hasCooldown(Material.BLAZE_ROD)) { Text.send(p, "&cBekleme süresi dolmadı."); return; }
        Block t = p.getTargetBlockExact(120);
        if (t == null) { Text.send(p, "&cBir bloğa bak."); return; }
        int cd = plugin.getConfig().getInt("settings.unstable-smp.orbital-cooldown-seconds", 30);
        p.setCooldown(Material.BLAZE_ROD, cd * 20);
        boolean brk = plugin.getConfig().getBoolean("settings.unstable-smp.break-blocks", true);
        float power = (float) plugin.getConfig().getDouble("settings.unstable-smp.orbital-power", 4.0);
        Location c = t.getLocation().add(0.5, 1, 0.5);
        World w = c.getWorld();
        new BukkitRunnable() {
            int wave = 0;

            @Override
            public void run() {
                if (wave++ >= 8) {
                    cancel();
                    return;
                }
                ThreadLocalRandom r = ThreadLocalRandom.current();
                Location l = c.clone().add(r.nextDouble(-4, 4), 0, r.nextDouble(-4, 4));
                w.strikeLightning(l);
                w.createExplosion(l, power, false, brk);
            }
        }.runTaskTimer(plugin, 0L, 8L);
    }

    private void nullHorn(Player p) {
        if (p.hasCooldown(Material.GOAT_HORN)) { Text.send(p, "&cBekleme süresi dolmadı."); return; }
        p.setCooldown(Material.GOAT_HORN, 600);
        for (Player o : p.getWorld().getPlayers()) {
            if (o.equals(p) || o.getLocation().distanceSquared(p.getLocation()) > 400) continue;
            for (PotionEffect pe : new ArrayList<>(o.getActivePotionEffects())) o.removePotionEffect(pe.getType());
            o.setCooldown(Material.ENDER_PEARL, 200);
            o.setCooldown(Material.CHORUS_FRUIT, 200);
            Text.send(o, "&5Null Horn: güçlerin bastırıldı!");
        }
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 2f, 0.6f);
    }

    private void nuke(Player p, ItemStack it) {
        Block t = p.getTargetBlockExact(150);
        if (t == null) { Text.send(p, "&cBir bloğa bak."); return; }
        it.setAmount(it.getAmount() - 1);
        p.getInventory().setItemInMainHand(it);
        boolean brk = plugin.getConfig().getBoolean("settings.unstable-smp.break-blocks", true);
        float power = (float) plugin.getConfig().getDouble("settings.unstable-smp.nuke-power", 15.0);
        Location c = t.getLocation().add(0.5, 1, 0.5);
        BossBar bar = BossBar.bossBar(Text.c("&4ORBITAL NUKE"), 1f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        for (Player o : Bukkit.getOnlinePlayers()) o.showBossBar(bar);
        Bukkit.broadcast(Text.c("&4&lORBITAL NUKE! &c10 saniye içinde patlayacak!"));
        new BukkitRunnable() {
            int s = 10;

            @Override
            public void run() {
                if (s <= 0) {
                    for (Player o : Bukkit.getOnlinePlayers()) o.hideBossBar(bar);
                    c.getWorld().createExplosion(c, power, true, brk);
                    Bukkit.broadcast(Text.c("&4Nuke patladı: &f" + c.getBlockX() + " " + c.getBlockY() + " " + c.getBlockZ()));
                    cancel();
                    return;
                }
                bar.progress(s / 10f);
                bar.name(Text.c("&4ORBITAL NUKE: &f" + s + "s"));
                s--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
