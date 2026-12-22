package util;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatUtil {

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN"));
    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,###", java.text.DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String formatCurrency(double amount) {
        return NUMBER_FORMAT.format(amount) + " đ";
    }

    public static String formatNumber(double number) {
        return NUMBER_FORMAT.format(number);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATE_FORMATTER);
    }

    public static double parseDouble(String str, double defaultValue) {
        if (str == null) return defaultValue;
        try {
            String cleaned = str.replace(".", "").replace(",", "").replace("đ", "").trim();
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static int parseInt(String str, int defaultValue) {
        if (str == null) return defaultValue;
        try {
            String cleaned = str.replace(".", "").replace(",", "").trim();
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
