package com.omnibase.core;

import com.omnibase.OmniBasePlugin;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Oyuncu görünümlü (Mannequin) bot motoru: yürür, zıplar, vurur, canı düşünce "pot" içer (iyileşir).
 * Sahipsiz botlar en yakın oyuncuya saldırır. Sahipli botlar (takım) sahibin düşmanına saldırır,
 * düşman yoksa sahibini takip eder. Mannequin bu sürümde yoksa spawn() null döner.
 */
public class BotManager {
    private static class Puppet {
        final UUID owner;
        final long expires;
        int pots;
        final double damage;
        final double speed;
        final long hitDelay;
        long nextHit;
        long nextPot;

        Puppet(UUID owner, long expires, int pots, double damage, double speed, long hitDelay) {
            this.owner = owner;
            this.expires = expires;
            this.pots = pots;
            this.damage = damage;
            this.speed = speed;
            this.hitDelay = hitDelay;
        }
    }

    private record Enemy(UUID target, long until) {}

    private final OmniBasePlugin plugin;
    public final NamespacedKey botKey;
    private final Map<UUID, Puppet> puppets = new ConcurrentHashMap<>();
    private final Map<UUID, Enemy> enemies = new ConcurrentHashMap<>();
    private BukkitTask task;

    public BotManager(OmniBasePlugin plugin) {
        this.plugin = plugin;
        this.botKey = new NamespacedKey(plugin, "bot");
    }

