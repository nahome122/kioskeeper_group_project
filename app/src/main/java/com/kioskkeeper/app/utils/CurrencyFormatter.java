package com.kioskkeeper.app.utils;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.##");

    public static String format(double amount) {
        return DECIMAL_FORMAT.format(amount) + " Birr";
    }

    public static String formatRaw(double amount) {
        return DECIMAL_FORMAT.format(amount);
    }
}
