package org.multidimensional.permanentEffect;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

/**
 * Runnable task that applies configured potion effects to all online players.
 * Runs every second to refresh effects, ensuring they never expire.
 */
public class EffectApplier implements Runnable {

    /**
     * Executed every tick (20 ticks = 1 second) by the Bukkit scheduler.
     * Retrieves current effect list and applies each effect to every online player.
     */
    @Override
    public void run() {
        PermanentEffect plugin = PermanentEffect.getInstance();
        if (plugin == null) return; // Plugin not initialized

        List<PotionEffectType> effectTypes = plugin.getConfigManager().getEffectTypes();
        if (effectTypes.isEmpty()) return; // No effects to apply

        // Duration: 100 seconds * 20 ticks per second = 2000 ticks
        int durationTicks = 100 * 20;
        int amplifier = 0; // Effect level = amplifier + 1 (0 = level I)

        // Apply effects to all online players
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            for (PotionEffectType type : effectTypes) {
                // Remove existing effect of the same type to force refresh
                player.removePotionEffect(type);
                // Create new effect with desired duration and level
                PotionEffect effect = new PotionEffect(type, durationTicks, amplifier, false, true, true);
                player.addPotionEffect(effect);
            }
        }
    }
}