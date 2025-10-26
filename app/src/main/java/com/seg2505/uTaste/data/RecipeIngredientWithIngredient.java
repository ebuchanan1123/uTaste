package com.seg2505.uTaste.data;

import androidx.room.Embedded;
import androidx.room.Relation;

/**
 * Helper class for querying RecipeIngredient with its associated Ingredient
 */
public class RecipeIngredientWithIngredient {

    @Embedded
    public RecipeIngredient recipeIngredient;

    @Relation(
            parentColumn = "ingredient_id",
            entityColumn = "id"
    )
    public Ingredient ingredient;

    public RecipeIngredient toRecipeIngredient() {
        recipeIngredient.setIngredient(ingredient);
        return recipeIngredient;
    }
}