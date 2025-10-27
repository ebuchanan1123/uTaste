package com.seg2505.uTaste.fragments.chef;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeRepository;

import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;

public class RecipeViewModel extends AndroidViewModel {

    private final RecipeRepository recipeRepository;
    private final LiveData<List<Recipe>> allRecipes;

    /*doCreateNewRecipeAction is used to run the proper logic to navigate
     to the recipe details fragment when creating a recipe form the home page.*/
    private final MutableLiveData<Boolean> doCreateNewRecipeAction = new MutableLiveData<>(false);

    public RecipeViewModel(@NonNull Application application) {
        super(application);
        recipeRepository = new RecipeRepository(application);
        allRecipes = recipeRepository.getAllRecipes();
    }

    public LiveData<Recipe> getRecipeById(int recipeId) {
        return recipeRepository.getRecipeById(recipeId);
    }

    public LiveData<List<Recipe>> getAllRecipes() {
        return allRecipes;
    }

    public LiveData<Boolean> getDoCreateNewRecipeAction() {
        return doCreateNewRecipeAction;
    }

    public void fireDoCreateNewRecipeAction() {
        doCreateNewRecipeAction.setValue(true);
    }

    public void consumeDoCreateNewRecipeAction() {
        doCreateNewRecipeAction.setValue(false);
    }

    public Future<Long> insert(Recipe recipe) {
        return recipeRepository.insert(recipe);
    }

    public void update(Recipe recipe) {
        recipe.setLastModified(new Date());
        recipeRepository.update(recipe);
    }

    public void delete(Recipe recipe) {
        recipeRepository.delete(recipe);
    }

}
