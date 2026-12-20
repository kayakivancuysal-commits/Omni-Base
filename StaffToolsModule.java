package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class StaffToolsModule extends Module implements CommandHandler {
    public StaffToolsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "staff-tools"; }
    @Override public String name() { return "Yetkili Araçları"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.COMPASS; }
    @Override public String description() { return "/invsee, /heal, /feed"; }

    @Override
    public Set<String> commands() {
        return Set.of("invsee", "heal", "feed");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        Player t = a.length > 0 ? Bukkit.getPlayerExact(a[0]) : p;
        if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
        switch (cmd) {
            case "invsee" -> {
                if (t.equals(p)) { Text.send(p, "Kullanım: /invsee <oyuncu>"); return true; }
                p.openInventory(t.getInventory());
            }
            case "heal" -> {
                AttributeInstance max = t.getAttribute(Attribute.MAX_HEALTH);
                t.setHealth(max == null ? 20.0 : max.getValue());
                t.setFoodLevel(20);
                t.setSaturation(20f);
                Text.send(p, "&aİyileştirildi: &f" + t.getName());
            }
            case "feed" -> {
                t.setFoodLevel(20);
                t.setSaturation(20f);
                Text.send(p, "&aDoyuruldu: &f" + t.getName());
            }
        }
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        List<String> out = new ArrayList<>();
        if (a.length == 1) for (Player o : Bukkit.getOnlinePlayers()) if (o.getName().toLowerCase().startsWith(a[0].toLowerCase())) out.add(o.getName());
        return out;
    }
}
