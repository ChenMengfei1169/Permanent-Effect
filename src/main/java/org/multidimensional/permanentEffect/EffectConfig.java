package org.multidimensional.permanentEffect;

import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages plugin configuration, specifically the list of potion effects to apply.
 * Supports both legacy single-effect config and new multi-effect list format.
 */
public class EffectConfig {

    private final JavaPlugin plugin;
    private final List<PotionEffectType> effectTypes; // Resolved effect types
    private final List<String> effectKeys;           // Raw keys from config (e.g., "effect.minecraft.night_vision")
    private FileConfiguration config;

    public EffectConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        this.effectTypes = new ArrayList<>();
        this.effectKeys = new ArrayList<>();
    }

    /** Loads or creates config.yml and reads effect list. */
    public void loadConfig() {
        plugin.saveDefaultConfig();  // Create default config if missing
        plugin.reloadConfig();       // Reload from disk
        this.config = plugin.getConfig();
        readEffects();
    }

    /** Reloads config from disk and updates effect list. */
    public void reloadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        readEffects();
    }

    /**
     * Parses the 'effects' list from config (or legacy 'effect' entry).
     * Converts Minecraft effect keys (e.g., "effect.minecraft.night_vision")
     * into PotionEffectType objects using the registry.
     */
    private void readEffects() {
        effectTypes.clear();
        effectKeys.clear();

        List<String> rawEffects = new ArrayList<>();

        // Backward compatibility: if old single 'effect' exists and 'effects' doesn't, use the old field
        if (config.contains("effect") && !config.contains("effects")) {
            String single = config.getString("effect");
            if (single != null && !single.isEmpty()) {
                rawEffects.add(single);
                plugin.getLogger().info("Legacy single effect config detected, automatically converted. Consider using 'effects:' list format.");
            }
        } else {
            rawEffects = config.getStringList("effects");
        }

        // Fallback default effect if nothing is configured
        if (rawEffects.isEmpty()) {
            plugin.getLogger().warning("No effects configured, using default night vision");
            rawEffects.add("effect.minecraft.night_vision");
        }

        // Resolve each raw key to PotionEffectType
        for (String raw : rawEffects) {
            // Extract effect name after "effect.minecraft."
            String effectName = raw.replace("effect.minecraft.", "");
            NamespacedKey key = NamespacedKey.minecraft(effectName);
            // Use Registry API (recommended for Paper 1.21+)
            PotionEffectType type = org.bukkit.Registry.POTION_EFFECT_TYPE.get(key);
            if (type == null) {
                plugin.getLogger().warning("Invalid effect type: " + raw + ", skipped");
                continue;
            }
            effectTypes.add(type);
            effectKeys.add(raw);
        }

        // Ensure at least one valid effect exists
        if (effectTypes.isEmpty()) {
            plugin.getLogger().warning("No valid effect configs, using default night vision");
            PotionEffectType fallback = PotionEffectType.NIGHT_VISION;
            effectTypes.add(fallback);
            effectKeys.add("effect.minecraft.night_vision");
        }

        plugin.getLogger().info("Loaded " + effectTypes.size() + " effects: " + String.join(", ", effectKeys));
    }

    /** Returns a copy of the list of resolved effect types. */
    public List<PotionEffectType> getEffectTypes() {
        return new ArrayList<>(effectTypes);
    }

    /** Returns a copy of the list of raw effect keys (for logging/display). */
    public List<String> getEffectKeys() {
        return new ArrayList<>(effectKeys);
    }
}