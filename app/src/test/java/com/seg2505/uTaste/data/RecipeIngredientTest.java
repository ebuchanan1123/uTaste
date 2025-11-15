package com.seg2505.uTaste.data;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for RecipeIngredient entity
 * Total: 10 tests
 */
public class RecipeIngredientTest {

    private Ingredient tomato;
    private Ingredient pasta;
    private Ingredient cheese;
    private Recipe testRecipe;

    @Before
    public void setUp() {
        Date now = new Date();

        // Create test ingredients
        tomato = new Ingredient("123", "Tomato", now, now);
        tomato.setId(1);

        pasta = new Ingredient("456", "Pasta", now, now);
        pasta.setId(2);

        cheese = new Ingredient("789", "Cheese", now, now);
        cheese.setId(3);

        // Create test recipe
        testRecipe = new Recipe("Test Recipe", "Description", null);
        testRecipe.setId(100);
    }

    /**
     * TEST 1: Verify RecipeIngredient creation with valid quantity
     */
    @Test
    public void testRecipeIngredientCreation_ValidQuantity() {
        RecipeIngredient ri = new RecipeIngredient(100, 1, 30);

        assertEquals("Recipe ID should match", 100, ri.getRecipeId());
        assertEquals("Ingredient ID should match", 1, ri.getIngredientId());
        assertEquals("Quantity should be 30", 30, ri.getQuantity());
    }

    /**
     * TEST 2: Verify RecipeIngredient creation with Ingredient object
     */
    @Test
    public void testRecipeIngredientCreation_WithIngredientObject() {
        RecipeIngredient ri = new RecipeIngredient(100, tomato, 40);

        assertEquals("Recipe ID should match", 100, ri.getRecipeId());
        assertEquals("Ingredient ID should match tomato's ID", 1, ri.getIngredientId());
        assertEquals("Quantity should be 40", 40, ri.getQuantity());
        assertNotNull("Ingredient object should be set", ri.getIngredient());
        assertEquals("Ingredient name should match", "Tomato", ri.getIngredient().getName());
    }

    /**
     * TEST 3: Verify zero quantity is accepted
     */
    @Test
    public void testQuantity_MinimumValue() {
        RecipeIngredient ri = new RecipeIngredient(100, 1, 0);

        assertTrue("Quantity 0 should be valid", ri.getQuantity() >= 0 && ri.getQuantity() <= 100);
        assertEquals("Quantity should be 0", 0, ri.getQuantity());
    }

    /**
     * TEST 4: Verify large quantity values are accepted
     */
    @Test
    public void testQuantity_CanExceed100Percent() {
        RecipeIngredient ri1 = new RecipeIngredient(100, 1, 150);
        RecipeIngredient ri2 = new RecipeIngredient(100, 2, 200);
        RecipeIngredient ri3 = new RecipeIngredient(100, 3, 500);
        assertEquals("Quantity 150 should be valid", 150, ri1.getQuantity());
        assertEquals("Quantity 200 should be valid", 200, ri2.getQuantity());
        assertEquals("Quantity 500 should be valid", 500, ri3.getQuantity());
    }

    /**
     * TEST 5: Verify various quantity values
     */
    @Test
    public void testQuantity_MidRangeValues() {
        RecipeIngredient ri1 = new RecipeIngredient(100, 1, 25);
        RecipeIngredient ri2 = new RecipeIngredient(100, 2, 50);
        RecipeIngredient ri3 = new RecipeIngredient(100, 3, 75);

        assertTrue("Quantity 25 should be valid", ri1.getQuantity() >= 0 && ri1.getQuantity() <= 100);
        assertTrue("Quantity 50 should be valid", ri2.getQuantity() >= 0 && ri2.getQuantity() <= 100);
        assertTrue("Quantity 75 should be valid", ri3.getQuantity() >= 0 && ri3.getQuantity() <= 100);
    }

    /**
     * TEST 6: Verify quantity getter and setter
     */
    @Test
    public void testQuantity_GetterSetter() {
        RecipeIngredient ri = new RecipeIngredient(100, 1, 30);

        assertEquals("Initial quantity should be 30", 30, ri.getQuantity());

        ri.setQuantity(50);
        assertEquals("Updated quantity should be 50", 50, ri.getQuantity());
    }

    /**
     * TEST 7: Verify quantity update preserves other fields
     */
    @Test
    public void testQuantityUpdate_PreservesOtherFields() {
        RecipeIngredient ri = new RecipeIngredient(100, 1, 30);
        int originalRecipeId = ri.getRecipeId();
        int originalIngredientId = ri.getIngredientId();

        ri.setQuantity(50);

        assertEquals("Recipe ID should remain unchanged", originalRecipeId, ri.getRecipeId());
        assertEquals("Ingredient ID should remain unchanged", originalIngredientId, ri.getIngredientId());
        assertEquals("Quantity should be updated", 50, ri.getQuantity());
    }

    /**
     * TEST 8: Verify multiple ingredients can belong to same recipe
     */
    @Test
    public void testMultipleIngredients_SameRecipe() {
        RecipeIngredient ri1 = new RecipeIngredient(100, 1, 30);
        RecipeIngredient ri2 = new RecipeIngredient(100, 2, 40);
        RecipeIngredient ri3 = new RecipeIngredient(100, 3, 30);

        assertEquals("All should have same recipe ID", ri1.getRecipeId(), ri2.getRecipeId());
        assertEquals("All should have same recipe ID", ri2.getRecipeId(), ri3.getRecipeId());
    }

    /**
     * TEST 9: Verify same ingredient can be in multiple recipes
     */
    @Test
    public void testSameIngredient_MultipleRecipes() {
        RecipeIngredient ri1 = new RecipeIngredient(100, 1, 30); // Tomato in Recipe 100
        RecipeIngredient ri2 = new RecipeIngredient(200, 1, 40); // Tomato in Recipe 200

        assertEquals("Same ingredient ID in different recipes",
                ri1.getIngredientId(), ri2.getIngredientId());
        assertNotEquals("Different recipe IDs", ri1.getRecipeId(), ri2.getRecipeId());
    }

    /**
     * TEST 10: Verify setIngredient updates ingredientId automatically
     */
    @Test
    public void testSetIngredient_UpdatesIngredientId() {
        RecipeIngredient ri = new RecipeIngredient(100, 1, 30);

        ri.setIngredient(pasta);

        assertEquals("Ingredient ID should be updated to pasta's ID",
                2, ri.getIngredientId());
        assertNotNull("Ingredient object should be set", ri.getIngredient());
        assertEquals("Ingredient should be pasta", "Pasta", ri.getIngredient().getName());
    }

}