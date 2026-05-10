package com.kimball.inventory.exception;

/**
 * Thrown when attempting to create or update a product with a SKU
 * that already exists in the repository.
 * Maps to HTTP 409 (Conflict) in the controller layer.
 */
public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String sku) {
        super("A product with SKU '" + sku + "' already exists");
    }
}
