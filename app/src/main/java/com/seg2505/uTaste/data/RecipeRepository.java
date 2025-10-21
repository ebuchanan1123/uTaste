package com.seg2505.uTaste.data;

import android.app.Application;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class RecipeRepository {

    private final RecipeDao recipeDao;
    private final ExecutorService databaseWriteExecutor;

    public RecipeRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        recipeDao = db.recipeDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Recipe>> getAllRecipes() {
        return recipeDao.getAllRecipes();
    }

    public LiveData<Recipe> getRecipeById(int recipeId) {
        return recipeDao.getRecipeById(recipeId);
    }
    //https://developer.android.com/reference/java/util/concurrent/Future
    public Future<Long> insert(Recipe recipe) {
        Callable<Long> insertCallable = () -> recipeDao.insertRecipe(recipe);
        return databaseWriteExecutor.submit(insertCallable);
    }

    public void update(Recipe recipe) {
        databaseWriteExecutor.execute(() -> {
            recipeDao.updateRecipe(recipe);
        });
    }

    public void delete(Recipe recipe) {
        databaseWriteExecutor.execute(() -> {
            recipeDao.deleteRecipe(recipe);
        });
    }
}
