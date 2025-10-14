package me.colonelneon.plotProtection.Manager.Chat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class ChatManager {
    private Plugin plugin;
    private TextComponent prefix;
    private TextComponent message;

    public ChatManager(Plugin plugin) {
        this.plugin = plugin;
        this.prefix = Component.text(plugin.getConfig().getString("config.prefix"), NamedTextColor.RED);
    }

    public void sendCancelClaimMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.cancel_claim_creation"), NamedTextColor.WHITE);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendPosOneMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_position_one"), NamedTextColor.WHITE);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendPosTwoMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_position_two"), NamedTextColor.WHITE);
        recipient.sendMessage(prefix.append(message));
    }
}
