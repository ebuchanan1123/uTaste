package com.seg2505.uTaste.data;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class IngredientRepository {

    private final IngredientDao ingredientDao;
    private final RecipeIngredientDao recipeIngredientDao;
    private final ExecutorService databaseWriteExecutor;

    public IngredientRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        ingredientDao = db.ingredientDao();
        recipeIngredientDao = db.recipeIngredientDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Ingredient>> getAllIngredients() {
        return ingredientDao.getAllIngredients();
    }

    public LiveData<Ingredient> getIngredientById(int id) {
        return ingredientDao.getIngredientById(id);
    }

    public LiveData<List<Ingredient>> searchIngredients(String query) {
        return ingredientDao.searchIngredients(query);
    }

    public Future<Boolean> ingredientExistsWithQrCode(String barcodeId) {
        Callable<Boolean> callable = () ->
                ingredientDao.countIngredientsWithQrCode(barcodeId) > 0;
        return databaseWriteExecutor.submit(callable);
    }

    public Future<Ingredient> getIngredientByQrCode(String barcodeId) {
        Callable<Ingredient> callable = () ->
                ingredientDao.getIngredientByQrCode(barcodeId);
        return databaseWriteExecutor.submit(callable);
    }

    public Future<Long> insertIngredient(Ingredient ingredient) {
        Callable<Long> callable = () -> {
            long id = ingredientDao.insertIngredient(ingredient);
            Log.d("IngredientRepository", "Ingredient inserted: " + ingredient.getName() + " with ID: " + id);
            return id;
        };
        return databaseWriteExecutor.submit(callable);
    }

    public void updateIngredient(Ingredient ingredient) {
        databaseWriteExecutor.execute(() -> {
            ingredient.setLastModified(new Date());
            ingredientDao.updateIngredient(ingredient);
            Log.d("IngredientRepository", "Ingredient updated: " + ingredient.getName());
        });
    }

    public void deleteIngredient(Ingredient ingredient) {
        databaseWriteExecutor.execute(() -> {
            ingredientDao.deleteIngredient(ingredient);
            Log.d("IngredientRepository", "Ingredient deleted: " + ingredient.getName());
        });
    }

    public Future<Integer> getIngredientCount() {
        Callable<Integer> callable = ingredientDao::getIngredientCount;
        return databaseWriteExecutor.submit(callable);
    }

    public LiveData<List<RecipeIngredientWithIngredient>> getIngredientsForRecipe(int recipeId) {
        return recipeIngredientDao.getIngredientsForRecipe(recipeId);
    }

    public Future<Boolean> isIngredientInRecipe(int recipeId, int ingredientId) {
        Callable<Boolean> callable = () ->
                recipeIngredientDao.isIngredientInRecipe(recipeId, ingredientId) > 0;
        return databaseWriteExecutor.submit(callable);
    }

    public Future<Long> addIngredientToRecipe(RecipeIngredient recipeIngredient) {
        Callable<Long> callable = () -> {
            long id = recipeIngredientDao.insertRecipeIngredient(recipeIngredient);
            Log.d("IngredientRepository", "Ingredient added to recipe: " + recipeIngredient);
            return id;
        };
        return databaseWriteExecutor.submit(callable);
    }

    public void updateRecipeIngredient(RecipeIngredient recipeIngredient) {
        databaseWriteExecutor.execute(() -> {
            recipeIngredientDao.updateRecipeIngredient(recipeIngredient);
            Log.d("IngredientRepository", "Recipe ingredient updated: " + recipeIngredient);
        });
    }

    public void removeIngredientFromRecipe(RecipeIngredient recipeIngredient) {
        databaseWriteExecutor.execute(() -> {
            recipeIngredientDao.deleteRecipeIngredient(recipeIngredient);
            Log.d("IngredientRepository", "Ingredient removed from recipe: " + recipeIngredient);
        });
    }

    public void removeIngredientFromRecipe(int recipeId, int ingredientId) {
        databaseWriteExecutor.execute(() -> {
            recipeIngredientDao.deleteIngredientFromRecipe(recipeId, ingredientId);
            Log.d("IngredientRepository", "Ingredient removed from recipe: recipeId=" + recipeId + ", ingredientId=" + ingredientId);
        });
    }

    public void removeAllIngredientsFromRecipe(int recipeId) {
        databaseWriteExecutor.execute(() -> {
            recipeIngredientDao.deleteAllIngredientsForRecipe(recipeId);
            Log.d("IngredientRepository", "All ingredients removed from recipe: " + recipeId);
        });
    }

    public LiveData<List<Integer>> getRecipesUsingIngredient(int ingredientId) {
        return recipeIngredientDao.getRecipesUsingIngredient(ingredientId);
    }
}