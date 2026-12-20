package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Savaş Borusu: sağ tıklayınca yanında bir bot takımı belirir. Botlar düşmanına koşar,
 * canı düşünce pot içip iyileşir, sen savaşırken yardım eder. Süre dolunca kaybolurlar.
 * Oyuncu görünümlü botlar için sunucu sürümünde Mannequin gerekir.
 */
public class WarHornModule extends Module implements CommandHandler {
    private final NamespacedKey key = new NamespacedKey(plugin, "war_horn");
    private final Map<UUID, Long> cooldown = new HashMap<>();

    public WarHornModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "war-horn"; }
    @Override public String name() { return "Savaş Borusu"; }
    @Override public Category category() { return Category.SMP; }
    @Override public Material icon() { return Material.GOAT_HORN; }
    @Override public String description() { return "Boruyu çalınca yardımcı botlar gelir, savaşır ve pot içer. /warhorn give"; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("count", "Bot sayısı", Material.ZOMBIE_HEAD, 1, 1, 8),
            Setting.num("tier", "Bot seviyesi (1-3)", Material.DIAMOND_CHESTPLATE, 1, 1, 3),
            Setting.num("lifetime-seconds", "Bot ömrü (sn)", Material.CLOCK, 15, 15, 300),
            Setting.num("cooldown-seconds", "Bekleme (sn)", Material.HOPPER, 15, 15, 600));
    }
    @Override public List<String> rules() {
        return List.of("Savaş Borusu çalınca sana yardım eden botlar çağrılır.");
    }

    @Override
    protected void onDisable() {
        cooldown.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("warhorn");
    }

    private ItemStack horn() {
        ItemStack it = Panel.item(Material.GOAT_HORN, "&6Savaş Borusu",
                List.of("&7Sağ tık: yardımcı botları çağırır", "&7Botlar düşmanına saldırır ve pot içer"), true);
        ItemMeta m = it.getItemMeta();
        m.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        it.setItemMeta(m);
        return it;
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length < 1 || !a[0].equalsIgnoreCase("give")) { Text.send(p, "Kullanım: /warhorn give [oyuncu]"); return true; }
        Player t = a.length > 1 ? Bukkit.getPlayerExact(a[1]) : p;
        if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
        t.getInventory().addItem(horn());
        Text.send(p, "&aSavaş Borusu verildi: &f" + t.getName());
        return true;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || !e.getAction().isRightClick()) return;
        ItemStack it = e.getItem();
        if (it == null || !it.hasItemMeta()
                || !it.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        if (!plugin.bots().available()) {
            Text.send(p, "&cBu sunucu sürümünde oyuncu görünümlü bot (Mannequin) yok.");
            return;
        }
        long now = System.currentTimeMillis();
        Long until = cooldown.get(p.getUniqueId());
        if (until != null && now < until) {
            Text.send(p, "&cBoru bekleme süresinde: &f" + ((until - now) / 1000 + 1) + " sn");
            return;
        }
        if (plugin.bots().hasSquad(p.getUniqueId())) {
            Text.send(p, "&cZaten yanında botların var.");
            return;
        }
        int count = plugin.getConfig().getInt("settings.war-horn.count", 3);
        int tier = plugin.getConfig().getInt("settings.war-horn.tier", 2);
        int life = plugin.getConfig().getInt("settings.war-horn.lifetime-seconds", 45);
        int cd = plugin.getConfig().getInt("settings.war-horn.cooldown-seconds", 60);
        for (int i = 0; i < count; i++) {
            double ang = 2 * Math.PI * i / count;
            Location l = p.getLocation().add(Math.cos(ang) * 3, 0, Math.sin(ang) * 3);
            plugin.bots().spawn(l, p.getUniqueId(), life, tier, p.getName() + " takımı");
        }
        cooldown.put(p.getUniqueId(), now + cd * 1000L);
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 2f, 0.7f);
        Text.send(p, "&6Savaş borusu çaldı! &7Botların &f" + life + " sn &7yardım edecek.");
    }

    /** Sahibi kendi botuna vuramasın. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFriendly(EntityDamageByEntityEvent e) {
        Player a = Util.attacker(e.getDamager());
        if (a == null) return;
        UUID owner = plugin.bots().ownerOf(e.getEntity().getUniqueId());
        if (owner != null && owner.equals(a.getUniqueId())) e.setCancelled(true);
    }

    /** Sahip biriyle kavga edince veya botlara biri vurunca o kişi botların hedefi olur. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        Player a = Util.attacker(e.getDamager());
        if (a == null) return;
        Entity victim = e.getEntity();
        if (victim instanceof Player v) {
            plugin.bots().markEnemy(v.getUniqueId(), a.getUniqueId()); // sahip vuruldu
            plugin.bots().markEnemy(a.getUniqueId(), v.getUniqueId()); // sahip vurdu
            return;
        }
        UUID owner = plugin.bots().ownerOf(victim.getUniqueId());
        if (owner != null && !owner.equals(a.getUniqueId())) plugin.bots().markEnemy(owner, a.getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        plugin.bots().removeOwned(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.bots().removeOwned(e.getPlayer().getUniqueId());
        cooldown.remove(e.getPlayer().getUniqueId());
    }
}
