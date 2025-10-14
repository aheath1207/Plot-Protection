package me.colonelneon.plotProtection.Manager.GUI;

import io.papermc.paper.persistence.PersistentDataContainerView;
import me.colonelneon.plotProtection.Manager.Chat.ChatManager;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public class GUIListener implements Listener {
    private int itemSlot;
    private ItemStack item;
    private Set<ItemFlag> itemFlags;
    private GUIManager guiManager;
    private boolean isHandledClose;
    private ChatManager chatManager;

    public GUIListener(GUIManager guiManager, PlotProtection plugin) {
        this.guiManager = guiManager;
        this.isHandledClose = false;
        this.chatManager = plugin.getChatManager();
    }

    @EventHandler
    public void onPlayerInteractGUI(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        if (e.getClickedInventory().getHolder() instanceof GUIManager && e.getInventory().getItem(e.getSlot()) != null) {
            PersistentDataContainerView dataContainer = Objects.requireNonNull(e.getClickedInventory().getItem(e.getSlot()).getPersistentDataContainer());
            switch (dataContainer.get(guiManager.action_type, PersistentDataType.STRING)) {
                case "pos1Button": {
                    chatManager.sendPosOneMessage(player);
                    isHandledClose = true;
                    break;
                }
                case "pos2Button": {
                    chatManager.sendPosTwoMessage(player);
                    isHandledClose = true;
                    break;
                }
                case "cancelButton": {
                    chatManager.sendCancelClaimMessage(player);
                    isHandledClose = true;
                    break;
                }

            }
            e.setCancelled(true);
            e.getClickedInventory().close();
            isHandledClose = false;
        }
    }

    @EventHandler
    public void onPlayerCloseInventory(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof GUIManager && !isHandledClose) {
            chatManager.sendCancelClaimMessage((Player) e.getPlayer());
        }
    }
}
