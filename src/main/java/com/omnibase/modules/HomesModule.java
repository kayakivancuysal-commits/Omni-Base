package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HomesModule extends Module implements CommandHandler {
    private File file;
    private YamlConfiguration data;

    public HomesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    static class HomesHolder implements InventoryHolder {
        Inventory inv;
        final Map<Integer, String> slots = new HashMap<>();

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    @Override public String id() { return "homes"; }
    @Override public String name() { return "Home Sistemi"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.RED_BED; }
    @Override public String description() { return "/sethome /home /delhome ve /homes menüsü"; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("max","Maks. home",Material.RED_BED,1,1,50));
    }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "homes.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    protected void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getOpenInventory().getTopInventory().getHolder() instanceof HomesHolder) p.closeInventory();
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("sethome", "home", "delhome", "homes");
    }

    private Set<String> names(Player p) {
        ConfigurationSection s = data.getConfigurationSection(p.getUniqueId().toString());
        return s == null ? new TreeSet<>() : new TreeSet<>(s.getKeys(false));
    }

    private String path(Player p, String name) {
        return p.getUniqueId() + "." + name;
    }

    private void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("homes.yml kaydedilemedi: " + e.getMessage());
        }
    }

    @Override
    public boolean handle(Player p, String cmd, String[] args) {
        String name = args.length > 0 ? args[0].toLowerCase() : "home";
        switch (cmd) {
            case "sethome" -> {
                if (!name.matches("[a-z0-9_-]{1,16}")) {
                    Text.send(p, "&cGeçersiz isim. (harf, rakam, _ ve - kullan, en fazla 16)");
                    return true;
                }
                Set<String> have = names(p);
                int max = plugin.getConfig().getInt("settings.homes.max", 3);
                if (!have.contains(name) && !p.hasPermission("omnibase.homes.unlimited") && have.size() >= max) {
                    Text.send(p, "&cEn fazla " + max + " home belirleyebilirsin.");
                    return true;
                }
                data.set(path(p, name), p.getLocation());
                save();
                Text.send(p, "&aHome kaydedildi: &f" + name);
            }
            case "home" -> {
                Location l = data.getLocation(path(p, name));
                if (l == null) {
                    Text.send(p, "&cBöyle bir home yok. Liste için /homes");
                    return true;
                }
                p.teleportAsync(l);
                Text.send(p, "&aIşınlanıyorsun: &f" + name);
            }
            case "delhome" -> {
                if (data.get(path(p, name)) == null) {
                    Text.send(p, "&cBöyle bir home yok.");
                    return true;
                }
                data.set(path(p, name), null);
                save();
                Text.send(p, "&eHome silindi: &f" + name);
            }
            case "homes" -> openGui(p);
        }
        return true;
    }

    private void openGui(Player p) {
        HomesHolder h = new HomesHolder();
        Inventory inv = Bukkit.createInventory(h, 54, Text.c("&8Home'larım"));
        h.inv = inv;
        int i = 0;
        for (String n : names(p)) {
            if (i >= 54) break;
            inv.setItem(i, Panel.item(Material.RED_BED, "&a" + n,
                    List.of("&eSol tık: ışınlan", "&cSağ tık: sil"), false));
            h.slots.put(i, n);
            i++;
        }
        p.openInventory(inv);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof HomesHolder) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof HomesHolder h)) return;
        e.setCancelled(true);
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String n = h.slots.get(e.getSlot());
        if (n == null) return;
        if (e.isRightClick()) {
            data.set(path(p, n), null);
            save();
            Text.send(p, "&eHome silindi: &f" + n);
            openGui(p);
        } else {
            Location l = data.getLocation(path(p, n));
            p.closeInventory();
            if (l != null) {
                p.teleportAsync(l);
                Text.send(p, "&aIşınlanıyorsun: &f" + n);
            }
        }
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] args) {
        if (args.length == 1 && (cmd.equals("home") || cmd.equals("delhome"))) {
            List<String> out = new ArrayList<>();
            for (String n : names(p)) if (n.startsWith(args[0].toLowerCase())) out.add(n);
            return out;
        }
        return List.of();
    }
}
