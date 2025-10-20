package com.seg2505.uTaste.models;

public class Recipe {
    private String name;
    private String description;
    private String ingredients;
    private int imageResId;
    private boolean isExpanded;

    public Recipe(String name, String description, String ingredients, int imageResId) {
        this.name = name;
        this.description = description;
        this.ingredients = ingredients;
        this.imageResId = imageResId;
        this.isExpanded = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIngredients() {
        return ingredients;
    }

    public int getImageResId() {
        return imageResId;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
