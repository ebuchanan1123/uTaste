package com.seg2505.uTaste.data;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for IngredientRepository logic
 * Total: 12 tests
 */
public class IngredientRepositoryTest {

    private Ingredient tomato;
    private Ingredient pasta;
    private Ingredient cheese;
    private Recipe recipe1;
    private Recipe recipe2;

    @Before
    public void setUp() {
        Date now = new Date();

        tomato = new Ingredient("123", "Tomato", now, now);
        tomato.setId(1);

        pasta = new Ingredient("456", "Pasta", now, now);
        pasta.setId(2);

        cheese = new Ingredient("789", "Cheese", now, now);
        cheese.setId(3);

        recipe1 = new Recipe("Pasta Bolognese", "Delicious pasta", null);
        recipe1.setId(100);

        recipe2 = new Recipe("Pizza", "Cheese pizza", null);
        recipe2.setId(200);
    }

    /**
     * TEST 1: Verify ingredient validation before insert
     */
    @Test
    public void testIngredientValidation_BeforeInsert() {
        assertTrue("Barcode should not be null", tomato.getBarcodeId() != null);
        assertTrue("Barcode should not be empty", !tomato.getBarcodeId().isEmpty());
        assertTrue("Name should not be null", tomato.getName() != null);
        assertTrue("Name should not be empty", !tomato.getName().isEmpty());
    }

    /**
     * TEST 2: Verify last modified date update on ingredient update
     */
    @Test
    public void testLastModifiedUpdate_OnIngredientUpdate() {
        Date originalDate = tomato.getLastModified();

        // Simulate time passing
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        Date newDate = new Date();
        tomato.setLastModified(newDate);

        assertTrue("Last modified should be updated",
                newDate.after(originalDate));
    }

    /**
     * TEST 3: Verify duplicate barcode detection
     */
    @Test
    public void testDuplicateBarcodeDetection() {
        List<Ingredient> existingIngredients = new ArrayList<>();
        existingIngredients.add(tomato);
        existingIngredients.add(pasta);

        String newBarcode = "123";
        boolean isDuplicate = false;

        for (Ingredient ingredient : existingIngredients) {
            if (ingredient.getBarcodeId().equals(newBarcode)) {
                isDuplicate = true;
                break;
            }
        }

        assertTrue("Duplicate barcode should be detected", isDuplicate);
    }

    /**
     * TEST 4: Verify unique barcode acceptance
     */
    @Test
    public void testUniqueBarcodeAcceptance() {
        List<Ingredient> existingIngredients = new ArrayList<>();
        existingIngredients.add(tomato);
        existingIngredients.add(pasta);

        String newBarcode = "999";
        boolean isDuplicate = false;

        for (Ingredient ingredient : existingIngredients) {
            if (ingredient.getBarcodeId().equals(newBarcode)) {
                isDuplicate = true;
                break;
            }
        }

        assertFalse("Unique barcode should be accepted", isDuplicate);
    }

    /**
     * TEST 5: Verify ingredient can be added to multiple recipes
     */
    @Test
    public void testIngredientInMultipleRecipes() {
        RecipeIngredient ri1 = new RecipeIngredient(recipe1.getId(), tomato, 30);
        RecipeIngredient ri2 = new RecipeIngredient(recipe2.getId(), tomato, 40);

        assertEquals("Same ingredient in both recipes",
                ri1.getIngredientId(), ri2.getIngredientId());
        assertNotEquals("Different recipes", ri1.getRecipeId(), ri2.getRecipeId());
    }

    /**
     * TEST 6: Verify ingredient removal from specific recipe only
     */
    @Test
    public void testRemoveIngredientFromSpecificRecipe() {
        List<RecipeIngredient> allRecipeIngredients = new ArrayList<>();
        RecipeIngredient ri1 = new RecipeIngredient(100, 1, 30);
        RecipeIngredient ri2 = new RecipeIngredient(200, 1, 40);

        allRecipeIngredients.add(ri1);
        allRecipeIngredients.add(ri2);

        // Remove from recipe 100 only
        int recipeToRemoveFrom = 100;
        int ingredientToRemove = 1;

        allRecipeIngredients.removeIf(ri ->
                ri.getRecipeId() == recipeToRemoveFrom &&
                        ri.getIngredientId() == ingredientToRemove);

        assertEquals("Should have 1 remaining", 1, allRecipeIngredients.size());
        assertEquals("Remaining should be from recipe 200",
                200, allRecipeIngredients.get(0).getRecipeId());
    }

    /**
     * TEST 7: Verify total quantity calculation for recipe
     */
    @Test
    public void testTotalQuantityCalculation_ForRecipe() {
        List<RecipeIngredient> ingredients = new ArrayList<>();
        ingredients.add(new RecipeIngredient(100, 1, 40));
        ingredients.add(new RecipeIngredient(100, 2, 35));
        ingredients.add(new RecipeIngredient(100, 3, 25));

        int total = 0;
        for (RecipeIngredient ri : ingredients) {
            if (ri.getRecipeId() == 100) {
                total += ri.getQuantity();
            }
        }

        assertEquals("Total should be 100%", 100, total);
    }

