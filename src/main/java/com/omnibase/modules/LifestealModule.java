package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Set;

/** Lifesteal SMP: öldürünce +1 kalp, ölünce -1 kalp, kalp bitince elenme. */
public class LifestealModule extends Module implements CommandHandler {
    private final NamespacedKey heartKey = new NamespacedKey(plugin, "heart_item");
    private final NamespacedKey initKey = new NamespacedKey(plugin, "ls_init");
    private final NamespacedKey outKey = new NamespacedKey(plugin, "ls_out");

    public LifestealModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "lifesteal"; }
    @Override public String name() { return "Lifesteal SMP"; }
    @Override public Category category() { return Category.SMP; }
    @Override public Material icon() { return Material.RED_DYE; }
    @Override public String description() { return "Öldürdükçe kalp kazan, ölünce kalp kaybet. /hearts withdraw"; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("start-hearts", "Başlangıç kalbi", Material.RED_DYE, 1, 1, 20),
            Setting.num("max-hearts", "Maks. kalp", Material.GOLDEN_APPLE, 1, 2, 40),
            Setting.flag("eliminate", "Kalp bitince ele", Material.SKELETON_SKULL));
    }
    @Override public List<String> rules() {
        return List.of("Birini öldürünce 1 kalp kazanırsın.", "Ölünce 1 kalp kaybedersin.", "Tek kalpteyken ölürsen elenirsin.");
    }

    @Override
    public Set<String> commands() {
        return Set.of("hearts");
    }

    private AttributeInstance maxHealth(Player p) {
        return p.getAttribute(Attribute.MAX_HEALTH);
    }

    private double cfgD(String k, double d) {
        return plugin.getConfig().getDouble("settings.lifesteal." + k, d);
    }

    private ItemStack heartItem() {
        ItemStack it = Panel.item(Material.HEART_OF_THE_SEA, "&cKalp Kristali",
                List.of("&7Sağ tık: 1 kalp kazan"), true);
        ItemMeta m = it.getItemMeta();
        m.getPersistentDataContainer().set(heartKey, PersistentDataType.BYTE, (byte) 1);
        it.setItemMeta(m);
        return it;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        PersistentDataContainer pdc = p.getPersistentDataContainer();
        AttributeInstance ai = maxHealth(p);
        if (!pdc.has(initKey, PersistentDataType.BYTE) && ai != null) {
            ai.setBaseValue(cfgD("start-hearts", 10) * 2);
            pdc.set(initKey, PersistentDataType.BYTE, (byte) 1);
        }
        if (pdc.has(outKey, PersistentDataType.BYTE)) p.setGameMode(GameMode.SPECTATOR);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player v = e.getPlayer();
        AttributeInstance ai = maxHealth(v);
        if (ai != null) {
            double hp = ai.getBaseValue();
            if (hp <= 2.0) {
                if (plugin.getConfig().getBoolean("settings.lifesteal.eliminate", true)) {
                    v.getPersistentDataContainer().set(outKey, PersistentDataType.BYTE, (byte) 1);
                    Bukkit.broadcast(Text.c("&c" + v.getName() + " tüm kalplerini kaybetti ve elendi!"));
                }
            } else {
                ai.setBaseValue(hp - 2.0);
            }
        }
        Player k = v.getKiller();
        if (k == null || k.equals(v)) return;
        AttributeInstance ka = maxHealth(k);
        if (ka == null) return;
        if (ka.getBaseValue() < cfgD("max-hearts", 20) * 2) {
            ka.setBaseValue(ka.getBaseValue() + 2.0);
            Text.send(k, "&c+1 kalp! &7Toplam: &f" + (int) (ka.getBaseValue() / 2));
        } else {
            k.getInventory().addItem(heartItem());
            Text.send(k, "&cKalp sınırındasın, kalp kristali aldın.");
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        if (p.getPersistentDataContainer().has(outKey, PersistentDataType.BYTE)) {
            Bukkit.getScheduler().runTask(plugin, () -> p.setGameMode(GameMode.SPECTATOR));
        }
    }

    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || !e.getAction().isRightClick()) return;
        ItemStack it = e.getItem();
        if (it == null || !it.hasItemMeta()
                || !it.getItemMeta().getPersistentDataContainer().has(heartKey, PersistentDataType.BYTE)) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        AttributeInstance ai = maxHealth(p);
        if (ai == null) return;
        if (ai.getBaseValue() >= cfgD("max-hearts", 20) * 2) {
            Text.send(p, "&cZaten maksimum kalptesin.");
            return;
        }
        ai.setBaseValue(ai.getBaseValue() + 2.0);
        it.setAmount(it.getAmount() - 1);
        p.getInventory().setItemInMainHand(it);
        Text.send(p, "&c+1 kalp! &7Toplam: &f" + (int) (ai.getBaseValue() / 2));
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        AttributeInstance ai = maxHealth(p);
        if (ai == null) return true;
        if (a.length == 0 || a[0].equalsIgnoreCase("check")) {
            Text.send(p, "&cKalp sayın: &f" + (int) (ai.getBaseValue() / 2));
            return true;
        }
        if (a[0].equalsIgnoreCase("withdraw")) {
            int n = 1;
            if (a.length > 1) {
                try {
                    n = Math.max(1, Math.min(10, Integer.parseInt(a[1])));
                } catch (NumberFormatException ignored) {
                }
            }
            if (ai.getBaseValue() - n * 2.0 < 2.0) {
                Text.send(p, "&cEn az 1 kalp kalmalı.");
                return true;
            }
            double newMax = ai.getBaseValue() - n * 2.0;
            ai.setBaseValue(newMax);
            if (p.getHealth() > newMax) p.setHealth(newMax);
            for (int i = 0; i < n; i++) p.getInventory().addItem(heartItem());
            Text.send(p, "&a" + n + " kalp kristaline dönüştürüldü.");
            return true;
        }
        Text.send(p, "Kullanım: /hearts [check|withdraw <adet>]");
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        return a.length == 1 ? List.of("check", "withdraw") : List.of();
    }
}
