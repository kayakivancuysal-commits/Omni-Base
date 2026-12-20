package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.scheduler.BukkitTask;

public class ItemClearModule extends Module {
    private BukkitTask task;
    private int left;

    public ItemClearModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "item-clear"; }
    @Override public String name() { return "Yer Eşyası Temizleme"; }
    @Override public Category category() { return Category.PERFORMANCE; }
    @Override public Material icon() { return Material.LAVA_BUCKET; }
    @Override public String description() { return "Yerdeki eşyaları belirli aralıkla uyarı vererek temizler."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("interval-seconds","Aralık (sn)",Material.LAVA_BUCKET,30,60,3600));
    }
    @Override public boolean defaultOn() { return false; }

    @Override
    protected void onEnable() {
        int interval = Math.max(30, plugin.getConfig().getInt("settings.item-clear.interval-seconds", 300));
        left = interval;
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            left--;
            if (left == 30 || left == 10 || left == 5) {
                Bukkit.broadcast(Text.c("&8[&bOptimizer&8] &eYerdeki eşyalar &f" + left + " &esaniye sonra temizlenecek!"));
            }
            if (left <= 0) {
                int n = 0;
                for (World w : Bukkit.getWorlds()) {
                    for (Item it : w.getEntitiesByClass(Item.class)) {
                        it.remove();
                        n++;
                    }
                }
                Bukkit.broadcast(Text.c("&8[&bOptimizer&8] &a" + n + " &7eşya temizlendi."));
                left = interval;
            }
        }, 20L, 20L);
    }

    @Override
    protected void onDisable() {
        if (task != null) task.cancel();
    }
}
