package me.colonelneon.plotProtection.Manager;

import me.colonelneon.plotProtection.Manager.Database.DatabaseManager;
import me.colonelneon.plotProtection.PlotData;
import org.bukkit.Location;

import java.sql.SQLException;
import java.util.UUID;

public class PlotManager {
    private final DatabaseManager databaseManager;

    public PlotManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void newPlot(Integer pos1x, Integer pos1z, Integer pos2x, Integer pos2z, UUID plotOwner, String plotWorldName) {
        int xMin = Math.min(pos1x, pos2x);
        int xMax = Math.max(pos1x, pos2x);
        int zMin = Math.min(pos1z, pos2z);
        int zMax = Math.max(pos1z, pos2z);

        String sql = """
        INSERT INTO plots (world_name, x_start, z_start, x_end, z_end, owner_uuid)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

        try {
            databaseManager.executeUpdate(
                    sql,
                    plotWorldName,
                    xMin, zMin,
                    xMax, zMax,
                    plotOwner.toString()
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isBlockProtected(Location location) {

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

    public PlotData getOverlappingPlot(String worldName, int pos1x, int pos1z, int pos2x, int pos2z) {
        int xMin = Math.min(pos1x, pos2x);
        int xMax = Math.max(pos1x, pos2x);
        int zMin = Math.min(pos1z, pos2z);
        int zMax = Math.max(pos1z, pos2z);

        try {
            return databaseManager.getOverlappingPlot(worldName, xMin, xMax, zMin, zMax);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}