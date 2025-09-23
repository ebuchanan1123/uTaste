package com.seg2505.uTaste.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {User.class}, version = 1)
@TypeConverters({Converters.class}) // For date obj
public abstract class AppDatabase extends RoomDatabase {

    // DAOs
    public abstract UserDao userDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) { // final since we shouldnt be able to change the context
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) { // thread safe (probably not necessary)
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "uTaste.db").build();
                }
            }
        }
        return INSTANCE;
    }
}

