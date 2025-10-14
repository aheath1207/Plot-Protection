package me.colonelneon.plotProtection.Manager;

import me.colonelneon.plotProtection.Manager.Database.DatabaseManager;
import me.colonelneon.plotProtection.PlotProtection;
import org.bukkit.Location;

public class PlotManager {
    DatabaseManager databaseManager;

    public PlotManager(DatabaseManager dbManager) {
        databaseManager = dbManager;
    }

    public void newPlot(Location pos1, Location pos2) {

    }

    public Boolean isBlockProtected(Location blockLocation) {
        return true;
    }


    public void initialise() {}
    public void cleanup() {}
}

