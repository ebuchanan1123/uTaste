package com.seg2505.uTaste.data;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.Future;

public class IngredientViewModel extends AndroidViewModel {

    private final IngredientRepository ingredientRepository;
    private final LiveData<List<Ingredient>> allIngredients;

    // Action flags for navigation and UI events
    private final MutableLiveData<Boolean> doNavigateToScanner = new MutableLiveData<>(false);
    private final MutableLiveData<String> scannedQrCode = new MutableLiveData<>(null);

    public IngredientViewModel(@NonNull Application application) {
        super(application);
        ingredientRepository = new IngredientRepository(application);
        allIngredients = ingredientRepository.getAllIngredients();
    }

    public LiveData<List<Ingredient>> getAllIngredients() {
        return allIngredients;
    }

    public LiveData<Ingredient> getIngredientById(int id) {
        return ingredientRepository.getIngredientById(id);
    }

    public LiveData<List<Ingredient>> searchIngredients(String query) {
        String searchQuery = "%" + query + "%";
        return ingredientRepository.searchIngredients(searchQuery);
    }

    public Future<Boolean> ingredientExistsWithQrCode(String qrCodeId) {
        return ingredientRepository.ingredientExistsWithQrCode(qrCodeId);
    }

    public Future<Ingredient> getIngredientByQrCode(String qrCodeId) {
        return ingredientRepository.getIngredientByQrCode(qrCodeId);
    }

    public Future<Long> insertIngredient(Ingredient ingredient) {
        return ingredientRepository.insertIngredient(ingredient);
    }

    public void updateIngredient(Ingredient ingredient) {
        ingredientRepository.updateIngredient(ingredient);
    }

    public void deleteIngredient(Ingredient ingredient) {
        ingredientRepository.deleteIngredient(ingredient);
    }

    public Future<Integer> getIngredientCount() {
        return ingredientRepository.getIngredientCount();
    }


    public LiveData<List<RecipeIngredientWithIngredient>> getIngredientsForRecipe(int recipeId) {
        return ingredientRepository.getIngredientsForRecipe(recipeId);
    }

    public Future<Boolean> isIngredientInRecipe(int recipeId, int ingredientId) {
        return ingredientRepository.isIngredientInRecipe(recipeId, ingredientId);
    }

    public Future<Long> addIngredientToRecipe(RecipeIngredient recipeIngredient) {
        return ingredientRepository.addIngredientToRecipe(recipeIngredient);
    }

    public void updateRecipeIngredient(RecipeIngredient recipeIngredient) {
        ingredientRepository.updateRecipeIngredient(recipeIngredient);
    }

    public void removeIngredientFromRecipe(RecipeIngredient recipeIngredient) {
        ingredientRepository.removeIngredientFromRecipe(recipeIngredient);
    }

    public void removeIngredientFromRecipe(int recipeId, int ingredientId) {
        ingredientRepository.removeIngredientFromRecipe(recipeId, ingredientId);
    }

    public LiveData<List<Integer>> getRecipesUsingIngredient(int ingredientId) {
        return ingredientRepository.getRecipesUsingIngredient(ingredientId);
    }

    public LiveData<Boolean> getDoNavigateToScanner() {
        return doNavigateToScanner;
    }

    public void fireNavigateToScanner() {
        doNavigateToScanner.setValue(true);
    }

    public void consumeNavigateToScanner() {
        doNavigateToScanner.setValue(false);
    }

    public LiveData<String> getScannedQrCode() {
        return scannedQrCode;
    }

    public void setScannedQrCode(String qrCode) {
        scannedQrCode.setValue(qrCode);
    }

    public void clearScannedQrCode() {
        scannedQrCode.setValue(null);
    }
}