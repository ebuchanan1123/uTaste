package com.seg2505.uTaste.data;

import android.util.Log;

import androidx.room.TypeConverter;

import com.seg2505.uTaste.Role;

import java.util.Date;

public class Converters {

    // Date
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    // Role
    @TypeConverter
    public static Role fromStringToRole(String value) {
        if (value == null) {
            Log.w("Converters", "Invalid role string: null");
            return null;
        }
        try {
            return Role.valueOf(value);
        } catch (IllegalArgumentException e) {
            // This should never happen.
            Log.e("Converters", "Invalid role string: " + value, e);
            throw e;
        }
    }
    @TypeConverter
    public static String roleToString(Role role) {
        return role == null ? null : role.name();
    }
}
