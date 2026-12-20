package com.omnibase.core;

import com.omnibase.OmniBasePlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ModuleManager {
    private final OmniBasePlugin plugin;
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private File file;
    private YamlConfiguration state;

    public ModuleManager(OmniBasePlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.getDataFolder().mkdirs();
        file = new File(plugin.getDataFolder(), "modules.yml");
        state = YamlConfiguration.loadConfiguration(file);
    }

    public void register(Module m) {
        modules.put(m.id(), m);
    }

    public Collection<Module> all() {
        return modules.values();
    }

    public List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules.values()) if (m.category() == c) out.add(m);
        return out;
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules.values()) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    public void enableConfigured() {
        for (Module m : modules.values()) {
            if (state.getBoolean(m.id(), m.defaultOn())) {
                try {
                    m.enable();
                } catch (Exception ex) {
                    plugin.getLogger().severe("Modül açılamadı: " + m.id() + " -> " + ex);
                }
            }
        }
    }

    public void toggle(Module m) {
        boolean on = !m.isEnabled();
        try {
            if (on) m.enable(); else m.disable();
        } catch (Exception ex) {
            plugin.getLogger().severe("Modül değiştirilemedi: " + m.id() + " -> " + ex);
            return;
        }
        state.set(m.id(), on);
        try {
            state.save(file);
        } catch (IOException ex) {
            plugin.getLogger().warning("modules.yml kaydedilemedi: " + ex.getMessage());
        }
    }

    public void disableAll() {
        for (Module m : modules.values()) {
            try {
                m.disable();
            } catch (Exception ignored) {
            }
        }
    }
}
