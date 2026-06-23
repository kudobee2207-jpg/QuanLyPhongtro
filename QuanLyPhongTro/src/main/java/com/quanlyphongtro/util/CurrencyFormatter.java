package com.quanlyphongtro.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * CurrencyFormatter - Định dạng số tiền theo chuẩn Việt Nam
 */
public class CurrencyFormatter {
    private static final NumberFormat VND_FORMAT = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    /**
     * Định dạng số tiền: 1234567 → "1.234.567 ₫"
     */
    public static String format(double amount) {
        return VND_FORMAT.format((long) amount) + " ₫";
    }

    /**
     * Định dạng số tiền ngắn gọn: 1234567 → "1,23M ₫"
     */
    public static String formatShort(double amount) {
        if (amount >= 1_000_000_000) {
            return String.format("%.1fB ₫", amount / 1_000_000_000);
        } else if (amount >= 1_000_000) {
            return String.format("%.1fM ₫", amount / 1_000_000);
        } else if (amount >= 1_000) {
            return String.format("%.0fK ₫", amount / 1_000);
        }
        return format(amount);
    }

    /**
     * Định dạng phần trăm: 12.5 → "+12.5%"
     */
    public static String formatPercent(double percent) {
        if (percent > 0) return String.format("+%.1f%%", percent);
        else if (percent < 0) return String.format("%.1f%%", percent);
        return "0%";
    }
}
