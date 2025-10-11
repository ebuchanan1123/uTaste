package com.seg2505.uTaste.data;

import android.util.Log;

import androidx.room.TypeConverter;

import com.seg2505.uTaste.Role;

import java.util.Date;

/**
 * Converters to allow Room to handle complex data types.
 * <a href="https://developer.android.com/training/data-storage/room/referencing-data">reference</a>
 */
public class Converters {

    /**
     * Converts a timestamp (Long) to a Date object.
     * @param value The timestamp value.
     * @return The corresponding Date object, or null if the value is null.
     */
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    /**
     * Converts a Date object to a timestamp (Long).
     * @param date The Date object.
     * @return The corresponding timestamp value, or null if the date is null.
     */
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    /**
     * Converts a string representation of a Role to a Role enum.
     * @param value The string representation of the Role.
     * @return The corresponding Role enum value, or null if the value is null.
     * */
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
    /**
    * Converts a Role enum to a string representation.
    * @param role The Role enum value.
    * @return The corresponding string representation, or null if the role is null.
    * */
    @TypeConverter
    public static String roleToString(Role role) {
        return role == null ? null : role.name();
    }
}
