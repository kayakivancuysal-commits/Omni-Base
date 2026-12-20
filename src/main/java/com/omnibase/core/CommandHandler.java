package com.omnibase.core;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

/** Komut sahibi modüller bunu uygular. */
public interface CommandHandler {
    Set<String> commands();

    boolean handle(Player p, String cmd, String[] args);

    default List<String> tab(Player p, String cmd, String[] args) {
        return List.of();
    }
}
