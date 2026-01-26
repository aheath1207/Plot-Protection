package me.colonelneon.plotProtection.Manager.Chat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class ChatManager {
    private final Plugin plugin;
    private final TextComponent prefix;
    private TextComponent message;

    public ChatManager(Plugin plugin) {
        this.plugin = plugin;
        this.prefix = Component.text(plugin.getConfig().getString("config.prefix"), NamedTextColor.RED);
    }

    public void sendClaimCompleteMessage(Player recipient) {
        this.message = Component.text("Claim confirmed.", NamedTextColor.GREEN);
        recipient.sendMessage(prefix.append(message));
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
    public void sendClaimConfirmMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_confirm"), NamedTextColor.WHITE);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendCannotBreakMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_no_break_permission"), NamedTextColor.GRAY);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendCannotInteractMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_no_interact_block_permission"), NamedTextColor.GRAY);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendDefaultClaimedBlockMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_default_no_permission"), NamedTextColor.GRAY);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendClaimNoCreatePermissionMessage(Player recipient) {
        this.message = Component.text(plugin.getConfig().getString("messages.claim_no_create_permission"), NamedTextColor.RED);
        recipient.sendMessage(prefix.append(message));
    }
    public void sendDebugMessage(Integer num) {
        Bukkit.getLogger().info("Debug triggered -> " + num);
    }
}
