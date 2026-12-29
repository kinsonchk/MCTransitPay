package me.ksmc.smartcardplugin.listener;

import me.ksmc.smartcardplugin.Main;
import me.ksmc.smartcardplugin.manager.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryHolder;

import java.sql.SQLException;

public class MenuListener implements Listener {

    @EventHandler
    public void onMenuClick(InventoryClickEvent e) throws SQLException {
        Player p = (Player) e.getWhoClicked();

        InventoryHolder holder = e.getClickedInventory().getHolder();

        if (holder instanceof Menu) {
            e.setCancelled(true);

            if (e.getCurrentItem() == null) {
                return;
            }

            Menu menu = (Menu) holder;
            menu.handleMenu(e);

        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        Main.removePlayerMenuUtility(e.getPlayer());
    }
}
