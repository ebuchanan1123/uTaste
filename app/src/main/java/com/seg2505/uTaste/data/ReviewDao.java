package com.seg2505.uTaste.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

/**
 * Data Access Object for the Review entity
 */
@Dao
public interface ReviewDao {

    @Query("SELECT * FROM review ORDER BY created_at DESC")
    LiveData<List<Review>> getAllReviews();

    @Query("SELECT * FROM review WHERE recipe_id = :recipeId ORDER BY created_at DESC")
    LiveData<List<Review>> getReviewsForRecipe(int recipeId);

    @Query("SELECT * FROM review WHERE sold_by = :waiterId ORDER BY created_at DESC")
    LiveData<List<Review>> getReviewsByWaiter(int waiterId);

    @Query("SELECT AVG(CAST(rating AS FLOAT)) FROM review WHERE recipe_id = :recipeId")
    LiveData<Float> getAverageRatingForRecipe(int recipeId);

    @Query("SELECT AVG(CAST(rating AS FLOAT)) FROM review WHERE recipe_id = :recipeId")
    Float getAverageRatingForRecipeSync(int recipeId);

    @Query("SELECT COUNT(*) FROM review WHERE recipe_id = :recipeId")
    LiveData<Integer> getSalesCountForRecipe(int recipeId);

    @Query("SELECT COUNT(*) FROM review WHERE recipe_id = :recipeId")
    int getSalesCountForRecipeSync(int recipeId);

    @Query("SELECT COUNT(*) FROM review")
    LiveData<Integer> getTotalReviewCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertReview(Review review);

    @Delete
    void deleteReview(Review review);

    @Query("DELETE FROM review WHERE recipe_id = :recipeId")
    void deleteReviewsForRecipe(int recipeId);

    @Query("SELECT * FROM review WHERE id = :reviewId LIMIT 1")
    LiveData<Review> getReviewById(int reviewId);

    @Transaction
    @Query("SELECT * FROM review WHERE recipe_id = :recipeId ORDER BY created_at DESC")
    LiveData<List<ReviewWithWaiter>> getReviewsWithWaiterForRecipe(int recipeId);
}
