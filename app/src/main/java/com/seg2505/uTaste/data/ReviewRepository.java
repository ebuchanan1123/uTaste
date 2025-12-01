package com.seg2505.uTaste.data;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Repository for Review data
 */
public class ReviewRepository {

    private static final String TAG = "ReviewRepository";

    private final ReviewDao reviewDao;
    private final ExecutorService databaseWriteExecutor;

    public ReviewRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        reviewDao = db.reviewDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Review>> getAllReviews() {
        return reviewDao.getAllReviews();
    }

    public LiveData<List<Review>> getReviewsForRecipe(int recipeId) {
        return reviewDao.getReviewsForRecipe(recipeId);
    }

    public LiveData<List<Review>> getReviewsByWaiter(int waiterId) {
        return reviewDao.getReviewsByWaiter(waiterId);
    }

    public LiveData<Float> getAverageRatingForRecipe(int recipeId) {
        return reviewDao.getAverageRatingForRecipe(recipeId);
    }

    public Future<Float> getAverageRatingForRecipeAsync(int recipeId) {
        Callable<Float> callable = () -> reviewDao.getAverageRatingForRecipeSync(recipeId);
        return databaseWriteExecutor.submit(callable);
    }

    public LiveData<Integer> getSalesCountForRecipe(int recipeId) {
        return reviewDao.getSalesCountForRecipe(recipeId);
    }

    public Future<Integer> getSalesCountForRecipeAsync(int recipeId) {
        Callable<Integer> callable = () -> reviewDao.getSalesCountForRecipeSync(recipeId);
        return databaseWriteExecutor.submit(callable);
    }

    public LiveData<Integer> getTotalReviewCount() {
        return reviewDao.getTotalReviewCount();
    }

    public Future<Long> insertReview(Review review) {
        Callable<Long> callable = () -> {
            long id = reviewDao.insertReview(review);
            Log.d(TAG, "Review inserted with ID: " + id + " for recipe: " + review.getRecipeId());
            return id;
        };
        return databaseWriteExecutor.submit(callable);
    }

    public Future<Long> insertReview(int recipeId, int waiterId, int rating, String comment) {
        Review review = Review.create(recipeId, waiterId, rating, comment);
        return insertReview(review);
    }

    public void deleteReview(Review review) {
        databaseWriteExecutor.execute(() -> {
            reviewDao.deleteReview(review);
            Log.d(TAG, "Review deleted: " + review.getId());
        });
    }

    public void deleteReviewsForRecipe(int recipeId) {
        databaseWriteExecutor.execute(() -> {
            reviewDao.deleteReviewsForRecipe(recipeId);
            Log.d(TAG, "All reviews deleted for recipe: " + recipeId);
        });
    }

    public LiveData<Review> getReviewById(int reviewId) {
        return reviewDao.getReviewById(reviewId);
    }

    public LiveData<List<ReviewWithWaiter>> getReviewsWithWaiterForRecipe(int recipeId) {
        return reviewDao.getReviewsWithWaiterForRecipe(recipeId);
    }
}