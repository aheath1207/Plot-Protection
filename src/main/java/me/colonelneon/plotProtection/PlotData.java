package me.colonelneon.plotProtection;

import java.util.UUID;

public class PlotData {
    private final int plotId;
    private final String worldName;
    private final int xStart, zStart;
    private final int xEnd, zEnd;
    private final UUID ownerUuid;

    public PlotData(int plotId, String worldName,
                    int xStart, int zStart,
                    int xEnd, int zEnd,
                    UUID ownerUuid) {
        this.plotId = plotId;
        this.worldName = worldName;
        this.xStart = xStart;
        this.zStart = zStart;
        this.xEnd = xEnd;
        this.zEnd = zEnd;
        this.ownerUuid = ownerUuid;
    }

    // getters ↓
    public int getPlotId() { return plotId; }
    public String getWorldName() { return worldName; }
    public int getXStart() { return xStart; }
    public int getZStart() { return zStart; }
    public int getXEnd() { return xEnd; }
    public int getZEnd() { return zEnd; }
    public UUID getOwnerUuid() { return ownerUuid; }
}

