package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/** Yetkili modu: envanteri saklar, creative + vanish verir, çıkınca geri yükler. */
public class StaffModeModule extends Module implements CommandHandler {
    private File file;
    private YamlConfiguration data;

    public StaffModeModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "staff-mode"; }
    @Override public String name() { return "Yetkili Modu"; }
    @Override public Category category() { return Category.STAFF; }
    @Override public Material icon() { return Material.NETHERITE_HELMET; }
    @Override public String description() { return "/staffmode: envanter yedeklenir, creative ve vanish açılır."; }

    @Override
    protected void onEnable() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "staffmode.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    private void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("staffmode.yml kaydedilemedi: " + e.getMessage());
        }
    }

    @Override
    public Set<String> commands() {
        return Set.of("staffmode");
    }

    private void vanish(Player p, boolean want) {
        VanishModule vm = plugin.modules().get(VanishModule.class);
        if (vm != null && vm.isEnabled() && vm.isVanished(p) != want) vm.handle(p, "vanish", new String[0]);
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (!p.hasPermission("omnibase.staff")) { Text.send(p, "&cYetkin yok."); return true; }
        String id = p.getUniqueId().toString();
        if (!data.contains(id)) {
            data.set(id + ".inv", Arrays.asList(p.getInventory().getContents()));
            data.set(id + ".gm", p.getGameMode().name());
            save();
            p.getInventory().clear();
            p.setGameMode(GameMode.CREATIVE);
            vanish(p, true);
            Text.send(p, "&aYetkili modu AÇIK. Envanterin saklandı.");
        } else {
            ItemStack[] inv = new ItemStack[p.getInventory().getContents().length];
            List<?> list = data.getList(id + ".inv");
            if (list != null) {
                for (int i = 0; i < inv.length && i < list.size(); i++) {
                    if (list.get(i) instanceof ItemStack it) inv[i] = it;
                }
            }
            p.getInventory().setContents(inv);
            try {
                p.setGameMode(GameMode.valueOf(data.getString(id + ".gm", "SURVIVAL")));
            } catch (IllegalArgumentException ex) {
                p.setGameMode(GameMode.SURVIVAL);
            }
            vanish(p, false);
            data.set(id, null);
            save();
            Text.send(p, "&eYetkili modu KAPALI. Envanterin geri yüklendi.");
        }
        return true;
    }
}
