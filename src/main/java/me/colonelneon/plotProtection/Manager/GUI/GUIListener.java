package me.colonelneon.plotProtection.Manager.GUI;

import io.papermc.paper.persistence.PersistentDataContainerView;
import me.colonelneon.plotProtection.Listener.PlayerInteractionListener;
import me.colonelneon.plotProtection.Manager.Chat.ChatManager;
import me.colonelneon.plotProtection.Manager.Display.BlockDisplayManager;
import me.colonelneon.plotProtection.Manager.PlotManager;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class GUIListener implements Listener {
    private final GUIManager guiManager;
    private final ChatManager chatManager;
    private final PlotManager plotManager;
    private final BlockDisplayManager blockDisplayManager;
    private int itemSlot;
    private ItemStack item;
    private Set<ItemFlag> itemFlags;
    public static List<Player> settingPos1 = new ArrayList<>();
    public static List<Player> settingPos2 = new ArrayList<>();
    private boolean isHandledClose;

    public GUIListener(GUIManager guiManager, BlockDisplayManager blockDisplayManager, PlotManager plotManager, PlotProtection plugin) {
        this.guiManager = guiManager;
        this.blockDisplayManager = blockDisplayManager;
        this.chatManager = plugin.getChatManager();
        this.plotManager = plotManager;
        this.isHandledClose = false;
    }

    @EventHandler
    public void onPlayerInteractGUI(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        if (e.getClickedInventory().getHolder() instanceof GUIManager && e.getInventory().getItem(e.getSlot()) != null) {
            PersistentDataContainerView dataContainer = Objects.requireNonNull(e.getClickedInventory().getItem(e.getSlot()).getPersistentDataContainer());
            switch (dataContainer.get(guiManager.action_type, PersistentDataType.STRING)) {
                case "pos1Button": {
                    chatManager.sendPosOneMessage(player);
                    settingPos1.add(player);
                    isHandledClose = true;
                    break;
                }
                case "pos2Button": {
                    chatManager.sendPosTwoMessage(player);
                    settingPos2.add(player);
                    isHandledClose = true;
                    break;
                }
                case "cancelButton": {
                    chatManager.sendCancelClaimMessage(player);
                    clearPlayerSettingMarker(player);
                    isHandledClose = true;
                    break;
                }
                case "confirmButton": {
                    isHandledClose = true;
                    confirmClaimCreation(player);
                    clearPlayerSettingMarker(player);
                    chatManager.sendClaimConfirmMessage(player);
                    blockDisplayManager.clear(player);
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

    public static boolean isPlayerSettingPos1(Player player) {
        return settingPos1.contains(player);
    }
    public static boolean isPlayerSettingPos2(Player player) {
        return settingPos2.contains(player);
    }

    public static void clearPlayerSettingMarker(Player player) {
        if (settingPos1.contains(player)) settingPos1.remove(player);
        if (settingPos2.contains(player)) settingPos2.remove(player);
    }

    private void confirmClaimCreation(Player player) {
        boolean isValidClaim = true;
        String worldName;
        if (!PlayerInteractionListener.getPos1Map().get(player).getWorld().getName().isEmpty()) {
            worldName = PlayerInteractionListener.getPos1Map().get(player).getWorld().getName();
        }
        else {
            isValidClaim = false;
            worldName = "";
        }
        int pos1x = PlayerInteractionListener.getPos1Map().get(player).getBlockX();
        int pos1z = PlayerInteractionListener.getPos1Map().get(player).getBlockZ();
        int pos2x = PlayerInteractionListener.getPos2Map().get(player).getBlockX();
        int pos2z = PlayerInteractionListener.getPos2Map().get(player).getBlockZ();
        UUID plotOwnerUUID = player.getUniqueId();
        if (isValidClaim) plotManager.newPlot(pos1x, pos1z, pos2x, pos2z, plotOwnerUUID, worldName);


    }
}
