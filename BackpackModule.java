package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** /backpack: kalıcı 27 slotluk kişisel çanta. Yetkililer başkasınınkini açabilir. */
public class BackpackModule extends Module implements CommandHandler {
    static class BackpackHolder implements InventoryHolder {
        Inventory inv;
        UUID owner;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    private File file;
    private YamlConfiguration data;

    public BackpackModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "backpack"; }
    @Override public String name() { return "Sırt Çantası"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.BUNDLE; }
    @Override public String description() { return "/backpack ile kalıcı 27 slotluk kişisel depo."; }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "backpacks.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    protected void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getOpenInventory().getTopInventory().getHolder() instanceof BackpackHolder h) {
                store(h);
                p.closeInventory();
            }
        }
    }

    private synchronized void store(BackpackHolder h) {
        data.set(h.owner.toString(), Arrays.asList(h.inv.getContents()));
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("backpacks.yml kaydedilemedi: " + e.getMessage());
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("backpack");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        UUID owner = p.getUniqueId();
        if (a.length > 0) {
            if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cBaşkasının çantasını açma yetkin yok."); return true; }
            Player t = Bukkit.getPlayerExact(a[0]);
            if (t == null) { Text.send(p, "&cOyuncu çevrimdışı."); return true; }
            owner = t.getUniqueId();
        }
        BackpackHolder h = new BackpackHolder();
        h.owner = owner;
        h.inv = Bukkit.createInventory(h, 27, Text.c("&8Sırt Çantası"));
        List<?> list = data.getList(owner.toString());
        if (list != null) {
            for (int i = 0; i < 27 && i < list.size(); i++) {
                if (list.get(i) instanceof ItemStack it) h.inv.setItem(i, it);
            }
        }
        p.openInventory(h.inv);
        return true;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof BackpackHolder h) store(h);
    }
}
