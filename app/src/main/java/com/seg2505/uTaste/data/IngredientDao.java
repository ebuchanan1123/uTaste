package com.seg2505.uTaste.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface IngredientDao {

    @Query("SELECT * FROM ingredient ORDER BY name COLLATE NOCASE ASC")
    LiveData<List<Ingredient>> getAllIngredients();

    @Query("SELECT * FROM ingredient ORDER BY name COLLATE NOCASE ASC")
    List<Ingredient> getAllIngredientsSync();

    @Query("SELECT * FROM ingredient WHERE id = :id")
    LiveData<Ingredient> getIngredientById(int id);

    @Query("SELECT * FROM ingredient WHERE id = :id")
    Ingredient getIngredientByIdSync(int id);

    @Query("SELECT * FROM ingredient WHERE bar_code_id = :barcodeId LIMIT 1")
    Ingredient getIngredientByQrCode(String barcodeId);

    @Query("SELECT * FROM ingredient WHERE name LIKE :searchQuery ORDER BY name COLLATE NOCASE ASC")
    LiveData<List<Ingredient>> searchIngredients(String searchQuery);

    @Query("SELECT COUNT(*) FROM ingredient WHERE bar_code_id = :barcodeId")
    int countIngredientsWithQrCode(String barcodeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertIngredient(Ingredient ingredient);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(Ingredient... ingredients);

    @Update
    void updateIngredient(Ingredient ingredient);

    @Delete
    void deleteIngredient(Ingredient ingredient);

    @Query("DELETE FROM ingredient WHERE id = :id")
    void deleteIngredientById(int id);

    @Query("DELETE FROM ingredient")
    void deleteAllIngredients();

    @Query("SELECT COUNT(*) FROM ingredient")
    int getIngredientCount();
}