package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PvP botları. Mob tabanlı: easy, normal, hard, archer, mace.
 * Oyuncu görünümlü (Mannequin, pot içer): player (elmas), pro (netherite).
 */
public class BotsModule extends Module implements CommandHandler {
    public BotsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "bots"; }
    @Override public String name() { return "PvP Botları"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.ZOMBIE_HEAD; }
    @Override public String description() { return "/bot spawn <easy|normal|hard|archer|mace|player|pro> [adet], /bot clear."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-per-command", "Maks. bot", Material.ZOMBIE_HEAD, 10, 1, 200));
    }

    @Override
    public Set<String> commands() {
        return Set.of("bot");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length == 0) { Text.send(p, "Kullanım: /bot spawn <easy|normal|hard|archer|mace|player|pro> [adet] | /bot clear"); return true; }
        if (a[0].equalsIgnoreCase("clear")) {
            int n = 0;
            for (World w : Bukkit.getWorlds()) {
                for (LivingEntity le : w.getLivingEntities()) {
                    if (le.getPersistentDataContainer().has(plugin.bots().botKey, PersistentDataType.BYTE)) {
                        le.remove();
                        n++;
                    }
                }
            }
            plugin.bots().removeAll();
            Text.send(p, "&e" + n + " bot silindi.");
            return true;
        }
        if (!a[0].equalsIgnoreCase("spawn") || a.length < 2) { Text.send(p, "Kullanım: /bot spawn <tür> [adet]"); return true; }
        String type = a[1].toLowerCase();
        if (!List.of("easy", "normal", "hard", "archer", "mace", "player", "pro").contains(type)) {
            Text.send(p, "&cTür: easy, normal, hard, archer, mace, player, pro");
            return true;
        }
        int max = plugin.getConfig().getInt("settings.bots.max-per-command", 100);
        int count = 1;
        if (a.length > 2) {
            try {
                count = Math.max(1, Math.min(max, Integer.parseInt(a[2])));
            } catch (NumberFormatException ignored) {
            }
        }
        Location base = p.getLocation().add(p.getLocation().getDirection().setY(0).normalize().multiply(6));
        for (int i = 0; i < count; i++) {
            Location l = base.clone().add(ThreadLocalRandom.current().nextDouble(-3, 3), 0, ThreadLocalRandom.current().nextDouble(-3, 3));
            spawnBot(l, type);
        }
        Text.send(p, "&a" + count + " bot oluşturuldu (&f" + type + "&a).");
        return true;
    }

    private void equip(LivingEntity le, Material helm, Material chest, Material legs, Material boots, Material weapon) {
        EntityEquipment eq = le.getEquipment();
        if (eq == null) return;
        if (helm != null) eq.setHelmet(new ItemStack(helm));
        if (chest != null) eq.setChestplate(new ItemStack(chest));
        if (legs != null) eq.setLeggings(new ItemStack(legs));
        if (boots != null) eq.setBoots(new ItemStack(boots));
        if (weapon != null) eq.setItemInMainHand(new ItemStack(weapon));
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HAND, EquipmentSlot.OFF_HAND, EquipmentSlot.HEAD,
                EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            eq.setDropChance(s, 0f);
        }
    }

    private void spawnBot(Location l, String type) {
        World w = l.getWorld();
        if (type.equals("player") || type.equals("pro")) {
            LivingEntity b = plugin.bots().spawn(l, null, 0, type.equals("pro") ? 3 : 2, type);
            if (b == null) spawnBot(l, "hard"); // Mannequin yoksa zombi botuna düş
            return;
        }
        if (type.equals("archer")) {
            w.spawn(l, Skeleton.class, sk -> {
                tag(sk, type);
                equip(sk, Material.IRON_HELMET, Material.IRON_CHESTPLATE, null, null, Material.BOW);
            });
            return;
        }
        w.spawn(l, Zombie.class, z -> {
            z.setBaby(false);
            z.setShouldBurnInDay(false);
            tag(z, type);
            switch (type) {
                case "easy" -> equip(z, Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.STONE_SWORD);
                case "normal" -> equip(z, Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS, Material.IRON_SWORD);
                case "hard" -> {
                    equip(z, Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS, Material.DIAMOND_SWORD);
                    AttributeInstance speed = z.getAttribute(Attribute.MOVEMENT_SPEED);
                    if (speed != null) speed.setBaseValue(0.30);
                }
                default -> equip(z, Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS, Material.MACE);
            }
        });
    }

    private void tag(LivingEntity le, String type) {
        le.customName(Text.c("&c[Bot] &7" + type));
        le.setCustomNameVisible(true);
        le.setRemoveWhenFarAway(false);
        le.getPersistentDataContainer().set(plugin.bots().botKey, PersistentDataType.BYTE, (byte) 1);
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) return List.of("spawn", "clear");
        if (a.length == 2 && a[0].equalsIgnoreCase("spawn")) return List.of("easy", "normal", "hard", "archer", "mace", "player", "pro");
        return List.of();
    }
}
