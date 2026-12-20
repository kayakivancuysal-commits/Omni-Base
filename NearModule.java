package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Set;

public class NearModule extends Module implements CommandHandler {
    public NearModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "near"; }
    @Override public String name() { return "Yakındakiler"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.SPYGLASS; }
    @Override public String description() { return "/near: 150 blok içindeki görünür oyuncuları mesafesiyle listeler."; }

    @Override
    public Set<String> commands() {
        return Set.of("near");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        int n = 0;
        for (Player o : p.getWorld().getPlayers()) {
            if (o.equals(p) || !p.canSee(o)) continue;
            double d = o.getLocation().distance(p.getLocation());
            if (d > 150) continue;
            Text.send(p, String.format(Locale.ROOT, "&f%s &7- &e%.0f blok", o.getName(), d));
            n++;
        }
        if (n == 0) Text.send(p, "&7Yakında kimse yok.");
        return true;
    }
}
