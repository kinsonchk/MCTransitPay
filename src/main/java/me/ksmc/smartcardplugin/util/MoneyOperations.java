package me.ksmc.smartcardplugin.util;

public class MoneyOperations {

    public static double addMoney(double currentAmount, double amountToAdd) {
        String currentAmountString = Double.toString(currentAmount);
        String[] currentAmountStringList = currentAmountString.split("\\.");

        if (currentAmountStringList[1].length() < 2) {
            currentAmountString = currentAmountString + "0";
        }

        currentAmountString = currentAmountString.replace(".", "");

        String amountToAddString = Double.toString(amountToAdd);
        String[] amountToAddStringList = amountToAddString.split("\\.");

        if (amountToAddStringList[1].length() < 2) {
            amountToAddString = amountToAddString + "0";
        }

        String amountToAddModified = amountToAddString.replace(".", "");

        int resultAmountModified = Integer.parseInt(currentAmountString) + Integer.parseInt(amountToAddModified);
        StringBuilder resultAmountString = new StringBuilder(Integer.toString(resultAmountModified));
        resultAmountString.insert(resultAmountString.length() - 2, ".");

        return Double.parseDouble(resultAmountString.toString());
    }

    public static double subtractMoney(double currentAmount, double amountToSubtract) {
        String currentAmountString = Double.toString(currentAmount);
        String[] currentAmountStringList = currentAmountString.split("\\.");

        if (currentAmountStringList[1].length() < 2) {
            currentAmountString = currentAmountString + "0";
        }

        currentAmountString = currentAmountString.replace(".", "");

        String amountToSubtractString = Double.toString(amountToSubtract);
        String[] amountToSubtractStringList = amountToSubtractString.split("\\.");

        if (amountToSubtractStringList[1].length() < 2) {
            amountToSubtractString = amountToSubtractString + "0";
        }

        String amountToSubtractModified = amountToSubtractString.replace(".", "");

        int resultAmountModified = Integer.parseInt(currentAmountString) - Integer.parseInt(amountToSubtractModified);
        StringBuilder resultAmountString = new StringBuilder(Integer.toString(resultAmountModified));
        resultAmountString.insert(resultAmountString.length() - 2, ".");

        return Double.parseDouble(resultAmountString.toString());
    }

}
