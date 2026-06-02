package com.smartledger.app.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class MoneyUtils {
    private MoneyUtils() {
    }

    public static long yuanToCents(String yuanText) {
        if (yuanText == null || yuanText.trim().isEmpty()) {
            throw new IllegalArgumentException("金额不能为空");
        }
        BigDecimal yuan = new BigDecimal(yuanText.trim());
        if (yuan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
        return yuan.multiply(new BigDecimal("100"))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    public static String centsToYuan(long cents) {
        BigDecimal yuan = new BigDecimal(cents).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.CHINA);
        return format.format(yuan);
    }

    public static String centsToPlainYuan(long cents) {
        return new BigDecimal(cents)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }
}
