package com.seg2505.uTaste.fragments.waiter;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeRepository;
import com.seg2505.uTaste.data.Review;
import com.seg2505.uTaste.data.ReviewRepository;
import com.seg2505.uTaste.data.ReviewWithWaiter;

import java.util.List;
import java.util.concurrent.Future;

/**
 * ViewModel for Waiter UI
 */
public class WaiterViewModel extends AndroidViewModel {

    private final ReviewRepository reviewRepository;
    private final RecipeRepository recipeRepository;

    private final LiveData<List<Recipe>> allRecipes;

    private final LiveData<List<Review>> allReviews;

    private final LiveData<Integer> totalReviewCount;

    // Action flags for navigation
    private final MutableLiveData<Boolean> doNavigateToRecordSale = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> doNavigateToSalesReport = new MutableLiveData<>(false);

    private final MutableLiveData<Recipe> selectedRecipeForReview = new MutableLiveData<>(null);

    public WaiterViewModel(@NonNull Application application) {
        super(application);
        reviewRepository = new ReviewRepository(application);
        recipeRepository = new RecipeRepository(application);
        allRecipes = recipeRepository.getAllRecipes();
        allReviews = reviewRepository.getAllReviews();
        totalReviewCount = reviewRepository.getTotalReviewCount();
    }

    public LiveData<List<Recipe>> getAllRecipes() {
        return allRecipes;
    }

    public LiveData<Recipe> getRecipeById(int recipeId) {
        return recipeRepository.getRecipeById(recipeId);
    }

    public LiveData<List<Review>> getAllReviews() {
        return allReviews;
    }

    public LiveData<List<Review>> getReviewsForRecipe(int recipeId) {
        return reviewRepository.getReviewsForRecipe(recipeId);
    }

    /**
     * Get reviews with waiter information for a recipe
     */
    public LiveData<List<ReviewWithWaiter>> getReviewsWithWaiterForRecipe(int recipeId) {
        return reviewRepository.getReviewsWithWaiterForRecipe(recipeId);
    }

    public LiveData<Float> getAverageRatingForRecipe(int recipeId) {
        return reviewRepository.getAverageRatingForRecipe(recipeId);
    }

    public LiveData<Integer> getSalesCountForRecipe(int recipeId) {
        return reviewRepository.getSalesCountForRecipe(recipeId);
    }

    public LiveData<Integer> getTotalReviewCount() {
        return totalReviewCount;
    }

    public Future<Long> insertReview(int recipeId, int waiterId, int rating, String comment) {
        return reviewRepository.insertReview(recipeId, waiterId, rating, comment);
    }

    public Future<Long> insertReview(Review review) {
        return reviewRepository.insertReview(review);
    }

    public void deleteReview(Review review) {
        reviewRepository.deleteReview(review);
    }

    public void fireNavigateToRecordSale() {
        doNavigateToRecordSale.setValue(true);
    }

    public void consumeNavigateToRecordSale() {
        doNavigateToRecordSale.setValue(false);
    }

    public LiveData<Boolean> getDoNavigateToRecordSale() {
        return doNavigateToRecordSale;
    }

    public void fireNavigateToSalesReport() {
        doNavigateToSalesReport.setValue(true);
    }

    public void consumeNavigateToSalesReport() {
        doNavigateToSalesReport.setValue(false);
    }

    public LiveData<Boolean> getDoNavigateToSalesReport() {
        return doNavigateToSalesReport;
    }

    public void setSelectedRecipeForReview(Recipe recipe) {
        selectedRecipeForReview.setValue(recipe);
    }

    public LiveData<Recipe> getSelectedRecipeForReview() {
        return selectedRecipeForReview;
    }

    public void clearSelectedRecipeForReview() {
        selectedRecipeForReview.setValue(null);
    }
}