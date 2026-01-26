package me.colonelneon.plotProtection.Manager.Database;

import me.colonelneon.plotProtection.PlotData;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseManager {
    private final File dbFile;
    private Connection connection;

    public DatabaseManager(File dataFolder) {
        this.dbFile = new File(dataFolder, "plots.db");
    }

    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) return;
        String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
        connection = DriverManager.getConnection(url);
    }

    public Connection getConnection() {
        return connection;
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int executeUpdate(String sql, Object... params) throws SQLException {
        connect();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            return stmt.executeUpdate();
        }
    }

    public void upsertPlayer(UUID uuid, String username) throws SQLException {
        connect();

        String sql = """
        INSERT INTO players (uuid, username)
        VALUES (?, ?)
        ON CONFLICT(uuid) DO UPDATE SET username = excluded.username
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, username);
            stmt.executeUpdate();
        }
    }

    public List<PlotData> getAllPlots() throws SQLException {
        connect();

        String sql = "SELECT * FROM plots";
        List<PlotData> plots = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                plots.add(new PlotData(
                        rs.getInt("plot_id"),
                        rs.getString("world_name"),
                        rs.getInt("x_start"),
                        rs.getInt("z_start"),
                        rs.getInt("x_end"),
                        rs.getInt("z_end"),
                        UUID.fromString(rs.getString("owner_uuid"))
                ));
            }
        }
        return plots;
    }

    public PlotData getPlotAtLocation(String world, int x, int z) throws SQLException {
        connect();

        String sql = """
        SELECT * FROM plots
        WHERE world_name = ?
          AND ? BETWEEN min(x_start, x_end) AND max(x_start, x_end)
          AND ? BETWEEN min(z_start, z_end) AND max(z_start, z_end)
        LIMIT 1
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, world);
            stmt.setInt(2, x);
            stmt.setInt(3, z);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new PlotData(
                            rs.getInt("plot_id"),
                            rs.getString("world_name"),
                            rs.getInt("x_start"),
                            rs.getInt("z_start"),
                            rs.getInt("x_end"),
                            rs.getInt("z_end"),
                            UUID.fromString(rs.getString("owner_uuid"))
                    );
                }
            }
        }
        return null;
    }

    public PlotData getOverlappingPlot(String world, int xMin, int xMax, int zMin, int zMax) throws SQLException {
        connect();

        String sql = """
        SELECT * FROM plots
        WHERE world_name = ?
          AND ? <= x_end
          AND ? >= x_start
          AND ? <= z_end
          AND ? >= z_start
        LIMIT 1
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, world);
            stmt.setInt(2, xMin);
            stmt.setInt(3, xMax);
            stmt.setInt(4, zMin);
            stmt.setInt(5, zMax);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new PlotData(
                            rs.getInt("plot_id"),
                            rs.getString("world_name"),
                            rs.getInt("x_start"),
                            rs.getInt("z_start"),
                            rs.getInt("x_end"),
                            rs.getInt("z_end"),
                            UUID.fromString(rs.getString("owner_uuid"))
                    );
                }
            }
        }

        return null;
    }




}
