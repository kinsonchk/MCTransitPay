package me.ksmc.smartcardplugin.manager.device;

import me.ksmc.smartcardplugin.database.FareMediaDatabase;
import me.ksmc.smartcardplugin.manager.EconomyManager;
import me.ksmc.smartcardplugin.manager.ItemManager;
import me.ksmc.smartcardplugin.manager.device.type.GateManager;
import me.ksmc.smartcardplugin.util.DeviceUtils;
import me.ksmc.smartcardplugin.util.ItemUtils;
import me.ksmc.smartcardplugin.util.MoneyOperations;
import me.ksmc.smartcardplugin.util.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;

public class EntryDeviceManager {

    public static String activateDevice(String deviceType, Sign deviceSign, Player activeUser, ItemStack fareMedium, String specifiedAgencyId, String specifiedStationCode) throws SQLException {

        GateManager gateManager = new GateManager();
        boolean isGate = deviceType.equalsIgnoreCase("gate");

        // TODO
        if (deviceType.equalsIgnoreCase("terminal")) {

        }

        if (isGate && gateManager.gateCurrentlyInUse(deviceSign)) {
            DeviceUtils.playErrorSound(activeUser);
            return ChatColor.RED + "Error: This gate is currently in use.";
        }

        if (fareMedium.getType() == Material.NAME_TAG) {  // smartcard
            String cardID = StringUtils.getCardIdFromLore(fareMedium);
            String agencyIdOnCard = FareMediaDatabase.getFareMediaDatabase().getAgencyIdOnCard(cardID);

            if (ItemUtils.cardExpired(cardID)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This smart card has already expired. Please use another card.";
            }

            if (!ItemUtils.cardCanBeUsedWithSpecifiedAgency(agencyIdOnCard, specifiedAgencyId)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This card cannot be used with the specified agency.";
            }

            String cardBalanceRaw = ItemManager.getSmartcardBalance(cardID);
            if (cardBalanceRaw == null) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: Database error.";
            }
            double cardCurrentBalance = Double.parseDouble(cardBalanceRaw);
            if (cardCurrentBalance <= 0) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: The smartcard's balance is too low. Please add value to use it.";
            }

            double penaltyFare = 0;

            if (FareMediaDatabase.getFareMediaDatabase().hasEntryRecord(cardID)) {
                String agencyIdOnCardEntryRecord = StringUtils.getAgencyIdOnCardEntryRecord(cardID);
                if (!agencyIdOnCardEntryRecord.equals(specifiedAgencyId)) {
                    DeviceUtils.playErrorSound(activeUser);
                    return ChatColor.RED + "Error: This card has been used to activate an entry device of another agency. You must use it to activate a device of that same agency to use the card again, or have an admin reset the card's entry record.";
                }

                double accumulatedPenaltyFare = Double.parseDouble(StringUtils.getPenaltyFareOnCardEntryRecord(cardID));

                // Record the surcharge/penalty fee from card for already having an entry record, and add it to the total fare upon exiting
                // the penalty fare will accumulate, per activation, until the card is interacted with an exit device, in which the total fare will be deducted, and the entry record will be cleared
                // NOTE: it uses the agencyID ON THE CARD'S ENTRY RECORD, NOT the agencyID that issued the card, NOR the agencyID specified on the entry device sign
                double cardPenaltyFee = ItemUtils.getCardPenaltyFee(agencyIdOnCardEntryRecord);
                if (!StringUtils.validMoneyString(String.valueOf(cardPenaltyFee))) {
                    DeviceUtils.playErrorSound(activeUser);
                    return ChatColor.RED + "Error: The penalty fee amount input is invalid.";
                }

                //double cardNewBalance = cardCurrentBalance - cardPenaltyFee - accumulatedPenaltyFare;
                double cardNewBalance = MoneyOperations.subtractMoney(cardCurrentBalance, MoneyOperations.addMoney(cardPenaltyFee, accumulatedPenaltyFare));
                if (cardNewBalance <= 0) {
                    DeviceUtils.playErrorSound(activeUser);
                    return ChatColor.RED + "Error: There has been an outstanding penalty fee accumulated but not yet deducted from this card, and if it is used again, its balance will become negative. You are advised to pay all the accumulated penalty fee by activating an exit device, or have an admin reset the card's entry record.";
                }

                accumulatedPenaltyFare += cardPenaltyFee;
                penaltyFare = accumulatedPenaltyFare;

                activeUser.sendMessage(ChatColor.GOLD + "$" + cardPenaltyFee + ChatColor.GREEN + " penalty fee will be added to the fare.");
            }

