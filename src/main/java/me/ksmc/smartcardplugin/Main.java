package me.ksmc.smartcardplugin;

import me.ksmc.smartcardplugin.command.SmartcardCommand;
import me.ksmc.smartcardplugin.database.FareMediaDatabase;
import me.ksmc.smartcardplugin.dependency.VaultAPI;
import me.ksmc.smartcardplugin.listener.MenuListener;
import me.ksmc.smartcardplugin.listener.SignInteractListener;
import me.ksmc.smartcardplugin.manager.menu.Menu;
import me.ksmc.smartcardplugin.manager.menu.PlayerMenuUtility;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.HashMap;

public final class Main extends JavaPlugin {
    // Allows passing the plugin instance to other classes
    private static Main plugin;

    // For the ticket machine menu system
    private static final HashMap<Player, PlayerMenuUtility> playerMenuUtilityMap = new HashMap<>();


    @Override
    public void onEnable() {
        plugin = this;

        // Plugin startup logic

        // Copies the config.yml file (if not already exists in the server plugin directory)
        saveDefaultConfig();

        // Creates the folder for storing plugin files (if not already created)
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        // Copies the sample fare chart CSV files in fare_charts directory to the server plugin directory
        saveResource("fare_charts/mtr_sample.csv", false);
        saveResource("fare_charts/mtr_lrt_sample.csv", false);

        try {
            FareMediaDatabase.initializeDatabase();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        VaultAPI.initializeVault();


        getServer().getPluginManager().registerEvents(new SignInteractListener(), this);
        getServer().getPluginManager().registerEvents(new MenuListener(), this);

        getCommand("smartcard").setExecutor(new SmartcardCommand());

        getServer().getConsoleSender().sendMessage("[Smartcard] Plugin has been enabled!");
    }

    public static Main getPlugin() {
        return plugin;
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic

        FareMediaDatabase.disableDatabase();

        getServer().getConsoleSender().sendMessage("[Smartcard] Plugin has been disabled!");
    }


    public static PlayerMenuUtility getPlayerMenuUtility(Player p) {
        PlayerMenuUtility playerMenuUtility;

        if (playerMenuUtilityMap.containsKey(p)) {
            return playerMenuUtilityMap.get(p);
        } else {
            playerMenuUtility = new PlayerMenuUtility(p);
            playerMenuUtilityMap.put(p, playerMenuUtility);

            return playerMenuUtility;
        }
    }

    public static void removePlayerMenuUtility(Player p) {
        playerMenuUtilityMap.remove(p);
    }

}
