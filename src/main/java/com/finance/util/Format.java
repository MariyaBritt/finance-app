package com.finance.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class Format {

    // форматируем числа как 63,000.0
    public static String money(BigDecimal value) {
        if (value == null) return "0.0";
        NumberFormat nf = NumberFormat.getInstance(Locale.US);
        nf.setMinimumFractionDigits(1);
        nf.setMaximumFractionDigits(2);
        return nf.format(value);
    }
}