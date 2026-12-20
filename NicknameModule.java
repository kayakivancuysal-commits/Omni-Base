package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.Set;

public class NicknameModule extends Module implements CommandHandler {
    private final NamespacedKey key = new NamespacedKey(plugin, "nick");

    public NicknameModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "nicknames"; }
    @Override public String name() { return "Takma Ad"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.NAME_TAG; }
    @Override public String description() { return "/nick <ad> ile sohbette ve tab listesinde farklı isim."; }

    @Override
    public Set<String> commands() {
        return Set.of("nick");
    }

    private void apply(Player p, String nick) {
        if (nick == null) {
            p.displayName(null);
            p.playerListName(null);
        } else {
            p.displayName(Text.c(nick));
            p.playerListName(Text.c(nick));
        }
    }

    @Override
    public boolean handle(Player p, String cmd, String[] args) {
        if (args.length == 0) {
            Text.send(p, "Kullanım: /nick <ad> veya /nick off");
            return true;
        }
        if (args[0].equalsIgnoreCase("off")) {
            p.getPersistentDataContainer().remove(key);
            apply(p, null);
            Text.send(p, "&eTakma adın kaldırıldı.");
            return true;
        }
        String nick = args[0];
        if (!p.hasPermission("omnibase.nick.color")) nick = nick.replaceAll("(?i)&[0-9a-fk-or]", "");
        String plain = nick.replaceAll("(?i)&[0-9a-fk-or]", "");
        if (plain.length() < 3 || plain.length() > 16) {
            Text.send(p, "&cTakma ad 3-16 karakter olmalı.");
            return true;
        }
        p.getPersistentDataContainer().set(key, PersistentDataType.STRING, nick);
        apply(p, nick);
        Text.send(p, "&aTakma adın: &r" + nick);
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        String nick = e.getPlayer().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (nick != null) apply(e.getPlayer(), nick);
    }
}
