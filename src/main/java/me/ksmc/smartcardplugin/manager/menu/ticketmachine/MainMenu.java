package me.ksmc.smartcardplugin.manager.menu.ticketmachine;

import me.ksmc.smartcardplugin.manager.menu.Menu;
import me.ksmc.smartcardplugin.manager.menu.PlayerMenuUtility;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MainMenu extends Menu {

    public MainMenu(PlayerMenuUtility playerMenuUtility) {
        super(playerMenuUtility);
    }

    @Override
    public String getMenuName() {
        return "Main Menu";
    }

    @Override
    public int getSlots() {
        return 27;
    }

    @Override
    public void handleMenu(InventoryClickEvent e) {

    }

    @Override
    public void setMenuItems() {

    }
}
