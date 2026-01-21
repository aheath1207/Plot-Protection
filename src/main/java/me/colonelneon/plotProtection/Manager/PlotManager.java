package me.colonelneon.plotProtection.Manager;

import me.colonelneon.plotProtection.Manager.Database.DatabaseManager;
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
                    pos1x, pos1z,
                    pos2x, pos2z,
                    plotOwner.toString()
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Boolean isBlockProtected(Location blockLocation) {
        return true;
    }
}