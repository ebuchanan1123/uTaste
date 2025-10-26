package com.seg2505.uTaste.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * RecipeIngredient entity
 * This represents an ingredient used in a specific recipe with its quantity.
 */
@Entity(tableName = "recipe_ingredient",
        foreignKeys = {
                @ForeignKey(entity = Recipe.class,
                        parentColumns = "id",
                        childColumns = "recipe_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Ingredient.class,
                        parentColumns = "id",
                        childColumns = "ingredient_id",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index(value = {"recipe_id"}),
                @Index(value = {"ingredient_id"}),
                @Index(value = {"recipe_id", "ingredient_id"}, unique = true)
        })
public class RecipeIngredient {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "recipe_id")
    private int recipeId;

    @ColumnInfo(name = "ingredient_id")
    private int ingredientId;

    @ColumnInfo(name = "quantity")
    private String quantity; // e.g., "2 cups", "100g", "1 tbsp"

    @Ignore
    private Ingredient ingredient;

    /**
     * Constructor for Room
     */
    public RecipeIngredient(int recipeId, int ingredientId, String quantity) {
        this.recipeId = recipeId;
        this.ingredientId = ingredientId;
        this.quantity = quantity;
    }

    /**
     * Convenience constructor with ingredient object
     */
    @Ignore
    public RecipeIngredient(int recipeId, Ingredient ingredient, String quantity) {
        this.recipeId = recipeId;
        this.ingredientId = ingredient.getId();
        this.ingredient = ingredient;
        this.quantity = quantity;
    }

    // Getters and Setters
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

    public int getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(int ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient;
        if (ingredient != null) {
            this.ingredientId = ingredient.getId();
        }
    }

    @Override
    public String toString() {
        return "RecipeIngredient{" +
                "id=" + id +
                ", recipeId=" + recipeId +
                ", ingredientId=" + ingredientId +
                ", quantity='" + quantity + '\'' +
                ", ingredient=" + (ingredient != null ? ingredient.getName() : "null") +
                '}';
    }
}