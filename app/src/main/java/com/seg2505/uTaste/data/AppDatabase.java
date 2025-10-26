package com.seg2505.uTaste.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * The main database class for the application, using Room.
 * Defines the database configuration and serves as the app's main access point to the persisted data.
 * Currently only contains the User entity and UserDao.
 * <a href="https://developer.android.com/training/data-storage/room">reference</a>
 *
 */
@Database(entities = {User.class, Recipe.class, Ingredient.class, RecipeIngredient.class}, version = 2, exportSchema = false)
@TypeConverters({Converters.class}) // For date and role
public abstract class AppDatabase extends RoomDatabase {

    public static final String DATABASE_NAME = "uTaste.db";

    // DAOs
    public abstract UserDao userDao();
    public abstract RecipeDao recipeDao();
    public abstract IngredientDao ingredientDao();
    public abstract RecipeIngredientDao recipeIngredientDao();
    public static final java.util.concurrent.ExecutorService databaseWriteExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    private static volatile AppDatabase INSTANCE;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Create ingredient table
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ingredient` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`qr_code_id` TEXT, " +
                            "`name` TEXT, " +
                            "`created_at` INTEGER, " +
                            "`last_modified` INTEGER)"
            );

            // Create unique index on qr_code_id
            database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_ingredient_qr_code_id` " +
                            "ON `ingredient` (`qr_code_id`)"
            );

            // Create recipe_ingredient junction table
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `recipe_ingredient` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`recipe_id` INTEGER NOT NULL, " +
                            "`ingredient_id` INTEGER NOT NULL, " +
                            "`quantity` TEXT, " +
                            "FOREIGN KEY(`recipe_id`) REFERENCES `recipe`(`id`) ON DELETE CASCADE, " +
                            "FOREIGN KEY(`ingredient_id`) REFERENCES `ingredient`(`id`) ON DELETE CASCADE)"
            );

            // Create indices for recipe_ingredient
            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_recipe_ingredient_recipe_id` " +
                            "ON `recipe_ingredient` (`recipe_id`)"
            );

            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_recipe_ingredient_ingredient_id` " +
                            "ON `recipe_ingredient` (`ingredient_id`)"
            );

            // Create unique index on recipe_id + ingredient_id combination
            database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_recipe_ingredient_recipe_id_ingredient_id` " +
                            "ON `recipe_ingredient` (`recipe_id`, `ingredient_id`)"
            );
        }
    };

    /**
     * Gets the singleton instance of AppDatabase.
     * @param context The application context.
     * @return The singleton instance of AppDatabase.
     */
    public static AppDatabase getDatabase(Context context) {

        synchronized (AppDatabase.class) {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                        AppDatabase.class, DATABASE_NAME).addMigrations(MIGRATION_1_2).build();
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
