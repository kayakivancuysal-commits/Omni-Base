package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class ChatFilterModule extends Module {
    private final Map<UUID, Long> lastMsg = new ConcurrentHashMap<>();
    private Pattern pattern;

    public ChatFilterModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "chat-filter"; }
    @Override public String name() { return "Sohbet Filtresi"; }
    @Override public Category category() { return Category.PLAYERS; }
    @Override public Material icon() { return Material.HOPPER; }
    @Override public String description() { return "Yasaklı kelimeleri yıldızlar, mesajlar arası bekleme koyar."; }
    @Override public java.util.List<Setting> settings() {
        return java.util.List.of(
            Setting.num("delay-seconds", "Mesaj aralığı (sn)", Material.CLOCK, 1, 0, 30));
    }

    @Override
    protected void onEnable() {
        List<String> words = plugin.getConfig().getStringList("settings.chat-filter.words");
        pattern = null;
        if (words.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isBlank()) continue;
            if (sb.length() > 0) sb.append('|');
            sb.append(Pattern.quote(w.trim()));
        }
        if (sb.length() == 0) return;
        pattern = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])(" + sb + ")(?![\\p{L}\\p{N}])");
    }

    @Override
    protected void onDisable() {
        lastMsg.clear();
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        Player p = e.getPlayer();
        if (p.hasPermission("omnibase.staff")) return;
        long delay = plugin.getConfig().getLong("settings.chat-filter.delay-seconds", 2) * 1000L;
        long now = System.currentTimeMillis();
        Long last = lastMsg.get(p.getUniqueId());
        if (delay > 0 && last != null && now - last < delay) {
            e.setCancelled(true);
            Text.send(p, "&cÇok hızlı yazıyorsun.");
            return;
        }
        lastMsg.put(p.getUniqueId(), now);
        if (pattern == null) return;
        String text = PlainTextComponentSerializer.plainText().serialize(e.message());
        String filtered = pattern.matcher(text).replaceAll(r -> "*".repeat(r.group().length()));
        if (!filtered.equals(text)) e.message(Component.text(filtered));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        lastMsg.remove(e.getPlayer().getUniqueId());
    }
}
