/*
 * Projet : GarageManager
 * Fichier : Part.java
 * Description : Modèle représentant une pièce du stock.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

public class Part {

    private long id;
    private String name;
    private String sku;
    private String category;
    private String brand;
    private String description;
    private int quantity;
    private int minQuantity;
    private double buyPrice;
    private double sellPrice;
    private String supplier;
    private String location;
    private String createdAt;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
    }

    public double getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(double buyPrice) {
        this.buyPrice = buyPrice;
    }

    public double getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(double sellPrice) {
        this.sellPrice = sellPrice;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isOutOfStock() {
        return quantity == 0;
    }

    // Stock faible : la quantité a atteint le seuil minimal
    public boolean isLowStock() {
        return quantity <= minQuantity;
    }

    // Texte affiché dans les listes déroulantes
    @Override
    public String toString() {
        return name + " (" + quantity + ")";
    }
}
