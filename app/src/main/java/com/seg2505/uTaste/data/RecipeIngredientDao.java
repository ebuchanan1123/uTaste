package com.seg2505.uTaste.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.RewriteQueriesToDropUnusedColumns;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

/**
 * Manages the relationship between recipes and ingredients.
 */
@Dao
public interface RecipeIngredientDao {

    @Transaction
    @RewriteQueriesToDropUnusedColumns
    @Query("SELECT ri.*, i.* FROM recipe_ingredient ri " +
            "INNER JOIN ingredient i ON ri.ingredient_id = i.id " +
            "WHERE ri.recipe_id = :recipeId " +
            "ORDER BY i.name COLLATE NOCASE ASC")
    LiveData<List<RecipeIngredientWithIngredient>> getIngredientsForRecipe(int recipeId);

    @Query("SELECT * FROM recipe_ingredient WHERE recipe_id = :recipeId")
    List<RecipeIngredient> getIngredientsForRecipeSync(int recipeId);

    @Query("SELECT * FROM recipe_ingredient WHERE recipe_id = :recipeId AND ingredient_id = :ingredientId LIMIT 1")
    RecipeIngredient getRecipeIngredient(int recipeId, int ingredientId);

    @Query("SELECT COUNT(*) FROM recipe_ingredient WHERE recipe_id = :recipeId AND ingredient_id = :ingredientId")
    int isIngredientInRecipe(int recipeId, int ingredientId);

    @Query("SELECT recipe_id FROM recipe_ingredient WHERE ingredient_id = :ingredientId")
    LiveData<List<Integer>> getRecipesUsingIngredient(int ingredientId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertRecipeIngredient(RecipeIngredient recipeIngredient);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(RecipeIngredient... recipeIngredients);

    @Update
    void updateRecipeIngredient(RecipeIngredient recipeIngredient);

    @Delete
    void deleteRecipeIngredient(RecipeIngredient recipeIngredient);

    @Query("DELETE FROM recipe_ingredient WHERE recipe_id = :recipeId")
    void deleteAllIngredientsForRecipe(int recipeId);

    @Query("DELETE FROM recipe_ingredient WHERE recipe_id = :recipeId AND ingredient_id = :ingredientId")
    void deleteIngredientFromRecipe(int recipeId, int ingredientId);

    @Query("SELECT COUNT(*) FROM recipe_ingredient WHERE recipe_id = :recipeId")
    int getIngredientCountForRecipe(int recipeId);
}