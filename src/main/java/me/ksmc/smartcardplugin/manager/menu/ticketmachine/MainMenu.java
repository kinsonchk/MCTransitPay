package me.ksmc.smartcardplugin.manager.menu.ticketmachine;

import me.ksmc.smartcardplugin.manager.EconomyManager;
import me.ksmc.smartcardplugin.manager.ItemManager;
import me.ksmc.smartcardplugin.manager.menu.Menu;
import me.ksmc.smartcardplugin.manager.menu.PlayerMenuUtility;
import me.ksmc.smartcardplugin.util.ItemUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainMenu extends Menu {

    private final String agencyID;
    private final String currentStation;

    public MainMenu(PlayerMenuUtility playerMenuUtility, String agencyID, String currentStation) {
        super(playerMenuUtility);

        this.agencyID = agencyID;
        this.currentStation = currentStation;
    }

    @Override
    public String getMenuName() {
        return "Main Menu - " + ItemUtils.getCompanyName(agencyID);
    }

    @Override
    public int getSlots() {
        return 9;
    }

    @Override
    public void handleMenu(InventoryClickEvent e) throws SQLException {
        switch (e.getCurrentItem().getType()) {
            // Buy single-journey ticket
            case PAPER:
                break;

            // Buy transit pass
            case BOOK:
                break;

            // Buy smartcard
            case NAME_TAG:
                if (!(e.getWhoClicked() instanceof Player player)) {
                    return;
                }
                double cardCost = Double.parseDouble(ItemUtils.getSmartcardPurchaseCost(agencyID));
                if (EconomyManager.deductPlayerBalance(player, cardCost)) {
                    player.sendMessage(ChatColor.GOLD + "$" + cardCost + ChatColor.GREEN + " has been deducted from your player balance.");
                    player.sendMessage(ItemManager.issueSmartcard(player, agencyID, ItemUtils.getCardExpiryFromLastUseDefaultValue(agencyID)));
                } else {
                    player.sendMessage(ChatColor.RED + "Error: You do not have enough money to buy the card.");
                }

                player.closeInventory();
                break;

            case EMERALD:
                break;

            // Fare enquiry
            case COMPASS:
                if (!(e.getWhoClicked() instanceof Player player)) {
                    return;
                }
                ItemStack itemHoldingInHand = e.getCursor();
                ItemStack itemInSelectedHotbarSlot = player.getInventory().getItemInMainHand();

                ItemStack targetItem;
                if (itemHoldingInHand != null && itemHoldingInHand.getType() != Material.AIR) {
                    targetItem = itemHoldingInHand;  // Player is holding an item on their cursor
                } else {
                    targetItem = itemInSelectedHotbarSlot;  // Fall back to the item in their selected hotbar slot
                }

                player.sendMessage(ItemUtils.fareEnquiry(targetItem));
                player.closeInventory();
                break;

            // Buy exit-only ticket
            case BARRIER:
                if (!(e.getWhoClicked() instanceof Player player)) {
                    return;
                }
                double exitOnlyTicketCost = Double.parseDouble(ItemUtils.getExitOnlyTicketPurchaseCost(agencyID));
                if (EconomyManager.deductPlayerBalance(player, exitOnlyTicketCost)) {
                    player.sendMessage(ChatColor.GOLD + "$" + exitOnlyTicketCost + ChatColor.GREEN + " has been deducted from your player balance.");
                    player.sendMessage(ItemManager.issueExitOnlyTicket(player, agencyID));
                } else {
                    player.sendMessage(ChatColor.RED + "Error: You do not have enough money to get the exit-only ticket.");
                }

                player.closeInventory();
                break;

        }

    }

    @Override
    public void setMenuItems() {

        if (ItemUtils.ticketsEnabled(agencyID)) {
            ItemStack buyTicket = new ItemStack(Material.PAPER);
            ItemMeta buyTicketMeta = buyTicket.getItemMeta();
            buyTicketMeta.setDisplayName(ChatColor.YELLOW + "Buy Ticket");
            List<String> buyTicketLore = new ArrayList<>();
            buyTicketLore.add(ChatColor.GREEN + "Click here to buy a single-journey ticket.");
            buyTicketMeta.setLore(buyTicketLore);
            buyTicket.setItemMeta(buyTicketMeta);
            inventory.setItem(1, buyTicket);
        }

        if (ItemUtils.passesEnabled(agencyID)) {
            ItemStack buyPass = new ItemStack(Material.BOOK);
            ItemMeta buyPassMeta = buyPass.getItemMeta();
            buyPassMeta.setDisplayName(ChatColor.YELLOW + "Buy a Pass");
            List<String> buyPassLore = new ArrayList<>();
            buyPassLore.add(ChatColor.GREEN + "Click here to buy a transit pass.");
            buyPassMeta.setLore(buyPassLore);
            buyPass.setItemMeta(buyPassMeta);
            inventory.setItem(2, buyPass);
        }

        if (ItemUtils.smartcardEnabled(agencyID)) {
            ItemStack buyCard = new ItemStack(Material.NAME_TAG);
            ItemMeta buyCardMeta = buyCard.getItemMeta();
            buyCardMeta.setDisplayName(ChatColor.YELLOW + "Buy " + ItemUtils.getSmartcardBrandName(agencyID));
            List<String> buyCardLore = new ArrayList<>();
            buyCardLore.add(ChatColor.GREEN + "Click here to buy a smartcard.");
            buyCardLore.add(ChatColor.GREEN + "Non-refundable cost: " + ChatColor.GOLD + "$" + ItemUtils.getSmartcardPurchaseCost(agencyID));
            buyCardMeta.setLore(buyCardLore);
            buyCard.setItemMeta(buyCardMeta);
            inventory.setItem(3, buyCard);

            ItemStack cardAddValue = new ItemStack(Material.EMERALD);
            ItemMeta cardAddValueMeta = cardAddValue.getItemMeta();
            cardAddValueMeta.setDisplayName(ChatColor.YELLOW + "Smartcard Add-Value");
            List<String> cardAddValueLore = new ArrayList<>();
            cardAddValueLore.add(ChatColor.GREEN + "Click here to top up your card.");
            cardAddValueMeta.setLore(cardAddValueLore);
            cardAddValue.setItemMeta(cardAddValueMeta);
            inventory.setItem(5, cardAddValue);
        }

        ItemStack fareEnquiry = new ItemStack(Material.COMPASS);
        ItemMeta fareEnquiryMeta = fareEnquiry.getItemMeta();
        fareEnquiryMeta.setDisplayName(ChatColor.YELLOW + "Fare Enquiry");
        List<String> fareEnquiryLore = new ArrayList<>();
        fareEnquiryLore.add(ChatColor.GREEN + "Check card/ticket/pass information.");
        fareEnquiryLore.add(ChatColor.BLUE + "Click here while holding the fare medium that");
        fareEnquiryLore.add(ChatColor.BLUE + "you want to check for. Otherwise, the item in the");
        fareEnquiryLore.add(ChatColor.BLUE + "selected slot on your inventory hotbar will be used.");
        fareEnquiryMeta.setLore(fareEnquiryLore);
        fareEnquiry.setItemMeta(fareEnquiryMeta);
        inventory.setItem(6, fareEnquiry);

        if (ItemUtils.exitOnlyTicketsEnabled(agencyID)) {
            ItemStack getExitOnlyTicket = new ItemStack(Material.BARRIER);
            ItemMeta getExitOnlyTicketMeta = getExitOnlyTicket.getItemMeta();
            getExitOnlyTicketMeta.setDisplayName(ChatColor.YELLOW + "Stuck in Paid Area");
            List<String> getExitOnlyTicketLore = new ArrayList<>();
            getExitOnlyTicketLore.add(ChatColor.GREEN + "Get an exit-only ticket.");
            getExitOnlyTicketLore.add(ChatColor.GREEN + "Cost: " + ChatColor.GOLD + "$" + ItemUtils.getExitOnlyTicketPurchaseCost(agencyID));
            getExitOnlyTicketMeta.setLore(getExitOnlyTicketLore);
            getExitOnlyTicket.setItemMeta(getExitOnlyTicketMeta);
            inventory.setItem(7, getExitOnlyTicket);
        }

    }
}
