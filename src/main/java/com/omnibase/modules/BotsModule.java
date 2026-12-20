package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * PvP botları. Türler: easy, normal, hard, archer, mace (mob tabanlı) ve
 * player (Mannequin tabanlı, oyuncu görünümlü, kendi yürüme/vurma yapay zekâmızla).
 * Gerçek fake-player (NMS) değildir.
 */
public class BotsModule extends Module implements CommandHandler {
    private final NamespacedKey key = new NamespacedKey(plugin, "bot");
    private final Set<UUID> puppets = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> nextHit = new ConcurrentHashMap<>();
    private BukkitTask task;

    public BotsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "bots"; }
    @Override public String name() { return "PvP Botları"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.ZOMBIE_HEAD; }
    @Override public String description() { return "/bot spawn <easy|normal|hard|archer|mace|player> [adet], /bot clear."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max-per-command", "Maks. bot", Material.ZOMBIE_HEAD, 10, 1, 200));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tickPuppets, 2L, 2L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        puppets.clear();
        nextHit.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("bot");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.admin")) { Text.send(p, "&cYetkin yok."); return true; }
        if (a.length == 0) { Text.send(p, "Kullanım: /bot spawn <easy|normal|hard|archer|mace|player> [adet] | /bot clear"); return true; }
        if (a[0].equalsIgnoreCase("clear")) {
            int n = 0;
            for (World w : Bukkit.getWorlds()) {
                for (LivingEntity le : w.getLivingEntities()) {
                    if (le.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
                        le.remove();
                        n++;
                    }
                }
            }
            puppets.clear();
            nextHit.clear();
            Text.send(p, "&e" + n + " bot silindi.");
            return true;
        }
        if (!a[0].equalsIgnoreCase("spawn") || a.length < 2) { Text.send(p, "Kullanım: /bot spawn <tür> [adet]"); return true; }
        String type = a[1].toLowerCase();
        if (!List.of("easy", "normal", "hard", "archer", "mace", "player").contains(type)) {
            Text.send(p, "&cTür: easy, normal, hard, archer, mace, player");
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
        if (type.equals("player")) {
            EntityType et = Registry.ENTITY_TYPE.get(NamespacedKey.minecraft("mannequin"));
            if (et == null) {
                spawnBot(l, "hard"); // eski sürümde Mannequin yok
                return;
            }
            Entity ent = w.spawnEntity(l, et);
            if (ent instanceof LivingEntity le) {
                tag(le, type);
                le.setInvulnerable(false);
                equip(le, Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS, Material.DIAMOND_SWORD);
                puppets.add(le.getUniqueId());
            } else {
                ent.remove();
            }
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
        le.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
    }

    /** Mannequin botlarının yürüme ve vurma yapay zekâsı (2 tick'te bir). */
    private void tickPuppets() {
        Iterator<UUID> it = puppets.iterator();
        while (it.hasNext()) {
            UUID id = it.next();
            Entity en = Bukkit.getEntity(id);
            if (!(en instanceof LivingEntity le) || !le.isValid() || le.isDead()) {
                it.remove();
                nextHit.remove(id);
                continue;
            }
            Player target = null;
            double best = 40.0 * 40.0;
            for (Player p : le.getWorld().getPlayers()) {
                if (p.getGameMode() != GameMode.SURVIVAL && p.getGameMode() != GameMode.ADVENTURE) continue;
                double d = p.getLocation().distanceSquared(le.getLocation());
                if (d < best) {
                    best = d;
                    target = p;
                }
            }
            if (target == null) continue;
            double dist = Math.sqrt(best);

            Location face = le.getLocation();
            face.setDirection(target.getEyeLocation().toVector().subtract(le.getEyeLocation().toVector()));
            le.setRotation(face.getYaw(), face.getPitch());

            Vector dir = target.getLocation().toVector().subtract(le.getLocation().toVector());
            dir.setY(0);
            if (dist > 2.4 && dir.lengthSquared() > 1.0E-4) {
                dir.normalize();
                double y = le.getVelocity().getY();
                Block ahead = le.getLocation().add(dir).getBlock();
                if (le.isOnGround() && ahead.getType().isSolid() && ahead.getRelative(0, 1, 0).isPassable()) y = 0.42;
                le.setVelocity(new Vector(dir.getX() * 0.23, y, dir.getZ() * 0.23));
            }
            if (dist <= 3.2) {
                long now = System.currentTimeMillis();
                if (now >= nextHit.getOrDefault(id, 0L)) {
                    nextHit.put(id, now + 700L);
                    le.swingMainHand();
                    target.damage(5.0, le);
                }
            }
        }
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) return List.of("spawn", "clear");
        if (a.length == 2 && a[0].equalsIgnoreCase("spawn")) return List.of("easy", "normal", "hard", "archer", "mace", "player");
        return List.of();
    }
}
