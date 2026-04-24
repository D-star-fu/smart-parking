package com.dstar.smartparking.utils;

import java.math.BigDecimal;

public class FinanceUtil {
    /**
     * 动态计算停车费用（基于上述标准规则）
     */
    public static BigDecimal calculateFee(Integer parkingMinutes) {
        if (parkingMinutes == null || parkingMinutes <= 30) {
            return BigDecimal.ZERO; // 30分钟内免费
        }

        // 扣除免费时间后计算
        int chargeableMinutes = parkingMinutes;
        if (chargeableMinutes <= 60) {
            return new BigDecimal("5.00"); // 首小时5元
        }

        // 超过1小时的部分，每30分钟2元
        int extraMinutes = chargeableMinutes - 60;
        int steps = (int) Math.ceil(extraMinutes / 30.0);
        BigDecimal total = new BigDecimal("5.00").add(new BigDecimal(steps * 2));

        // 每日封顶 40 元
        return total.compareTo(new BigDecimal("40.00")) > 0 ? new BigDecimal("40.00") : total;
    }
}