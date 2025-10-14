package me.colonelneon.plotProtection.Manager.Database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
}
