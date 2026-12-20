package com.omnibase.core;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

public final class Text {
    private static final LegacyComponentSerializer L = LegacyComponentSerializer.legacyAmpersand();

    private Text() {}

    /** & renk kodlarıyla Component üretir (italik kapalı). */
    public static Component c(String s) {
        return L.deserialize(s).decoration(TextDecoration.ITALIC, false);
    }

    public static void send(CommandSender to, String msg) {
        to.sendMessage(L.deserialize("&8[&bOmniBase&8] &7" + msg));
    }
}
