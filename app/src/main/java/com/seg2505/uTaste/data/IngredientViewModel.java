package com.seg2505.uTaste.data;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;
import java.util.concurrent.Future;

public class IngredientViewModel extends AndroidViewModel {

    private final IngredientRepository ingredientRepository;
    private final LiveData<List<Ingredient>> allIngredients;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Ingredient>> filteredIngredients;

    // Action flags for navigation and UI events
    private final MutableLiveData<Boolean> doNavigateToScanner = new MutableLiveData<>(false);
    private final MutableLiveData<String> scannedQrCode = new MutableLiveData<>(null);

    private final MutableLiveData<Boolean> doCreateNewIngredientAction = new MutableLiveData<>(false);

    public IngredientViewModel(@NonNull Application application) {
        super(application);
        ingredientRepository = new IngredientRepository(application);
        allIngredients = ingredientRepository.getAllIngredients();

        //properly sets the filtered list with the latest searchQuery
        filteredIngredients = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return allIngredients;
            } else {
                String searchQueryWithWildcards = "%" + query + "%";
                return ingredientRepository.searchIngredients(searchQueryWithWildcards);
            }
        });
    }

    /**
     * The Fragment will observe this LiveData to get the filtered list of ingredients.
     */
    public LiveData<List<Ingredient>> getFilteredIngredients() {
        return filteredIngredients;
    }

    public LiveData<List<Ingredient>> getAllIngredients() {
        return allIngredients;
    }

    /**
     * The Fragment will call this method to update the search query.
     */
    public void setFilter(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<Ingredient> getIngredientById(int id) {
        return ingredientRepository.getIngredientById(id);
    }

    public Future<Boolean> ingredientExistsWithQrCode(String barcodeId) {
        return ingredientRepository.ingredientExistsWithQrCode(barcodeId);
    }

    public Future<Ingredient> getIngredientByQrCode(String barcodeId) {
        return ingredientRepository.getIngredientByQrCode(barcodeId);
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

    public void setScannedQrCode(String barcode) {
        scannedQrCode.setValue(barcode);
    }

    public void clearScannedQrCode() {
        scannedQrCode.setValue(null);
    }

    public void fireDoCreateNewIngredientAction() {
        doCreateNewIngredientAction.setValue(true);
    }

    public void consumeDoCreateNewIngredientAction() {
        doCreateNewIngredientAction.setValue(false);
    }

    public LiveData<Boolean> getDoCreateNewIngredientAction() {
        return doCreateNewIngredientAction;
    }

}
