package me.ksmc.smartcardplugin.manager.menu;

import me.ksmc.smartcardplugin.Main;
import me.ksmc.smartcardplugin.database.FareMediaDatabase;
import me.ksmc.smartcardplugin.manager.menu.ticketmachine.MainMenu;
import me.ksmc.smartcardplugin.util.ItemUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.sql.SQLException;

public class MenuManager {

    public static String openMenu(Player player, String agencyID, String currentStation) throws SQLException {
        if (!FareMediaDatabase.getFareMediaDatabase().agencyExists(agencyID)) {
            return ChatColor.RED + "Error: Agency not found.";
        }

        new MainMenu(Main.getPlayerMenuUtility(player), agencyID, currentStation).open();

        return ChatColor.GREEN + "Opened the ticket machine menu for " + ItemUtils.getCompanyName(agencyID) + ".";
    }

}
