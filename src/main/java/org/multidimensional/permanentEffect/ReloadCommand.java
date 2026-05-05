package org.multidimensional.permanentEffect;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jspecify.annotations.NonNull;

/**
 * Command executor for the /permanenteffect reload command.
 * Checks permissions and reloads the plugin configuration.
 */
public class ReloadCommand implements CommandExecutor {

    private final PermanentEffect plugin;

    public ReloadCommand(PermanentEffect plugin) {
        this.plugin = plugin;
    }

    /**
     * Handles the command.
     * @param sender  The command sender (player or console)
     * @param command The command object
     * @param label   Alias used
     * @param args    Command arguments (expects "reload")
     * @return true always (command processed)
     */
    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String[] args) {
        // Only handle 'reload' subcommand
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (sender.hasPermission("permanenteffect.reload")) {
                plugin.reload();
                // Send success message to sender, using §a for green color
                sender.sendMessage("§a[PermanentEffect] Config reloaded, current effects: " + String.join(", ", plugin.getConfigManager().getEffectKeys()));
            } else {
                sender.sendMessage("§cYou don't have permission to execute this command!");
            }
            return true;
        }
        // Show usage if arguments are incorrect
        sender.sendMessage("§eUsage: /permanenteffect reload");
        return true;
    }
}