package com.omnibase.core;

import com.omnibase.OmniBasePlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Oyun içi kontrol paneli (GUI). */
public final class Panel {
    private Panel() {}

    public static final int BACK_SLOT = 49;

    public static class Holder implements InventoryHolder {
        public Inventory inv;
        public final Category category; // null = ana menü
        public final Map<Integer, Category> cats = new HashMap<>();
        public final Map<Integer, Module> mods = new HashMap<>();
        public final Map<Integer, Setting> sets = new HashMap<>();
        public Module settingsModule; // null değilse ayar sayfası
        public int backSlot = BACK_SLOT;

        public Holder(Category category) {
            this.category = category;
        }

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    public static ItemStack item(Material mat, String name, List<String> lore, boolean glow) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(Text.c(name));
        List<Component> l = new ArrayList<>();
        for (String s : lore) l.add(Text.c(s));
        meta.lore(l);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        if (glow) meta.setEnchantmentGlintOverride(true);
        it.setItemMeta(meta);
        return it;
    }

    private static void fill(Inventory inv) {
        ItemStack glass = item(Material.GRAY_STAINED_GLASS_PANE, " ", List.of(), false);
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, glass);
    }

    public static void openMain(OmniBasePlugin plugin, Player p) {
        Holder h = new Holder(null);
        Inventory inv = Bukkit.createInventory(h, 36, Text.c("&8OmniBase &7| Kontrol Paneli"));
        h.inv = inv;
        fill(inv);

        int slot = 10;
        for (Category c : Category.values()) {
            if (slot % 9 == 8) slot += 2;
            List<Module> list = plugin.modules().in(c);
            long on = list.stream().filter(Module::isEnabled).count();
            inv.setItem(slot, item(c.icon, "&b" + c.title,
                    List.of("&7" + on + "/" + list.size() + " modül açık", "", "&eTıkla ve aç"), on > 0));
            h.cats.put(slot, c);
            slot++;
        }
        p.openInventory(inv);
    }

    public static void openCategory(OmniBasePlugin plugin, Player p, Category c) {
        Holder h = new Holder(c);
        Inventory inv = Bukkit.createInventory(h, 54, Text.c("&8OmniBase &7| " + c.title));
        h.inv = inv;
        fill(inv);

        int slot = 10;
        for (Module m : plugin.modules().in(c)) {
            if (slot % 9 == 8) slot += 2; // kenarları boş bırak
            if (slot >= 44) break;
            boolean on = m.isEnabled();
            inv.setItem(slot, item(m.icon(),
                    (on ? "&a" : "&c") + m.name(),
                    List.of("&7" + m.description(), "",
                            on ? "&aAÇIK" : "&cKAPALI", "&eSol tık: aç/kapat",
                            m.settings().isEmpty() ? "&8(ayarı yok)" : "&eSağ tık: ayarlar"),
                    on));
            h.mods.put(slot, m);
            slot++;
        }
        inv.setItem(BACK_SLOT, item(Material.ARROW, "&eGeri", List.of(), false));
        p.openInventory(inv);
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    public static void openSettings(OmniBasePlugin plugin, Player p, Module m) {
        Holder h = new Holder(m.category());
        h.settingsModule = m;
        h.backSlot = 31;
        Inventory inv = Bukkit.createInventory(h, 36, Text.c("&8" + m.name() + " &7| Ayarlar"));
        h.inv = inv;
        fill(inv);
        int slot = 10;
        for (Setting s : m.settings()) {
            if (slot % 9 == 8) slot += 2;
            if (slot >= 27) break;
            String path = "settings." + m.id() + "." + s.key();
            List<String> lore;
            if (s.bool()) {
                boolean v = plugin.getConfig().getBoolean(path, true);
                lore = List.of(v ? "&aAÇIK" : "&cKAPALI", "", "&eTıkla: değiştir");
            } else {
                double v = plugin.getConfig().getDouble(path);
                lore = List.of("&7Değer: &f" + fmt(v), "", "&eSol tık: +" + fmt(s.step()),
                        "&eSağ tık: -" + fmt(s.step()), "&7Shift: x10");
            }
            inv.setItem(slot, item(s.icon(), "&b" + s.label(), lore, false));
            h.sets.put(slot, s);
            slot++;
        }
        inv.setItem(h.backSlot, item(Material.ARROW, "&eGeri", List.of(), false));
        p.openInventory(inv);
    }
}
