package com.seg2505.uTaste.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Ingredient entity for Room database
 * Represents an ingredient that can be scanned via QR code or added manually
 * Each ingredient has a unique QR code ID for tracking scanned items
 */
@Entity(tableName = "ingredient", indices = {@Index(value = {"qr_code_id"}, unique = true)})
public class Ingredient {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "qr_code_id")
    private String qrCodeId;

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
    public Ingredient(String qrCodeId, String name, Date createdAt, Date lastModified) {
        this.qrCodeId = qrCodeId;
        this.name = name;
        this.createdAt = createdAt;
        this.lastModified = lastModified;
    }

    /**
     * Constructor for creating new ingredients
     * Automatically sets creation and modification dates
     */
    @Ignore
    public Ingredient(String qrCodeId, String name) {
        this.qrCodeId = qrCodeId;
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

    public String getQrCodeId() {
        return qrCodeId;
    }

    public void setQrCodeId(String qrCodeId) {
        this.qrCodeId = qrCodeId;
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
                ", qrCodeId='" + qrCodeId + '\'' +
                ", name='" + name + '\'' +
                ", createdAt=" + createdAt +
                ", lastModified=" + lastModified +
                '}';
    }
}