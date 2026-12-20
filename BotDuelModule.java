package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** /duel bot [1-3]: seninle 1v1 dövüşen, pot içen bir bot çağırır. */
public class BotDuelModule extends Module implements CommandHandler {
    private final Map<UUID, UUID> duels = new HashMap<>();

    public BotDuelModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "bot-duel"; }
    @Override public String name() { return "Bot Düellosu"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.DIAMOND_SWORD; }
    @Override public String description() { return "/duel bot [1-3]: pot içen bir botla 1v1 antrenman. /duel stop"; }

    @Override
    protected void onDisable() {
        for (UUID bot : duels.values()) {
            Entity e = Bukkit.getEntity(bot);
            if (e != null) e.remove();
        }
        duels.clear();
    }

    @Override
    public Set<String> commands() {
        return Set.of("duel");
    }

    private void stop(UUID player) {
        UUID bot = duels.remove(player);
        if (bot == null) return;
        Entity e = Bukkit.getEntity(bot);
        if (e != null) e.remove();
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (a.length >= 1 && a[0].equalsIgnoreCase("stop")) {
            stop(p.getUniqueId());
            Text.send(p, "&eDüello bitti.");
            return true;
        }
        if (a.length < 1 || !a[0].equalsIgnoreCase("bot")) { Text.send(p, "Kullanım: /duel bot [1-3] | /duel stop"); return true; }
        if (!plugin.bots().available()) { Text.send(p, "&cBu sunucu sürümünde oyuncu görünümlü bot (Mannequin) yok."); return true; }
        if (duels.containsKey(p.getUniqueId())) { Text.send(p, "&cZaten bir düellodasın. /duel stop"); return true; }
        int tier = 2;
        if (a.length > 1) {
            try {
                tier = Math.max(1, Math.min(3, Integer.parseInt(a[1])));
            } catch (NumberFormatException ignored) {
            }
        }
        Location l = p.getLocation().add(p.getLocation().getDirection().setY(0).normalize().multiply(6));
        LivingEntity bot = plugin.bots().spawn(l, null, 0, tier, "Düello " + tier);
        if (bot == null) { Text.send(p, "&cBot oluşturulamadı."); return true; }
        duels.put(p.getUniqueId(), bot.getUniqueId());
        Text.send(p, "&aDüello başladı! Seviye &f" + tier + "&a. Bitirmek için /duel stop");
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length == 1) return List.of("bot", "stop");
        if (a.length == 2) return List.of("1", "2", "3");
        return List.of();
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        stop(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        stop(e.getPlayer().getUniqueId());
    }
}
