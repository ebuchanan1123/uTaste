package com.seg2505.uTaste.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MiscUtils {
    public static String formatDate(Date date) {
        if (date == null) {
            return "N/A";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault());
        return sdf.format(date);
    }

    public static <T> String formatOrNA(T value) {
        return formatOrNA(value, "");
    }

    public static <T> String formatOrNA(T value, String sufix) {
        if (value == null) return "N/A";

        if (value instanceof Number) {
            double num = ((Number) value).doubleValue();

            if(num - (int)num == 0){
                return String.format("%.0f", num) + sufix;
            }

            return String.format("%.2f", num) + sufix;
        }

        String str = value.toString().trim();
        return str.isEmpty() ? "N/A" : str + sufix;
    }


}