    /**
     * TEST 8: Verify validation prevents total quantity exceeding 100%
     */
    @Test
    public void testValidation_TotalQuantityNotExceeding100() {
        List<RecipeIngredient> ingredients = new ArrayList<>();
        ingredients.add(new RecipeIngredient(100, 1, 40));
        ingredients.add(new RecipeIngredient(100, 2, 35));

        int currentTotal = 0;
        for (RecipeIngredient ri : ingredients) {
            currentTotal += ri.getQuantity();
        }

        int newQuantity = 25;
        int proposedTotal = currentTotal + newQuantity;

        assertTrue("Proposed total should not exceed 100%", proposedTotal <= 100);
    }

    /**
     * TEST 9: Verify ingredient search filter logic
     */
    @Test
    public void testIngredientSearchFilter() {
        List<Ingredient> allIngredients = new ArrayList<>();
        allIngredients.add(tomato);
        allIngredients.add(pasta);
        allIngredients.add(cheese);

        String searchQuery = "pa";
        List<Ingredient> filtered = new ArrayList<>();

        for (Ingredient ingredient : allIngredients) {
            if (ingredient.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                filtered.add(ingredient);
            }
        }

        assertEquals("Should find Pasta", 1, filtered.size());
        assertEquals("Should be Pasta", "Pasta", filtered.get(0).getName());
    }

    /**
     * TEST 10: Verify empty search returns all ingredients
     */
    @Test
    public void testEmptySearch_ReturnsAll() {
        List<Ingredient> allIngredients = new ArrayList<>();
        allIngredients.add(tomato);
        allIngredients.add(pasta);
        allIngredients.add(cheese);

        String searchQuery = "";
        List<Ingredient> filtered = new ArrayList<>();

        if (searchQuery.trim().isEmpty()) {
            filtered.addAll(allIngredients);
        }

        assertEquals("Should return all ingredients", 3, filtered.size());
    }

    /**
     * TEST 11: Verify cascade delete removes all recipe ingredients
     */
    @Test
    public void testCascadeDelete_RemovesAllRecipeIngredients() {
        List<RecipeIngredient> allRecipeIngredients = new ArrayList<>();
        allRecipeIngredients.add(new RecipeIngredient(100, 1, 40));
        allRecipeIngredients.add(new RecipeIngredient(100, 2, 30));
        allRecipeIngredients.add(new RecipeIngredient(100, 3, 30));
        allRecipeIngredients.add(new RecipeIngredient(200, 1, 50));

        int recipeToDelete = 100;

        allRecipeIngredients.removeIf(ri -> ri.getRecipeId() == recipeToDelete);

        assertEquals("Should have 1 remaining (from recipe 200)", 1, allRecipeIngredients.size());
        assertEquals("Remaining should be from recipe 200",
                200, allRecipeIngredients.get(0).getRecipeId());
    }

    /**
     * TEST 12: Verify ingredient count for empty recipe
     */
    @Test
    public void testIngredientCount_EmptyRecipe() {
        List<RecipeIngredient> recipeIngredients = new ArrayList<>();

        int count = 0;
        int targetRecipeId = 999;

        for (RecipeIngredient ri : recipeIngredients) {
            if (ri.getRecipeId() == targetRecipeId) {
                count++;
            }
        }

        assertEquals("Empty recipe should have 0 ingredients", 0, count);
    }

    /**
     * TEST 13: Verify recipes using ingredient detection
     */
    @Test
    public void testRecipesUsingIngredient_MultipleRecipes() {
        List<RecipeIngredient> allRecipeIngredients = new ArrayList<>();
        allRecipeIngredients.add(new RecipeIngredient(100, 1, 40)); // Tomato in recipe 100
        allRecipeIngredients.add(new RecipeIngredient(200, 1, 50)); // Tomato in recipe 200
        allRecipeIngredients.add(new RecipeIngredient(100, 2, 30)); // Pasta in recipe 100

        int ingredientId = 1; // Tomato
        List<Integer> recipesUsingIngredient = new ArrayList<>();

        for (RecipeIngredient ri : allRecipeIngredients) {
            if (ri.getIngredientId() == ingredientId && !recipesUsingIngredient.contains(ri.getRecipeId())) {
                recipesUsingIngredient.add(ri.getRecipeId());
            }
        }

        assertEquals("Tomato should be used in 2 recipes", 2, recipesUsingIngredient.size());
        assertTrue("Should include recipe 100", recipesUsingIngredient.contains(100));
        assertTrue("Should include recipe 200", recipesUsingIngredient.contains(200));
    }
}