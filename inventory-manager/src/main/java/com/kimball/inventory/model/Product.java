package com.kimball.inventory.model;

import java.time.LocalDateTime;

/**
 * Domain entity representing an industrial supply product.
 * 
 * Contains business-relevant fields including SKU, warehouse location,
 * and reorder point for automated stock management alerts.
 */
public class Product {

    private Long id;
    private String sku;
    private String name;
    private String category;
    private String description;
    private double unitPrice;
    private int quantityOnHand;
    private int reorderPoint;
    private String warehouseLocation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Product(String sku, String name, String category, String description,
                   double unitPrice, int quantityOnHand, int reorderPoint,
                   String warehouseLocation) {
        this();
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.description = description;
        this.unitPrice = unitPrice;
        this.quantityOnHand = quantityOnHand;
        this.reorderPoint = reorderPoint;
        this.warehouseLocation = warehouseLocation;
    }

    // ── Business Methods ────────────────────────────────────────────

    /**
     * Checks whether this product's stock is at or below its reorder point.
     *
     * @return true if the quantity on hand is less than or equal to the reorder point
     */
    public boolean isLowStock() {
        return quantityOnHand <= reorderPoint;
    }

    /**
     * Calculates the total inventory value for this product.
     *
     * @return unitPrice × quantityOnHand
     */
    public double getInventoryValue() {
        return unitPrice * quantityOnHand;
    }

    /**
     * Adjusts the stock quantity by the given delta (positive or negative).
     *
     * @param delta the amount to add (positive) or subtract (negative)
     * @throws IllegalArgumentException if the adjustment would result in negative stock
     */
    public void adjustStock(int delta) {
        int newQuantity = this.quantityOnHand + delta;
        if (newQuantity < 0) {
            throw new IllegalArgumentException(
                "Stock adjustment would result in negative quantity: " + newQuantity);
        }
        this.quantityOnHand = newQuantity;
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters and Setters ─────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantityOnHand() { return quantityOnHand; }
    public void setQuantityOnHand(int quantityOnHand) { this.quantityOnHand = quantityOnHand; }

    public int getReorderPoint() { return reorderPoint; }
    public void setReorderPoint(int reorderPoint) { this.reorderPoint = reorderPoint; }

    public String getWarehouseLocation() { return warehouseLocation; }
    public void setWarehouseLocation(String warehouseLocation) { this.warehouseLocation = warehouseLocation; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", sku='" + sku + "', name='" + name + "', " +
               "qty=" + quantityOnHand + ", price=" + unitPrice + "}";
    }
}
