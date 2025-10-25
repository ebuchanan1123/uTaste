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
}
