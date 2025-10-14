package me.colonelneon.plotProtection.Manager.Command;

import me.colonelneon.plotProtection.Commands.Claim;
import me.colonelneon.plotProtection.Commands.Declaim;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.plugin.java.JavaPlugin;

public class CommandManager {
    PlotProtection plugin;
    public CommandManager(PlotProtection plotProtection) {
        plugin = plotProtection;
    }

    public void initialise() {
        plugin.registerCommand("claim", new Claim(plugin));
        plugin.registerCommand("declaim", new Declaim(plugin));
    }
}