            FareMediaDatabase.getFareMediaDatabase().createEntryRecord(cardID, specifiedAgencyId, specifiedStationCode, String.valueOf(penaltyFare));

            FareMediaDatabase.getFareMediaDatabase().updateCardLastUsedTimestamp(cardID);
            activeUser.sendMessage(ChatColor.GREEN + "Smart card interaction successful.");


        } else if (fareMedium.getType() == Material.PAPER) {  // single-journey ticket
            if (ItemUtils.ticketExpired(fareMedium)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This single-journey ticket has already expired. Please use another ticket.";
            }

            String agencyIdOnTicket = StringUtils.getAgencyIdFromLore(fareMedium);
            if (!agencyIdOnTicket.equals(specifiedAgencyId)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: The agencyID on the ticket does not match with the one specified on the device.";
            }

            if (ItemManager.ticketUsed(fareMedium)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This ticket has already been used.";
            }

            String originStationCode = StringUtils.getTicketOriginStationFromLore(fareMedium);
            if (!originStationCode.equals(specifiedStationCode)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: The origin station on the ticket does not match with the one specified on the device.";
            }

            // update the ticket used state to true
            ItemManager.updateTicketToUsedState(fareMedium);
            activeUser.sendMessage(ChatColor.GREEN + "The ticket is now activated.");


        } else if (fareMedium.getType() == Material.BOOK) {  // pass
            String passID = StringUtils.getPassIdFromLore(fareMedium);
            String agencyIdOnPass = FareMediaDatabase.getFareMediaDatabase().getAgencyIdOnPass(passID);
            String passType = FareMediaDatabase.getFareMediaDatabase().getPassTypeOnPass(passID);
            int tripsRemaining = FareMediaDatabase.getFareMediaDatabase().getTripsRemainingOnPass(passID);

            if (ItemUtils.passExpired(passID)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: The pass has already expired. Please use another pass.";
            }

            if (ItemManager.passEnteredGate(passID)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This pass has been used to activate an entry device but not an exit device. You must use it to activate an exit device before using it again.";
            }

            if (tripsRemaining != -1 && tripsRemaining <= 0) {  // -1 means unlimited trips
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: There are no more valid trips remaining on this pass. Please use another pass.";
            }

            if (!ItemUtils.passCanBeUsedWithSpecifiedAgency(agencyIdOnPass, specifiedAgencyId, passType)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This pass cannot be used with the specified agency.";
            }

            if (!ItemUtils.passValidForSpecifiedStation(agencyIdOnPass, specifiedStationCode, passType)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: This pass is not valid for the specified station.";
            }

            // Deduct one trip from the pass (if applicable) upon successful device activation
            if (tripsRemaining != -1) {
                int newTripsRemaining = tripsRemaining - 1;

                if (!FareMediaDatabase.getFareMediaDatabase().updateTripsRemainingOnPass(passID, newTripsRemaining)) {
                    DeviceUtils.playErrorSound(activeUser);
                    return ChatColor.RED + "Error: Database error.";
                }
            }

            ItemManager.changePassEnteredGateState(passID);
            activeUser.sendMessage(ChatColor.GREEN + "The pass is accepted.");


        } else if (fareMedium.getType() == Material.IRON_NUGGET) {  // exit-only ticket
            DeviceUtils.playErrorSound(activeUser);
            return ChatColor.RED + "Error: Exit-only tickets can only be used with exit devices.";

        } else if (fareMedium.getType() == Material.TRIAL_KEY) {  // staff pass
            String agencyIdOnStaffPass = StringUtils.getAgencyIdFromLore(fareMedium);
            if (!agencyIdOnStaffPass.equals(specifiedAgencyId)) {
                DeviceUtils.playErrorSound(activeUser);
                return ChatColor.RED + "Error: The agencyID on the staff pass does not match with the one specified on the device.";
            }
        }

        if (isGate) {
            gateManager.activateGate(deviceSign);
        }
        
        DeviceUtils.playSuccessSound(activeUser);
        return ChatColor.GREEN + "Entry " + deviceType + " activated.";
    }


}
