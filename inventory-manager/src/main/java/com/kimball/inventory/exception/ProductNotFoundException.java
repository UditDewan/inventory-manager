package com.kimball.inventory.exception;

/**
 * Thrown when a requested product cannot be found by ID or SKU.
 * Maps to HTTP 404 in the controller layer.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product not found with ID: " + id);
    }

    public ProductNotFoundException(String sku) {
        super("Product not found with SKU: " + sku);
    }
}
