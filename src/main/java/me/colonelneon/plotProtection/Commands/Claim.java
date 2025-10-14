package me.colonelneon.plotProtection.Commands;


import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.colonelneon.plotProtection.Manager.GUI.GUIManager;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.entity.Player;

public class Claim implements BasicCommand {
    PlotProtection plugin;
    Player commandSender;

    public Claim(PlotProtection plotProtection) {
        this.plugin = plotProtection;
    }


    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player)) {
            source.getExecutor().sendMessage("Only players can create new claims.");
            return;
        }else {
            commandSender = (Player) source.getExecutor();
        }

        commandSender.openInventory(new GUIManager(plugin).getClaimGUI());


    }
}
