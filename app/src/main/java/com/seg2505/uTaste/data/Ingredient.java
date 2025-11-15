package com.seg2505.uTaste.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Ingredient entity for Room database
 * Represents an ingredient that can be scanned via barcode or added manually
 * Each ingredient has a unique barcode ID for tracking scanned items
 */
@Entity(tableName = "ingredient", indices = {@Index(value = {"bar_code_id"}, unique = true)})
public class Ingredient {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "bar_code_id")
    private String barcodeId;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    @ColumnInfo(name = "last_modified")
    private Date lastModified;

    @ColumnInfo(name = "carbohydrates")
    private Double carbohydrates;

    @ColumnInfo(name = "fat")
    private Double fat;

    @ColumnInfo(name = "fibers")
    private Double fibers;

    @ColumnInfo(name = "proteins")
    private Double proteins;

    @ColumnInfo(name = "sugar")
    private Double sugar;

    @ColumnInfo(name = "energy_kcal")
    private Double energy;

    @ColumnInfo(name = "exists_open_food_facts")
    private boolean existsOpenFoodFacts;

    /**
     * Constructor for Room
     */
    public Ingredient(String barcodeId, String name, Date createdAt, Date lastModified, Double carbohydrates, Double fat, Double fibers, Double proteins, Double sugar, Double energy, boolean existsOpenFoodFacts) {
        this.barcodeId = barcodeId;
        this.name = name;
        this.createdAt = createdAt;
        this.lastModified = lastModified;
        this.carbohydrates = carbohydrates;
        this.fat = fat;
        this.fibers = fibers;
        this.proteins = proteins;
        this.sugar = sugar;
        this.energy = energy;
        this.existsOpenFoodFacts = existsOpenFoodFacts;
    }

    /**
     * Constructor for creating new ingredients
     * Automatically sets creation and modification dates
     */
    @Ignore
    public Ingredient(String barcodeId, String name) {
        this.barcodeId = barcodeId;
        this.name = name;
        this.createdAt = new Date();
        this.lastModified = new Date();
    }

    /**
     * Copy constructor
     */
    @Ignore
    public Ingredient(Ingredient other) {
        this.id = other.id;
        this.barcodeId = other.barcodeId;
        this.name = other.name;
        this.createdAt = other.createdAt;
        this.lastModified = other.lastModified;
        this.carbohydrates = other.carbohydrates;
        this.fat = other.fat;
        this.fibers = other.fibers;
        this.proteins = other.proteins;
        this.sugar = other.sugar;
        this.energy = other.energy;
        this.existsOpenFoodFacts = other.existsOpenFoodFacts;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBarcodeId() {
        return barcodeId;
    }

    public void setBarcodeId(String barcodeId) {
        this.barcodeId = barcodeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
    }

    public Double getCarbohydrates() {
        return carbohydrates;
    }

    public void setCarbohydrates(Double carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    public Double getFat() {
        return fat;
    }

    public void setFat(Double fat) {
        this.fat = fat;
    }

    public Double getFibers() {
        return fibers;
    }

    public void setFibers(Double fibers) {
        this.fibers = fibers;
    }

    public Double getProteins() {
        return proteins;
    }

    public void setProteins(Double proteins) {
        this.proteins = proteins;
    }

    public Double getSugar() {
        return sugar;
    }

    public void setSugar(Double sugar) {
        this.sugar = sugar;
    }

    public Double getEnergy() {
        return energy;
    }

    public void setEnergy(Double energy) {
        this.energy = energy;
    }

    public boolean existsOpenFoodFacts() {
        return existsOpenFoodFacts;
    }

    public void setExistsOpenFoodFacts(boolean existsOpenFoodFacts) {
        this.existsOpenFoodFacts = existsOpenFoodFacts;
    }

    @NonNull
    @Override
    public String toString() {
        return "Ingredient{" +
                "id=" + id +
                ", barcodeId='" + barcodeId + "'" +
                ", name='" + name + "'" +
                ", createdAt=" + createdAt +
                ", lastModified=" + lastModified +
                ", carbohydrates=" + carbohydrates +
                ", fat=" + fat +
                ", fibers=" + fibers +
                ", proteins=" + proteins +
                ", sugar=" + sugar +
                ", energy=" + energy +
                ", existsOpenFoodFacts=" + existsOpenFoodFacts +
                '}';
    }
}
