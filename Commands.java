package com.omnibase.core;

import com.omnibase.OmniBasePlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;

public class Commands implements TabExecutor {
    private final OmniBasePlugin plugin;

    public Commands(OmniBasePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        String n = c.getName().toLowerCase();

        if (n.equals("omnibase")) {
            if (!s.hasPermission("omnibase.admin")) {
                Text.send(s, "&cYetkin yok.");
                return true;
            }
            if (a.length > 0 && a[0].equalsIgnoreCase("reload")) {
                plugin.reloadConfig();
                Text.send(s, "&aAyarlar yenilendi. (Modülleri panelden kapatıp açarak yeni ayarları uygula.)");
                return true;
            }
            if (s instanceof Player p) Panel.openMain(plugin, p);
            else Text.send(s, "Panel sadece oyun içinde açılır.");
            return true;
        }

        if (!(s instanceof Player p)) {
            Text.send(s, "Bu komut sadece oyuncular için.");
            return true;
        }

        for (Module m : plugin.modules().all()) {
            if (m instanceof CommandHandler h && h.commands().contains(n)) {
                if (!m.isEnabled()) {
                    Text.send(p, "&cBu özellik şu an kapalı.");
                    return true;
                }
                return h.handle(p, n, a);
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String label, String[] a) {
        if (!(s instanceof Player p)) return List.of();
        String n = c.getName().toLowerCase();
        for (Module m : plugin.modules().all()) {
            if (m.isEnabled() && m instanceof CommandHandler h && h.commands().contains(n)) {
                return h.tab(p, n, a);
            }
        }
        return List.of();
    }
}
