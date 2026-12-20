package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class KitsModule extends Module implements CommandHandler {
    private File file;
    private YamlConfiguration data;

    public KitsModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "kits"; }
    @Override public String name() { return "Kitler ve Kurallar"; }
    @Override public Category category() { return Category.KITS; }
    @Override public Material icon() { return Material.CHEST; }
    @Override public String description() { return "/kit <ad> ile kit al, /kit rules ile kuralları gör."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("cooldown-seconds","Kit beklemesi (sn)",Material.CHEST,300,0,86400));
    }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "kits-data.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public Set<String> commands() {
        return Set.of("kit");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        ConfigurationSection kits = plugin.getConfig().getConfigurationSection("settings.kits.kits");
        if (a.length == 0) {
            Text.send(p, "Kitler: &f" + (kits == null ? "yok" : String.join(", ", kits.getKeys(false))) + " &7| Kurallar: &f/kit rules");
            return true;
        }
        if (a[0].equalsIgnoreCase("rules")) {
            for (String line : plugin.getConfig().getStringList("settings.kits.rules")) Text.send(p, "&f" + line);
            return true;
        }
        String name = a[0].toLowerCase();
        List<String> items = plugin.getConfig().getStringList("settings.kits.kits." + name);
        if (items.isEmpty()) {
            Text.send(p, "&cBöyle bir kit yok.");
            return true;
        }
        long cd = plugin.getConfig().getLong("settings.kits.cooldown-seconds", 3600) * 1000L;
        String path = p.getUniqueId() + "." + name;
        long last = data.getLong(path, 0L);
        long now = System.currentTimeMillis();
        if (now - last < cd && !p.hasPermission("omnibase.admin")) {
            Text.send(p, "&cBu kit için &f" + ((cd - (now - last)) / 60000 + 1) + " dk &cbeklemelisin.");
            return true;
        }
        for (String s : items) {
            String[] parts = s.split(":");
            Material m = Material.matchMaterial(parts[0]);
            if (m == null) continue;
            int amount = 1;
            if (parts.length > 1) {
                try {
                    amount = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException ignored) {
                }
            }
            Map<Integer, ItemStack> left = p.getInventory().addItem(new ItemStack(m, amount));
            for (ItemStack rest : left.values()) p.getWorld().dropItemNaturally(p.getLocation(), rest);
        }
        data.set(path, now);
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("kits-data.yml kaydedilemedi: " + e.getMessage());
        }
        Text.send(p, "&aKit alındı: &f" + name);
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        if (a.length != 1) return List.of();
        List<String> out = new ArrayList<>(List.of("rules"));
        ConfigurationSection kits = plugin.getConfig().getConfigurationSection("settings.kits.kits");
        if (kits != null) out.addAll(kits.getKeys(false));
        out.removeIf(s -> !s.startsWith(a[0].toLowerCase()));
        return out;
    }
}
