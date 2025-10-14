package me.colonelneon.plotProtection;

import me.colonelneon.plotProtection.Commands.Claim;
import me.colonelneon.plotProtection.Manager.Chat.ChatManager;
import me.colonelneon.plotProtection.Manager.Command.CommandManager;
import me.colonelneon.plotProtection.Manager.Database.DatabaseManager;
import me.colonelneon.plotProtection.Manager.GUI.GUIListener;
import me.colonelneon.plotProtection.Manager.GUI.GUIManager;
import me.colonelneon.plotProtection.Manager.PlotManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStream;

public final class PlotProtection extends JavaPlugin {
    private DatabaseManager databaseManager;
    private PlotManager plotManager;
    private CommandManager commandManager;
    private GUIManager guiManager;
    private ChatManager chatManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        databaseManager = new DatabaseManager(getDataFolder());
        plotManager = new PlotManager(databaseManager);
        commandManager = new CommandManager(this);
        guiManager = new GUIManager(this);
        chatManager = new ChatManager(this);
        try {
            databaseManager.connect();
            setupTables();
            getLogger().info("Database connected successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            getLogger().severe("Failed to connect to database.");
        }
        getServer().getPluginManager().registerEvents(new GUIListener(guiManager, this), this);
        commandManager.initialise();

    }

    private void setupTables() throws Exception {
        try (var conn = databaseManager.getConnection();
             var stmt = conn.createStatement()) {
            // Read SQL from your resources (schema.sql)
            InputStream sqlStream = getResource("plot_data.sql");
            String sql = new String(sqlStream.readAllBytes());
            stmt.executeUpdate(sql);
        }
    }

    @Override
    public void onDisable() {
        databaseManager.disconnect();
        plotManager.cleanup();
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    public ChatManager getChatManager() {
        return chatManager;
    }
    public void disablePlugin() {
        this.getServer().getPluginManager().disablePlugin(this);
    }

}
