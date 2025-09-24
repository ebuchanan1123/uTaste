package com.seg2505.uTaste.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {User.class}, version = 1)
@TypeConverters({Converters.class}) // For date obj
public abstract class AppDatabase extends RoomDatabase {

    public static final String DATABASE_NAME = "uTaste.db";

    // DAOs
    public abstract UserDao userDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) { // final since we shouldnt be able to change the context
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) { // thread safe (probably not necessary)
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, DATABASE_NAME).build();
                }
            }
        }
        return INSTANCE;
    }
    public static void destroyInstance() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
        }
        INSTANCE = null;
    }
}

