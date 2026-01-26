package me.colonelneon.plotProtection.Commands;


import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.colonelneon.plotProtection.Manager.GUI.GUIManager;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.entity.Player;

public class Claim implements BasicCommand {
    private final PlotProtection plugin;
    Player commandSender;
    private final GUIManager guiManager;

    public Claim(PlotProtection plotProtection, GUIManager guiManager) {
        this.plugin = plotProtection;
        this.guiManager = guiManager;
    }


    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player)) {
            source.getExecutor().sendMessage("Only players can create new claims.");
            return;
        }else {
            commandSender = (Player) source.getExecutor();
        }
        commandSender.openInventory(guiManager.createClaimGUI(commandSender));



    }
}
