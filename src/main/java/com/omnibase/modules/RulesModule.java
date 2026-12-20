package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** /rules: kurallar, aktif SMP modu kuralları ve yasaklı eşyalar için menü. */
public class RulesModule extends Module implements CommandHandler {
    static class RulesHolder implements InventoryHolder {
        Inventory inv;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    public RulesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "rules"; }
    @Override public String name() { return "Kural Sayfaları"; }
    @Override public Category category() { return Category.KITS; }
    @Override public Material icon() { return Material.BOOK; }
    @Override public String description() { return "/rules: sunucu kuralları, aktif SMP modları ve yasaklı eşyalar."; }

    @Override
    protected void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getOpenInventory().getTopInventory().getHolder() instanceof RulesHolder) p.closeInventory();
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("rules");
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        RulesHolder h = new RulesHolder();
        Inventory inv = Bukkit.createInventory(h, 45, Text.c("&8Sunucu Kuralları"));
        h.inv = inv;

        List<String> rules = new ArrayList<>();
        for (String s : plugin.getConfig().getStringList("settings.rules.lines")) rules.add("&f" + s);
        if (rules.isEmpty()) rules.add("&7Kural tanımlanmamış.");
        inv.setItem(4, Panel.item(Material.BOOK, "&eSunucu Kuralları", rules, false));

        List<String> modes = new ArrayList<>();
        for (Module m : plugin.modules().in(Category.SMP)) {
            if (!m.isEnabled()) continue;
            modes.add("&b" + m.name());
            for (String r : m.rules()) modes.add("&7 - " + r);
        }
        if (modes.isEmpty()) modes.add("&7Aktif SMP modu yok.");
        inv.setItem(13, Panel.item(Material.NETHER_STAR, "&bAktif SMP Modları", modes, false));

        inv.setItem(22, Panel.item(Material.BARRIER, "&cYasaklı Eşyalar", List.of("&7Bu eşyalar sunucuda yasak."), false));
        BannedItemsModule banned = plugin.modules().get(BannedItemsModule.class);
        if (banned != null && banned.isEnabled()) {
            int slot = 27;
            for (String n : plugin.getConfig().getStringList("settings.banned-items.list")) {
                Material m = Material.matchMaterial(n);
                if (m == null || !m.isItem() || slot >= 45) continue;
                ItemStack it = new ItemStack(m);
                inv.setItem(slot++, Panel.item(m, "&c" + m.name(), List.of("&7Yasaklı"), false));
            }
        }
        p.openInventory(inv);
        return true;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof RulesHolder) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof RulesHolder) e.setCancelled(true);
    }
}
