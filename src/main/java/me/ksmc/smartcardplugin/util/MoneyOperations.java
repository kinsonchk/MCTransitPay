package me.ksmc.smartcardplugin.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyOperations {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private MoneyOperations() {
    }

    public static BigDecimal addMoneyBigDecimal(BigDecimal currentAmount, BigDecimal amountToAdd) {
        BigDecimal current = normalize(currentAmount);
        BigDecimal add = normalize(amountToAdd);
        return current.add(add).setScale(SCALE, ROUNDING);
    }

    public static BigDecimal subtractMoneyBigDecimal(BigDecimal currentAmount, BigDecimal amountToSubtract) {
        BigDecimal current = normalize(currentAmount);
        BigDecimal subtract = normalize(amountToSubtract);
        return current.subtract(subtract).setScale(SCALE, ROUNDING);
    }

    public static double addMoney(double currentAmount, double amountToAdd) {
        return addMoneyBigDecimal(BigDecimal.valueOf(currentAmount), BigDecimal.valueOf(amountToAdd)).doubleValue();
    }

    public static double subtractMoney(double currentAmount, double amountToSubtract) {
        return subtractMoneyBigDecimal(BigDecimal.valueOf(currentAmount), BigDecimal.valueOf(amountToSubtract)).doubleValue();
    }

    private static BigDecimal normalize(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        }
        return value.setScale(SCALE, ROUNDING);
    }

}
