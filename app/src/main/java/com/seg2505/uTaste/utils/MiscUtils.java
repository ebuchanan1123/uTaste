package com.seg2505.uTaste.utils;

public class MiscUtils {
    public static String capitalize(String str) {

        if (str == null || str.isEmpty()) return str;
        str = str.toLowerCase();
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

}
