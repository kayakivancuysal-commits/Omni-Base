package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Set;

/** /skin <oyuncu>: başka bir oyuncunun skinini giy. Sunucunun Mojang'a erişimi gerekir. */
public class SkinModule extends Module implements CommandHandler {
    private final NamespacedKey key = new NamespacedKey(plugin, "skin");

    public SkinModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "skin"; }
    @Override public String name() { return "Skin Değiştirme"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.LEATHER_CHESTPLATE; }
    @Override public String description() { return "/skin <oyuncu> ile başka bir oyuncunun skinini giy, /skin reset ile sıfırla."; }
    @Override public boolean defaultOn() { return false; }

    @Override
    public Set<String> commands() {
        return Set.of("skin");
    }

    private void applySkin(Player p, String skinName, boolean save) {
        PlayerProfile src = Bukkit.createProfile(skinName);
        src.update().thenAccept(res -> Bukkit.getScheduler().runTask(plugin, () -> {
            if (!p.isOnline()) return;
            ProfileProperty tex = null;
            for (ProfileProperty pp : res.getProperties()) if (pp.getName().equals("textures")) tex = pp;
            if (tex == null) {
                Text.send(p, "&cBu isimde bir skin bulunamadı.");
                return;
            }
            PlayerProfile mine = p.getPlayerProfile();
            mine.setProperty(tex);
            p.setPlayerProfile(mine);
            if (save) p.getPersistentDataContainer().set(key, PersistentDataType.STRING, skinName);
            Text.send(p, "&aSkin uygulandı: &f" + skinName);
        })).exceptionally(ex -> {
            Bukkit.getScheduler().runTask(plugin, () -> Text.send(p, "&cSkin alınamadı (Mojang'a erişilemiyor olabilir)."));
            return null;
        });
    }

    @Override
    public boolean handle(Player p, String cmd, String[] a) {
        if (a.length < 1) { Text.send(p, "Kullanım: /skin <oyuncu adı> | /skin reset"); return true; }
        if (a[0].equalsIgnoreCase("reset")) {
            p.getPersistentDataContainer().remove(key);
            applySkin(p, p.getName(), false);
            return true;
        }
        if (!a[0].matches("[A-Za-z0-9_]{3,16}")) { Text.send(p, "&cGeçersiz oyuncu adı."); return true; }
        Text.send(p, "&eSkin alınıyor...");
        applySkin(p, a[0], true);
        return true;
    }

    @Override
    public List<String> tab(Player p, String cmd, String[] a) {
        return a.length == 1 ? List.of("reset") : List.of();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        String s = p.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (s != null) Bukkit.getScheduler().runTaskLater(plugin, () -> applySkin(p, s, false), 20L);
    }
}
