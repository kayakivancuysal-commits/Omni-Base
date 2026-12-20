package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class DailyRewardModule extends Module implements CommandHandler {
    private File file;
    private YamlConfiguration data;

    public DailyRewardModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "daily-reward"; }
    @Override public String name() { return "Günlük Ödül"; }
    @Override public Category category() { return Category.KITS; }
    @Override public Material icon() { return Material.GOLD_INGOT; }
    @Override public String description() { return "/daily ile 24 saatte bir ödül eşyaları al."; }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "daily.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public Set<String> commands() {
        return Set.of("daily");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        String path = p.getUniqueId().toString();
        long now = System.currentTimeMillis();
        long cd = 24L * 3600_000L;
        long last = data.getLong(path, 0L);
        if (now - last < cd) {
            long mins = (cd - (now - last)) / 60000L + 1;
            Text.send(p, "&cGünlük ödülü almak için &f" + (mins / 60) + " sa " + (mins % 60) + " dk &cbeklemelisin.");
            return true;
        }
        for (String s : plugin.getConfig().getStringList("settings.daily-reward.items")) {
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
            plugin.getLogger().warning("daily.yml kaydedilemedi: " + e.getMessage());
        }
        Text.send(p, "&aGünlük ödülün envanterine eklendi!");
        return true;
    }
}
