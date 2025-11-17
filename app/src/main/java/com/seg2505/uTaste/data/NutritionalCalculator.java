package com.seg2505.uTaste.data;
import java.util.List;
public class NutritionalCalculator {
    public static class NutritionalInfo {
        public double totalCalories = 0;
        public double totalFat = 0;
        public double totalCarbohydrates = 0;
        public double totalProteins = 0;
        public double totalFibers = 0;
        public double totalSugar = 0;
    }

    public static NutritionalInfo calculateTotals(List<RecipeIngredientWithIngredient> ingredients) {

        NutritionalInfo info = new NutritionalInfo();

        for (RecipeIngredientWithIngredient item : ingredients) {
            if (item.ingredient != null) {
                double quantity = item.recipeIngredient.getQuantity();
                if (item.ingredient.getEnergy() != null) {
                    info.totalCalories += (item.ingredient.getEnergy() * quantity) / 100;
                }

                if (item.ingredient.getFat() != null) {
                    info.totalFat += (item.ingredient.getFat() * quantity) / 100;

                }
                if (item.ingredient.getCarbohydrates() != null) {
                    info.totalCarbohydrates += (item.ingredient.getCarbohydrates() * quantity) / 100;
                }
                if (item.ingredient.getProteins() != null) {
                    info.totalProteins += (item.ingredient.getProteins() * quantity) / 100;
                }
                if (item.ingredient.getFibers() != null) {
                    info.totalFibers += (item.ingredient.getFibers() * quantity) / 100;
                }
                if (item.ingredient.getSugar() != null) {
                    info.totalSugar += (item.ingredient.getSugar() * quantity) / 100;
                }
            }
        }
        return info;
    }
}
