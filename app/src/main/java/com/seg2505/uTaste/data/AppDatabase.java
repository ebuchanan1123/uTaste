package com.seg2505.uTaste.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

/**
 * The main database class for the application, using Room.
 * Defines the database configuration and serves as the app's main access point to the persisted data.
 * Currently only contains the User entity and UserDao.
 * <a href="https://developer.android.com/training/data-storage/room">reference</a>
 *
 */
@Database(entities = {User.class, Recipe.class}, version = 1)
@TypeConverters({Converters.class}) // For date and role
public abstract class AppDatabase extends RoomDatabase {

    public static final String DATABASE_NAME = "uTaste.db";

    // DAOs
    public abstract UserDao userDao();
    public abstract RecipeDao recipeDao();
    public static final java.util.concurrent.ExecutorService databaseWriteExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    private static volatile AppDatabase INSTANCE;

    /**
     * Gets the singleton instance of AppDatabase.
     * @param context The application context.
     * @return The singleton instance of AppDatabase.
     */
    public static AppDatabase getDatabase(Context context) {

        synchronized (AppDatabase.class) {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                        AppDatabase.class, DATABASE_NAME).build();
            }
            return INSTANCE;
        
        }
        
    }

    /**
     * Closes the database instance and sets it to null.
     */
    public static void destroyInstance() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
        }
        INSTANCE = null;
    }
}
