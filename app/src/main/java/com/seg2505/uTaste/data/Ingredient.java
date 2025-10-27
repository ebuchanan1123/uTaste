package com.seg2505.uTaste.data;

public class Ingredient {

    private int id;
    private String name;

    //TODO this will later contain nutrition facts

    public Ingredient(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
