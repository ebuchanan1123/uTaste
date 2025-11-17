package com.seg2505.uTaste.data;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for nutritional info logic
 * Delta is the acceptable margin of error for decimal number comparisons, we specify how close the values need to be.
 */
public class NutritionTest {

    private Ingredient tomato;
    private Ingredient pasta;

    @Before
    public void setUp() {
        Date now = new Date();

        tomato = new Ingredient("123", "Tomato");
        tomato.setId(1);
        tomato.setEnergy(20.0);
        tomato.setCarbohydrates(4.0);
        tomato.setProteins(1.0);
        tomato.setFat(0.2);
        tomato.setFibers(1.2);
        tomato.setSugar(2.6);

        pasta = new Ingredient("456", "Pasta");
        pasta.setId(2);
        pasta.setEnergy(350.0);
        pasta.setCarbohydrates(70.0);
        pasta.setProteins(12.0);
        pasta.setFat(2.0);
        pasta.setFibers(3.0);
        pasta.setSugar(2.5);
    }

    /**
     * TEST 1: Recipe with multiple ingredients
     */
    @Test
    public void testRecipeWithMultipleIngredients() {
        List<RecipeIngredientWithIngredient> ingredients = new ArrayList<>();

        // 100g tomato + 50g pasta
        RecipeIngredient ri1 = new RecipeIngredient(1, 1, 100);
        RecipeIngredientWithIngredient item1 = new RecipeIngredientWithIngredient();
        item1.recipeIngredient = ri1;
        item1.ingredient = tomato;
        ingredients.add(item1);

        RecipeIngredient ri2 = new RecipeIngredient(1, 2, 50);
        RecipeIngredientWithIngredient item2 = new RecipeIngredientWithIngredient();
        item2.recipeIngredient = ri2;
        item2.ingredient = pasta;
        ingredients.add(item2);

        NutritionalCalculator.NutritionalInfo result =
                NutritionalCalculator.calculateTotals(ingredients);

        assertEquals(195.0, result.totalCalories, 0.01);
    }

    /**
     * TEST 2: One ingredient nutrition calculation
     */
    @Test
    public void testSingleIngredient() {
        List<RecipeIngredientWithIngredient> ingredients = new ArrayList<>();

        RecipeIngredient ri = new RecipeIngredient(1, 1, 100);
        RecipeIngredientWithIngredient item = new RecipeIngredientWithIngredient();
        item.recipeIngredient = ri;
        item.ingredient = tomato;
        ingredients.add(item);

        NutritionalCalculator.NutritionalInfo result = NutritionalCalculator.calculateTotals(ingredients);

        assertEquals(20.0, result.totalCalories, 0.01);
        assertEquals(4.0, result.totalCarbohydrates, 0.01);
        assertEquals(1.0, result.totalProteins, 0.01);
    }

    /**
     * TEST 3: Ingredient with null nutritional values
     */
    @Test
    public void testNullNutritionalValues() {
        Ingredient unknown = new Ingredient("999", "Unknown");
        unknown.setId(3);

        List<RecipeIngredientWithIngredient> ingredients = new ArrayList<>();
        RecipeIngredient ri = new RecipeIngredient(1, 3, 100);
        RecipeIngredientWithIngredient item = new RecipeIngredientWithIngredient();
        item.recipeIngredient = ri;
        item.ingredient = unknown;
        ingredients.add(item);

        NutritionalCalculator.NutritionalInfo result =
                NutritionalCalculator.calculateTotals(ingredients);

        assertEquals(0.0, result.totalCalories, 0.01);
    }

    /**
     * TEST 4: Formula verification (value × quantity / 100)
     */
    @Test
    public void testFormulaAccuracy() {
        List<RecipeIngredientWithIngredient> ingredients = new ArrayList<>();

        RecipeIngredient ri = new RecipeIngredient(1, 2, 150);
        RecipeIngredientWithIngredient item = new RecipeIngredientWithIngredient();
        item.recipeIngredient = ri;
        item.ingredient = pasta;
        ingredients.add(item);

        NutritionalCalculator.NutritionalInfo result =
                NutritionalCalculator.calculateTotals(ingredients);

        assertEquals(525.0, result.totalCalories, 0.01);
    }

    /**
     * TEST 5: Results are non-negative
     */
    @Test
    public void testNonNegativeResults() {
        List<RecipeIngredientWithIngredient> ingredients = new ArrayList<>();

        RecipeIngredient ri = new RecipeIngredient(1, 1, 100);
        RecipeIngredientWithIngredient item = new RecipeIngredientWithIngredient();
        item.recipeIngredient = ri;
        item.ingredient = tomato;
        ingredients.add(item);

        NutritionalCalculator.NutritionalInfo result =
                NutritionalCalculator.calculateTotals(ingredients);

        assertTrue(result.totalCalories >= 0);
        assertTrue(result.totalFat >= 0);
        assertTrue(result.totalCarbohydrates >= 0);
        assertTrue(result.totalProteins >= 0);
    }
}