package com.seg2505.uTaste.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Review entity
 * Represents a customer review for a recipe
 * Each review contains a rating and an optional comment
 */
@Entity(tableName = "review",
        foreignKeys = {
                @ForeignKey(
                        entity = Recipe.class,
                        parentColumns = "id",
                        childColumns = "recipe_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "uid",
                        childColumns = "sold_by",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index(value = "recipe_id"),
                @Index(value = "sold_by")
        })
public class Review {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "recipe_id")
    private int recipeId;

    @ColumnInfo(name = "sold_by")
    private Integer soldBy;

    @ColumnInfo(name = "rating")
    private int rating;

    @ColumnInfo(name = "comment")
    private String comment;

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    /**
     * Constructor for Room
     */
    public Review(int recipeId, Integer soldBy, int rating, String comment, Date createdAt) {
        this.recipeId = recipeId;
        this.soldBy = soldBy;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    /**
     * Constructor for creating new reviews
     */
    public static Review create(int recipeId, int waiterId, int rating, String comment) {
        return new Review(recipeId, waiterId, rating, comment, new Date());
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(int recipeId) {
        this.recipeId = recipeId;
    }

    public Integer getSoldBy() {
        return soldBy;
    }

    public void setSoldBy(Integer soldBy) {
        this.soldBy = soldBy;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating < 1) rating = 1;
        if (rating > 5) rating = 5;
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", recipeId=" + recipeId +
                ", soldBy=" + soldBy +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}