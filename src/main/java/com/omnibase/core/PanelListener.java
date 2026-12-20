package com.omnibase.core;

import com.omnibase.OmniBasePlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class PanelListener implements Listener {
    private final OmniBasePlugin plugin;

    public PanelListener(OmniBasePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Panel.Holder) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Panel.Holder h)) return;
        e.setCancelled(true);
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!p.hasPermission("omnibase.admin")) {
            p.closeInventory();
            return;
        }

        int slot = e.getSlot();
        if (h.settingsModule != null) {
            Module sm = h.settingsModule;
            if (slot == h.backSlot) {
                Panel.openCategory(plugin, p, sm.category());
                return;
            }
            Setting st = h.sets.get(slot);
            if (st == null) return;
            String path = "settings." + sm.id() + "." + st.key();
            if (st.bool()) {
                plugin.getConfig().set(path, !plugin.getConfig().getBoolean(path, true));
            } else {
                double v = plugin.getConfig().getDouble(path);
                double d = st.step() * (e.isShiftClick() ? 10 : 1) * (e.isRightClick() ? -1 : 1);
                v = Math.max(st.min(), Math.min(st.max(), Math.round((v + d) * 100.0) / 100.0));
                if (st.step() % 1 == 0) plugin.getConfig().set(path, (int) Math.round(v));
                else plugin.getConfig().set(path, v);
            }
            plugin.saveConfig();
            if (sm.isEnabled()) {
                sm.disable();
                sm.enable();
            }
            Panel.openSettings(plugin, p, sm);
            return;
        }
        if (h.category == null) {
            Category c = h.cats.get(slot);
            if (c != null) Panel.openCategory(plugin, p, c);
            return;
        }
        if (slot == Panel.BACK_SLOT) {
            Panel.openMain(plugin, p);
            return;
        }
        Module m = h.mods.get(slot);
        if (m != null) {
            if (e.isRightClick() && !m.settings().isEmpty()) {
                Panel.openSettings(plugin, p, m);
                return;
            }
            plugin.modules().toggle(m);
            Panel.openCategory(plugin, p, h.category);
        }
    }
}
