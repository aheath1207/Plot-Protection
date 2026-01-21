package me.colonelneon.plotProtection.Listener;

import me.colonelneon.plotProtection.Manager.Chat.ChatManager;
import me.colonelneon.plotProtection.Manager.Database.DatabaseManager;
import me.colonelneon.plotProtection.Manager.Display.BlockDisplayManager;
import me.colonelneon.plotProtection.Manager.GUI.GUIListener;
import me.colonelneon.plotProtection.Manager.GUI.GUIManager;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;


public class PlayerInteractionListener implements Listener {
    private static Map<Player, Location> pos1 = new HashMap<>();
    private static Map<Player, Location> pos2 = new HashMap<>();
    private final PlotProtection plugin;
    private final BlockDisplayManager blockDisplayManager;
    private final ChatManager chatManager;
    private final DatabaseManager databaseManager;

    public PlayerInteractionListener(BlockDisplayManager blockDisplayManager, ChatManager chatManager, DatabaseManager databaseManager, PlotProtection plugin) {
        this.plugin = plugin;
        this.blockDisplayManager = blockDisplayManager;
        this.chatManager = chatManager;
        this.databaseManager = databaseManager;
    }

    @EventHandler
    public void onPlayerInteractEvent(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) e.setCancelled(true);

        if (GUIListener.isPlayerSettingPos1(e.getPlayer())) {
            pos1.put(e.getPlayer(), e.getClickedBlock().getLocation());
            GUIListener.clearPlayerSettingMarker(e.getPlayer());
            Bukkit.getLogger().info(e.getClickedBlock().getLocation().toString());
        }
        else if (GUIListener.isPlayerSettingPos2(e.getPlayer())) {
            pos2.put(e.getPlayer(), e.getClickedBlock().getLocation());
            GUIListener.clearPlayerSettingMarker(e.getPlayer());
            Bukkit.getLogger().info(e.getClickedBlock().getLocation().toString());
        }
        else {return;}

        if (pos1.containsKey(e.getPlayer()) && pos2.containsKey(e.getPlayer())) {
            blockDisplayManager.showRectangleBorder(e.getPlayer(), pos1.get(e.getPlayer()), pos2.get(e.getPlayer()), Material.SEA_LANTERN);
            chatManager.sendClaimConfirmMessage(e.getPlayer());
        }
        else if (pos1.containsKey(e.getPlayer()) || pos2.containsKey(e.getPlayer())){
            e.getPlayer().openInventory(new GUIManager(plugin).getClaimGUI());
        }

    }
    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent e) {
        blockDisplayManager.hideAllFrom(e.getPlayer());
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                databaseManager.upsertPlayer(
                        e.getPlayer().getUniqueId(),
                        e.getPlayer().getName()
                );
            } catch (SQLException exception) {
                exception.printStackTrace();
            }
        });
    }
    @EventHandler
    public void onPlayerLeaveEvent(PlayerQuitEvent e) {
        clearPosHashMaps(e.getPlayer());
        blockDisplayManager.clear(e.getPlayer());
        GUIListener.clearPlayerSettingMarker(e.getPlayer());
    }

    public static Map<Player, Location> getPos1Map() {
        return pos1;
    }
    public static Map<Player, Location> getPos2Map() {
        return pos2;
    }
    public static void clearPosHashMaps(Player player) {
        pos1.remove(player);
        pos2.remove(player);
    }

}
