package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

/** Combat tag aktifken elytra ve pearl/chorus kullanımını engeller. Combat Log modülü açık olmalı. */
public class CombatRestrictionsModule extends Module {
    public CombatRestrictionsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "combat-restrictions"; }
    @Override public String name() { return "Combat Kısıtları"; }
    @Override public Category category() { return Category.COMBAT; }
    @Override public Material icon() { return Material.TRIPWIRE_HOOK; }
    @Override public String description() { return "Savaştayken elytra ve pearl/chorus kullanımını engeller (Combat Log gerekir)."; }
    @Override public boolean defaultOn() { return false; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.flag("block-elytra", "Elytra'yı engelle", Material.ELYTRA),
            Setting.flag("block-pearl", "Pearl/chorus'u engelle", Material.ENDER_PEARL));
    }

    private boolean inCombat(Player p) {
        CombatLogModule cl = plugin.modules().get(CombatLogModule.class);
        return cl != null && cl.isEnabled() && cl.inCombat(p);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (!e.getAction().isRightClick() || !plugin.getConfig().getBoolean("settings.combat-restrictions.block-pearl", true)) return;
        ItemStack it = e.getItem();
        if (it == null || (it.getType() != Material.ENDER_PEARL && it.getType() != Material.CHORUS_FRUIT)) return;
        if (inCombat(e.getPlayer())) {
            e.setCancelled(true);
            Text.send(e.getPlayer(), "&cSavaşırken bunu kullanamazsın.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onGlide(EntityToggleGlideEvent e) {
        if (!(e.getEntity() instanceof Player p) || !e.isGliding()) return;
        if (!plugin.getConfig().getBoolean("settings.combat-restrictions.block-elytra", true)) return;
        if (inCombat(p)) {
            e.setCancelled(true);
            Text.send(p, "&cSavaşırken elytra kullanamazsın.");
        }
    }
}
