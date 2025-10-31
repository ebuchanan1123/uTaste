package com.seg2505.uTaste.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Ingredient entity for Room database
 * Represents an ingredient that can be scanned via barcode or added manually
 * Each ingredient has a unique Bar code ID for tracking scanned items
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

    // TODO: This will later contain nutrition facts

    /**
     * Constructor for Room
     */
    public Ingredient(String barcodeId, String name, Date createdAt, Date lastModified) {
        this.barcodeId = barcodeId;
        this.name = name;
        this.createdAt = createdAt;
        this.lastModified = lastModified;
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

    @Override
    public String toString() {
        return "Ingredient{" +
                "id=" + id +
                ", barcodeId='" + barcodeId + '\'' +
                ", name='" + name + '\'' +
                ", createdAt=" + createdAt +
                ", lastModified=" + lastModified +
                '}';
    }
}