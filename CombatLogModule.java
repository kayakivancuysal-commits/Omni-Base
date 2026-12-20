package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class CombatLogModule extends Module {
    private final Map<UUID, Long> tagged = new HashMap<>();
    private BukkitTask task;

    public CombatLogModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "combat-log"; }
    @Override public String name() { return "Combat Log"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.IRON_SWORD; }
    @Override public String description() { return "Savaşırken çıkanı öldürür, savaşta belirli komutları engeller."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("seconds","Combat süresi (sn)",Material.IRON_SWORD,5,5,120));
    }

    @Override
    protected void onEnable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<UUID, Long>> it = tagged.entrySet().iterator();
            while (it.hasNext()) {
                var en = it.next();
                Player p = Bukkit.getPlayer(en.getKey());
                if (now >= en.getValue()) {
                    it.remove();
                    if (p != null) {
                        p.sendActionBar(Text.c("&aCombat sona erdi"));
                    }
                } else if (p != null) {
                    long left = (en.getValue() - now) / 1000 + 1;
                    p.sendActionBar(Text.c("&cCombat: &f" + left + "s"));
                }
            }
        }, 20L, 20L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
        tagged.clear();
    }

    private void tag(Player p) {
        long secs = plugin.getConfig().getInt("settings.combat-log.seconds", 15);
        if (!tagged.containsKey(p.getUniqueId())) Text.send(p, "&cSavaştasın! Çıkma.");
        tagged.put(p.getUniqueId(), System.currentTimeMillis() + secs * 1000L);
    }

    public boolean inCombat(Player p) {
        Long until = tagged.get(p.getUniqueId());
        return until != null && System.currentTimeMillis() < until;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        Player attacker = Util.attacker(e.getDamager());
        if (attacker == null || attacker.equals(victim)) return;
        tag(victim);
        tag(attacker);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        if (inCombat(p)) {
            tagged.remove(p.getUniqueId());
            p.setHealth(0.0);
            Bukkit.broadcast(Text.c("&c" + p.getName() + " savaştan kaçarken oyundan çıktı ve öldü!"));
        } else {
            tagged.remove(p.getUniqueId());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        tagged.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        if (!inCombat(p)) return;
        String cmd = e.getMessage().substring(1).split(" ")[0].toLowerCase();
        if (plugin.getConfig().getStringList("settings.combat-log.blocked-commands").contains(cmd)) {
            e.setCancelled(true);
            Text.send(p, "&cSavaşırken bu komutu kullanamazsın.");
        }
    }
}
