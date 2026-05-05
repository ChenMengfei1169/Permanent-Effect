package org.multidimensional.permanentEffect;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;

/**
 * Main plugin class for PermanentEffect.
 * Initializes configuration, schedules the effect applier task, and registers the reload command.
 */
public final class PermanentEffect extends JavaPlugin {

    private static PermanentEffect instance;
    private EffectConfig configManager;
    private BukkitTask effectTask; // Recurring task that applies effects every second

    /** Returns the plugin instance (useful for other classes to access the config). */
    public static PermanentEffect getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        configManager = new EffectConfig(this);
        configManager.loadConfig();

        // Register /permanenteffect reload command
        Objects.requireNonNull(getCommand("permanenteffect")).setExecutor(new ReloadCommand(this));

        // Schedule effect applier to run every 20 ticks (1 second), starting immediately
        effectTask = Bukkit.getScheduler().runTaskTimer(this, new EffectApplier(), 0L, 20L);

        getLogger().info("PermanentEffect enabled, current effects: " + String.join(", ", configManager.getEffectKeys()));
    }

    @Override
    public void onDisable() {
        // Cancel the repeating task to clean up
        if (effectTask != null) {
            effectTask.cancel();
        }
        getLogger().info("PermanentEffect disabled");
    }

    /** Returns the configuration manager. */
    public EffectConfig getConfigManager() {
        return configManager;
    }

    /** Reloads configuration and logs the new effect list. */
    public void reload() {
        configManager.reloadConfig();
        getLogger().info("Config reloaded, current effects: " + String.join(", ", configManager.getEffectKeys()));
    }
}