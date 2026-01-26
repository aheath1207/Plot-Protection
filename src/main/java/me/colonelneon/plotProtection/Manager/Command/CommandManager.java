package me.colonelneon.plotProtection.Manager.Command;

import me.colonelneon.plotProtection.Commands.Claim;
import me.colonelneon.plotProtection.Commands.Declaim;
import me.colonelneon.plotProtection.Manager.GUI.GUIManager;
import me.colonelneon.plotProtection.PlotProtection;

public class CommandManager {
    PlotProtection plugin;
    GUIManager guiManager;
    public CommandManager(PlotProtection plotProtection) {
        plugin = plotProtection;
        guiManager = new GUIManager(plugin);
    }

    public void initialise() {
        plugin.registerCommand("claim", new Claim(plugin, guiManager));
        plugin.registerCommand("declaim", new Declaim(plugin));
    }
}
