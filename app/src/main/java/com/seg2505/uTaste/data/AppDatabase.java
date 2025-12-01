package com.seg2505.uTaste.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

/**
 * The main database class for the application, using Room.
 * Defines the database configuration and serves as the app's main access point to the persisted data.
 */
@Database(entities = {User.class, Recipe.class, Ingredient.class, RecipeIngredient.class, Review.class}, version = 3, exportSchema = false)
@TypeConverters({Converters.class}) // For date and role
public abstract class AppDatabase extends RoomDatabase {

    public static final String DATABASE_NAME = "uTaste.db";

    // DAOs
    public abstract UserDao userDao();
    public abstract RecipeDao recipeDao();
    public abstract IngredientDao ingredientDao();
    public abstract RecipeIngredientDao recipeIngredientDao();
    public abstract ReviewDao reviewDao();

    public static final java.util.concurrent.ExecutorService databaseWriteExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    private static volatile AppDatabase INSTANCE;
    public static AppDatabase getDatabase(Context context) {
        synchronized (AppDatabase.class) {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(
                                context.getApplicationContext(),
                                AppDatabase.class,
                                DATABASE_NAME
                        )
                        .fallbackToDestructiveMigration()
                        // In development: Allow destructive recreation
                        // This will delete and recreate the DB if schema changes
                        .build();
            }
            return INSTANCE;
        }
    }

    /**
     * Closes the database instance and sets it to null
     */
    public static void destroyInstance() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
        }
        INSTANCE = null;
    }
}