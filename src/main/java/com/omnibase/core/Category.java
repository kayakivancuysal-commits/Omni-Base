package com.omnibase.core;

import org.bukkit.Material;

public enum Category {
    COMBAT("Combat", Material.DIAMOND_SWORD),
    ITEMS("Eşyalar & Tarifler", Material.CRAFTING_TABLE),
    WORLD("Dünya", Material.GRASS_BLOCK),
    PLAYERS("Oyuncular", Material.PLAYER_HEAD),
    STAFF("Yetkili", Material.SHIELD),
    KITS("Kit & Kurallar", Material.CHEST),
    PERFORMANCE("Optimizer", Material.REDSTONE),
    SMP("SMP Modları", Material.NETHER_STAR);

    public final String title;
    public final Material icon;

    Category(String title, Material icon) {
        this.title = title;
        this.icon = icon;
    }
}
