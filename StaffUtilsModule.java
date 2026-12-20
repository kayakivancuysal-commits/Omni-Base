package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Set;

/** /fly, /gmc /gms /gma /gmsp ve /repair. */
public class StaffUtilsModule extends Module implements CommandHandler {
    public StaffUtilsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "staff-utils"; }
    @Override public String name() { return "Yetkili Kısayolları"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.ANVIL; }
    @Override public String description() { return "/fly, /gmc /gms /gma /gmsp (oyun modu), /repair."; }

    @Override
    public Set<String> commands() {
        return Set.of("fly", "gmc", "gms", "gma", "gmsp", "repair");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        Player t = a.length > 0 ? Bukkit.getPlayerExact(a[0]) : p;
        if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
        switch (cmd) {
            case "fly" -> {
                boolean on = !t.getAllowFlight();
                t.setAllowFlight(on);
                if (!on) t.setFlying(false);
                Text.send(p, "&fUçuş: " + (on ? "&aAÇIK" : "&cKAPALI") + " &7(" + t.getName() + ")");
            }
            case "gmc" -> t.setGameMode(GameMode.CREATIVE);
            case "gms" -> t.setGameMode(GameMode.SURVIVAL);
            case "gma" -> t.setGameMode(GameMode.ADVENTURE);
            case "gmsp" -> t.setGameMode(GameMode.SPECTATOR);
            case "repair" -> {
                ItemStack hand = p.getInventory().getItemInMainHand();
                ItemMeta meta = hand.getItemMeta();
                if (meta instanceof Damageable d) {
                    d.setDamage(0);
                    hand.setItemMeta(d);
                    Text.send(p, "&aEşya onarıldı.");
                } else {
                    Text.send(p, "&cElindeki eşya onarılamaz.");
                }
            }
        }
        if (cmd.startsWith("gm")) Text.send(p, "&aOyun modu değişti: &f" + t.getName());
        return true;
    }
}