    public void start() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 2L, 2L);
    }

    public void stop() {
        if (task != null) task.cancel();
        removeAll();
    }

    public boolean available() {
        return Registry.ENTITY_TYPE.get(NamespacedKey.minecraft("mannequin")) != null;
    }

    /** tier 1 = demir, 2 = elmas, 3 = netherite. owner null ise sahipsiz (düşman) bot. */
    public LivingEntity spawn(Location l, UUID owner, int lifetimeSec, int tier, String label) {
        EntityType et = Registry.ENTITY_TYPE.get(NamespacedKey.minecraft("mannequin"));
        if (et == null || l.getWorld() == null) return null;
        Entity ent = l.getWorld().spawnEntity(l, et);
        if (!(ent instanceof LivingEntity le)) {
            ent.remove();
            return null;
        }
        int t = Math.max(1, Math.min(3, tier));
        le.customName(Text.c((owner == null ? "&c[Bot] " : "&a[Takım] ") + "&7" + label));
        le.setCustomNameVisible(true);
        le.setRemoveWhenFarAway(false);
        le.setPersistent(false);
        le.setInvulnerable(false);
        le.getPersistentDataContainer().set(botKey, PersistentDataType.BYTE, (byte) 1);

        EntityEquipment eq = le.getEquipment();
        if (eq != null) {
            switch (t) {
                case 1 -> {
                    eq.setHelmet(new ItemStack(Material.IRON_HELMET));
                    eq.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
                    eq.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
                    eq.setBoots(new ItemStack(Material.IRON_BOOTS));
                    eq.setItemInMainHand(new ItemStack(Material.IRON_SWORD));
                }
                case 2 -> {
                    eq.setHelmet(new ItemStack(Material.DIAMOND_HELMET));
                    eq.setChestplate(new ItemStack(Material.DIAMOND_CHESTPLATE));
                    eq.setLeggings(new ItemStack(Material.DIAMOND_LEGGINGS));
                    eq.setBoots(new ItemStack(Material.DIAMOND_BOOTS));
                    eq.setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
                }
                default -> {
                    eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
                    eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
                    eq.setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
                    eq.setBoots(new ItemStack(Material.NETHERITE_BOOTS));
                    eq.setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
                }
            }
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HAND, EquipmentSlot.OFF_HAND, EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                eq.setDropChance(s, 0f);
            }
        }
        long expires = lifetimeSec > 0 ? System.currentTimeMillis() + lifetimeSec * 1000L : 0L;
        puppets.put(le.getUniqueId(), new Puppet(owner, expires, t + 1, 4.0 + t * 1.5, 0.20 + t * 0.015, Math.max(450L, 800L - t * 120L)));
        return le;
    }

    public void markEnemy(UUID owner, UUID enemy) {
        if (hasSquad(owner)) enemies.put(owner, new Enemy(enemy, System.currentTimeMillis() + 15_000L));
    }

    public boolean hasSquad(UUID owner) {
        for (Puppet pp : puppets.values()) if (owner.equals(pp.owner)) return true;
        return false;
    }

    public UUID ownerOf(UUID entity) {
        Puppet pp = puppets.get(entity);
        return pp == null ? null : pp.owner;
    }

    public boolean isPuppet(UUID entity) {
        return puppets.containsKey(entity);
    }

    public void removeOwned(UUID owner) {
        Iterator<Map.Entry<UUID, Puppet>> it = puppets.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            if (owner.equals(en.getValue().owner)) {
                Entity e = Bukkit.getEntity(en.getKey());
                if (e != null) e.remove();
                it.remove();
            }
        }
        enemies.remove(owner);
    }

    public void removeAll() {
        for (UUID id : puppets.keySet()) {
            Entity e = Bukkit.getEntity(id);
            if (e != null) e.remove();
        }
        puppets.clear();
        enemies.clear();
    }

    private void tick() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Puppet>> it = puppets.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            Puppet pp = en.getValue();
            Entity e = Bukkit.getEntity(en.getKey());
            if (!(e instanceof LivingEntity le) || !le.isValid() || le.isDead()) {
                it.remove();
                continue;
            }
            if (pp.expires > 0 && now >= pp.expires) {
                le.remove();
                it.remove();
                continue;
            }
            Player owner = pp.owner == null ? null : Bukkit.getPlayer(pp.owner);
            if (pp.owner != null && owner == null) {
                le.remove();
                it.remove();
                continue;
            }
            pot(le, pp, now);
            Player target = chooseTarget(le, pp, now);
            if (target != null) engage(le, pp, target, now);
            else if (owner != null) follow(le, pp, owner);
        }
    }

    private void pot(LivingEntity le, Puppet pp, long now) {
        AttributeInstance mh = le.getAttribute(Attribute.MAX_HEALTH);
        double max = mh == null ? 20.0 : mh.getValue();
        if (pp.pots > 0 && le.getHealth() < max * 0.4 && now >= pp.nextPot) {
            pp.pots--;
            pp.nextPot = now + 1500L;
            le.setHealth(Math.min(max, le.getHealth() + max * 0.5));
            le.getWorld().playSound(le.getLocation(), Sound.ENTITY_WITCH_DRINK, 1f, 1f);
        }
    }

    private boolean fightable(Player p) {
        return !p.isDead() && (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE);
    }

    private Player chooseTarget(LivingEntity le, Puppet pp, long now) {
        if (pp.owner == null) {
            Player best = null;
            double bestD = 40.0 * 40.0;
            for (Player p : le.getWorld().getPlayers()) {
                if (!fightable(p)) continue;
                double d = p.getLocation().distanceSquared(le.getLocation());
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
            return best;
        }
        Enemy en = enemies.get(pp.owner);
        if (en == null || now >= en.until()) return null;
        Player t = Bukkit.getPlayer(en.target());
        if (t == null || !fightable(t) || !t.getWorld().equals(le.getWorld())) return null;
        return t;
    }

    private void face(LivingEntity le, Location at) {
        Location l = le.getLocation();
        l.setDirection(at.toVector().subtract(le.getEyeLocation().toVector()));
        le.setRotation(l.getYaw(), l.getPitch());
    }

    private void walk(LivingEntity le, Location to, double speed) {
        Vector dir = to.toVector().subtract(le.getLocation().toVector());
        dir.setY(0);
        if (dir.lengthSquared() < 1.0E-4) return;
        dir.normalize();
        double y = le.getVelocity().getY();
        Block ahead = le.getLocation().add(dir).getBlock();
        if (le.isOnGround() && ahead.getType().isSolid() && ahead.getRelative(0, 1, 0).isPassable()) y = 0.42;
        le.setVelocity(new Vector(dir.getX() * speed, y, dir.getZ() * speed));
    }

    private void engage(LivingEntity le, Puppet pp, Player target, long now) {
        double dist = target.getLocation().distance(le.getLocation());
        face(le, target.getEyeLocation());
        if (dist > 2.4) walk(le, target.getLocation(), pp.speed);
        if (dist <= 3.2 && now >= pp.nextHit) {
            pp.nextHit = now + pp.hitDelay;
            le.swingMainHand();
            target.damage(pp.damage, le);
        }
    }

    private void follow(LivingEntity le, Puppet pp, Player owner) {
        if (!owner.getWorld().equals(le.getWorld()) || owner.getLocation().distance(le.getLocation()) > 35) {
            le.teleport(owner.getLocation());
            return;
        }
        if (owner.getLocation().distance(le.getLocation()) > 5) {
            face(le, owner.getEyeLocation());
            walk(le, owner.getLocation(), pp.speed);
        }
    }
}
