package me.colonelneon.plotProtection.Listener;

import me.colonelneon.plotProtection.Enums.PlayerAction;
import me.colonelneon.plotProtection.Manager.Chat.ChatManager;
import me.colonelneon.plotProtection.Manager.Database.DatabaseManager;
import me.colonelneon.plotProtection.Manager.Display.BlockDisplayManager;
import me.colonelneon.plotProtection.PlotData;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.SQLException;

public class PlotListener implements Listener {
    private static DatabaseManager databaseManager;
    private static ChatManager chatManager;
    private static BlockDisplayManager blockDisplayManager;
    private static PlotProtection plugin;

    public PlotListener(DatabaseManager databaseManager, ChatManager chatManager, BlockDisplayManager blockDisplayManager, PlotProtection plotProtection) {
        PlotListener.databaseManager = databaseManager;
        PlotListener.chatManager = chatManager;
        PlotListener.blockDisplayManager = blockDisplayManager;
        plugin = plotProtection;
    }

    @EventHandler
    public void onBlockBreakEvent(BlockBreakEvent e) throws SQLException {
        PlotData plotData = null;
        if (isBlockProtected(e.getBlock().getLocation())) {
            try {
                plotData = databaseManager.getPlotAtLocation(
                        e.getBlock().getWorld().getName(),
                        e.getBlock().getX(),
                        e.getBlock().getZ()
                );
            } catch (SQLException exception) {
                exception.printStackTrace();
            }
            if (plotData != null && !plotData.getOwnerUuid().equals(e.getPlayer().getUniqueId())) {
                handlePlayerNoPermission(PlayerAction.BLOCK_BREAK, e.getPlayer(), plotData);
                e.setCancelled(true);
            }
        }
    }

    public static boolean isBlockProtected(Location location) {

        try {
            PlotData plot = databaseManager.getPlotAtLocation(
                    location.getWorld().getName(),
                    location.getBlockX(),
                    location.getBlockZ()
            );
            return plot != null;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void handlePlayerNoPermission(PlayerAction playerAction, Player player, PlotData plotData) {
        World world = Bukkit.getWorld(plotData.getWorldName());
        Location pos1 = new Location(world, plotData.getXStart(), player.getY(), plotData.getZStart());
        Location pos2 = new Location(world, plotData.getXEnd(), player.getY(), plotData.getZEnd());
        blockDisplayManager.showRectangleBorder(player, pos1, pos2, Material.RED_STAINED_GLASS);
        startNoPermissionBorderHideTimer(player);

//        sendNoPermissionMessage(playerAction, player);
    }
    public static void handlePlayerNoPermission(PlayerAction playerAction, Player player, PlotData plotData, boolean isOverlappingClaim) {
        World world = Bukkit.getWorld(plotData.getWorldName());
        Location pos1 = new Location(world, plotData.getXStart(), player.getY(), plotData.getZStart());
        Location pos2 = new Location(world, plotData.getXEnd(), player.getY(), plotData.getZEnd());
        blockDisplayManager.showRectangleBorder(player, pos1, pos2, Material.GRAY_STAINED_GLASS);
        startNoPermissionBorderHideTimer(player, 10);
        sendNoPermissionMessage(playerAction, player);
    }
    private static void startNoPermissionBorderHideTimer(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                blockDisplayManager.clear(player);
            }
        }.runTaskLater(plugin, 300);

    }
    private static void startNoPermissionBorderHideTimer(Player player, int duration) {
        duration = duration * 20;
        new BukkitRunnable() {
            @Override
            public void run() {
                blockDisplayManager.clear(player);
            }
        }.runTaskLater(plugin, duration);

    }


    public static PlotData getOverlappingPlot(String worldName, int xMin, int xMax, int zMin, int zMax) {
        try {
            return databaseManager.getOverlappingPlot(worldName, xMin, xMax, zMin, zMax);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }


    private static void sendNoPermissionMessage(PlayerAction playerAction, Player player) {
        switch (playerAction) {
            case BLOCK_BREAK -> {
                chatManager.sendCannotBreakMessage(player);
            }
            case BLOCK_INTERACT -> {
                chatManager.sendCannotInteractMessage(player);
            }
            case CREATE_CLAIM -> {
                chatManager.sendClaimNoCreatePermissionMessage(player);
            }


            case null, default-> {
                System.out.println("guh");
            }
        }
    }

}
