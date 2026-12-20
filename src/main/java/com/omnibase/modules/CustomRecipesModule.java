package com.omnibase.modules;

import com.omnibase.OmniBasePlugin;
import com.omnibase.core.*;
import com.omnibase.core.Module;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.ArrayList;
import java.util.List;

/** Ek tarifler: büyülü altın elma, eyer, isim etiketi. */
public class CustomRecipesModule extends Module {
    private final List<NamespacedKey> keys = new ArrayList<>();

    public CustomRecipesModule(OmniBasePlugin plugin) {
        super(plugin);
    }

    @Override public String id() { return "custom-recipes"; }
    @Override public String name() { return "Ek Tarifler"; }
    @Override public Category category() { return Category.ITEMS; }
    @Override public Material icon() { return Material.KNOWLEDGE_BOOK; }
    @Override public String description() { return "Büyülü altın elma, eyer ve isim etiketi için üretim tarifleri."; }

    private void add(org.bukkit.inventory.Recipe r, NamespacedKey k) {
        Bukkit.removeRecipe(k);
        try {
            Bukkit.addRecipe(r);
            keys.add(k);
        } catch (IllegalStateException ex) {
            plugin.getLogger().warning("Tarif eklenemedi: " + k);
        }
    }

    @Override
    protected void onEnable() {
        NamespacedKey k1 = new NamespacedKey(plugin, "egap");
        ShapedRecipe egap = new ShapedRecipe(k1, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE));
        egap.shape("GGG", "GAG", "GGG");
        egap.setIngredient('G', Material.GOLD_BLOCK);
        egap.setIngredient('A', Material.APPLE);
        add(egap, k1);

        NamespacedKey k2 = new NamespacedKey(plugin, "saddle");
        ShapedRecipe saddle = new ShapedRecipe(k2, new ItemStack(Material.SADDLE));
        saddle.shape("LLL", "LIL", "I I");
        saddle.setIngredient('L', Material.LEATHER);
        saddle.setIngredient('I', Material.IRON_INGOT);
        add(saddle, k2);

        NamespacedKey k3 = new NamespacedKey(plugin, "name_tag");
        ShapelessRecipe tag = new ShapelessRecipe(k3, new ItemStack(Material.NAME_TAG));
        tag.addIngredient(Material.PAPER);
        tag.addIngredient(Material.STRING);
        tag.addIngredient(Material.INK_SAC);
        add(tag, k3);
    }

    @Override
    protected void onDisable() {
        for (NamespacedKey k : keys) Bukkit.removeRecipe(k);
        keys.clear();
    }
}
