package me.colonelneon.plotProtection.Manager.GUI;

import me.colonelneon.plotProtection.Enums.PlayerAction;
import me.colonelneon.plotProtection.Listener.PlayerInteractionListener;
import me.colonelneon.plotProtection.Listener.PlotListener;
import me.colonelneon.plotProtection.Manager.Chat.ChatManager;
import me.colonelneon.plotProtection.Manager.Display.BlockDisplayManager;
import me.colonelneon.plotProtection.Manager.PlotManager;
import me.colonelneon.plotProtection.PlotData;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GUIListener implements Listener {

    private final GUIManager guiManager;
    private final ChatManager chatManager;
    private final PlotManager plotManager;
    private final BlockDisplayManager blockDisplayManager;

    public static final Set<UUID> settingPos1 = new HashSet<>();
    public static final Set<UUID> settingPos2 = new HashSet<>();

    private final Set<UUID> handledClose = new HashSet<>();

    public GUIListener(GUIManager guiManager,
                       BlockDisplayManager blockDisplayManager,
                       PlotManager plotManager,
                       PlotProtection plugin) {
        this.guiManager = guiManager;
        this.blockDisplayManager = blockDisplayManager;
        this.chatManager = plugin.getChatManager();
        this.plotManager = plotManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;

        Inventory top = e.getView().getTopInventory();
        InventoryHolder holder = top.getHolder();
        if (!(holder instanceof GUIManager.GuiHolder gh)) return;
        if (!gh.type().equals(GUIManager.GUI_CLAIM)) return;

        if (e.getClickedInventory() != top) return;

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String action = clicked.getItemMeta().getPersistentDataContainer()
                .get(guiManager.action_type, PersistentDataType.STRING);
        if (action == null) return;

        e.setCancelled(true);

        UUID uuid = player.getUniqueId();

        switch (action) {
            case GUIManager.ACTION_POS1 -> {
                chatManager.sendPosOneMessage(player);
                settingPos1.add(uuid);
                handledClose.add(uuid);
                player.closeInventory();
            }
            case GUIManager.ACTION_POS2 -> {
                chatManager.sendPosTwoMessage(player);
                settingPos2.add(uuid);
                handledClose.add(uuid);
                player.closeInventory();
            }
            case GUIManager.ACTION_CANCEL -> {
                chatManager.sendCancelClaimMessage(player);
                clearPlayerSettingMarker(player);
                blockDisplayManager.clear(player);
                handledClose.add(uuid);
                player.closeInventory();
            }
            case GUIManager.ACTION_CONFIRM -> {
                if (hasPos1(player) && hasPos2(player)) {
                    confirmClaimCreation(player);
                    clearPlayerSettingMarker(player);
                    blockDisplayManager.clear(player);
                    handledClose.add(uuid);
                    player.closeInventory();
                } else {
                    player.sendMessage("You must set both corners first.");
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player player)) return;

        InventoryHolder holder = e.getInventory().getHolder();
        if (!(holder instanceof GUIManager.GuiHolder gh)) return;
        if (!gh.type().equals(GUIManager.GUI_CLAIM)) return;

        UUID uuid = player.getUniqueId();

        if (!handledClose.remove(uuid)) {
            chatManager.sendCancelClaimMessage(player);
            clearPlayerSettingMarker(player);
            blockDisplayManager.clear(player);
        }
    }

    public static boolean hasPos1(Player player) {
        return PlayerInteractionListener.getPos1Map().containsKey(player);
    }

    public static boolean hasPos2(Player player) {
        return PlayerInteractionListener.getPos2Map().containsKey(player);
    }


    public static void clearPlayerSettingMarker(Player player) {
        UUID uuid = player.getUniqueId();
        settingPos1.remove(uuid);
        settingPos2.remove(uuid);
    }

    private void confirmClaimCreation(Player player) {

        if (!PlayerInteractionListener.getPos1Map().containsKey(player) ||
                !PlayerInteractionListener.getPos2Map().containsKey(player)) return;

        String worldName = PlayerInteractionListener.getPos1Map().get(player).getWorld().getName();
        if (worldName == null || worldName.isEmpty()) return;

        int pos1x = PlayerInteractionListener.getPos1Map().get(player).getBlockX();
        int pos1z = PlayerInteractionListener.getPos1Map().get(player).getBlockZ();
        int pos2x = PlayerInteractionListener.getPos2Map().get(player).getBlockX();
        int pos2z = PlayerInteractionListener.getPos2Map().get(player).getBlockZ();
        int xMin = Math.min(pos1x, pos2x);
        int xMax = Math.max(pos1x, pos2x);
        int zMin = Math.min(pos1z, pos2z);
        int zMax = Math.max(pos1z, pos2z);

        PlotData overlapping = PlotListener.getOverlappingPlot(worldName, xMin, xMax, zMin, zMax);

        if (overlapping != null) {
            PlotListener.handlePlayerNoPermission(PlayerAction.CREATE_CLAIM, player, overlapping, true);
            return;
        }
        chatManager.sendClaimCompleteMessage(player);
        plotManager.newPlot(pos1x, pos1z, pos2x, pos2z, player.getUniqueId(), worldName);


    }
}
