package com.kimball.inventory.service;

import com.kimball.inventory.exception.DuplicateSkuException;
import com.kimball.inventory.exception.ProductNotFoundException;
import com.kimball.inventory.model.Product;
import com.kimball.inventory.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service layer for product operations.
 * 
 * Handles input validation, business rules (duplicate SKU detection,
 * stock management), and analytics. Depends on the {@link ProductRepository}
 * interface — not a concrete implementation — for testability and flexibility.
 */
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    // ── CRUD Operations ─────────────────────────────────────────────

    /**
     * Returns all products sorted by name.
     */
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    /**
     * Finds a product by ID.
     *
     * @param id the product ID
     * @return the product
     * @throws ProductNotFoundException if not found
     */
    public Product getProductById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * Creates a new product after validation.
     * 
     * Validates required fields, normalizes the SKU to uppercase,
     * and checks for duplicate SKUs before persisting.
     *
     * @param product the product to create
     * @return the saved product with assigned ID
     * @throws IllegalArgumentException if validation fails
     * @throws DuplicateSkuException if the SKU already exists
     */
    public Product createProduct(Product product) {
        validateProduct(product);

        String normalizedSku = product.getSku().toUpperCase().trim();
        product.setSku(normalizedSku);

        if (repository.findBySku(normalizedSku).isPresent()) {
            throw new DuplicateSkuException(normalizedSku);
        }

        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        return repository.save(product);
    }

    /**
     * Updates an existing product.
     * 
     * Checks that the product exists, validates updated fields,
     * and ensures the new SKU doesn't conflict with another product.
     *
     * @param id the ID of the product to update
     * @param updated the product data to apply
     * @return the updated product
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws DuplicateSkuException if the new SKU conflicts with another product
     */
    public Product updateProduct(Long id, Product updated) {
        Product existing = getProductById(id);
        validateProduct(updated);

        String normalizedSku = updated.getSku().toUpperCase().trim();
        updated.setSku(normalizedSku);

        // Check for SKU conflict with a different product
        repository.findBySku(normalizedSku).ifPresent(conflict -> {
            if (!conflict.getId().equals(id)) {
                throw new DuplicateSkuException(normalizedSku);
            }
        });

        updated.setId(id);
        updated.setCreatedAt(existing.getCreatedAt());
        updated.setUpdatedAt(LocalDateTime.now());

        return repository.update(updated);
    }

    /**
     * Deletes a product by ID.
     *
     * @param id the product ID
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public void deleteProduct(Long id) {
        if (!repository.deleteById(id)) {
            throw new ProductNotFoundException(id);
        }
    }

    // ── Query Operations ────────────────────────────────────────────

    /**
     * Searches products by name or SKU.
     *
     * @param query the search term
     * @return matching products
     * @throws IllegalArgumentException if query is blank
     */
    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }
        return repository.search(query.trim());
    }

    /**
     * Returns all products that are at or below their reorder point.
     */
    public List<Product> getLowStockProducts() {
        return repository.findLowStock();
    }

    /**
     * Returns a sorted list of distinct product categories.
     */
    public List<String> getCategories() {
        return repository.findDistinctCategories();
    }

    // ── Stock Management ────────────────────────────────────────────

    /**
     * Adjusts a product's stock quantity by the given delta.
     *
     * @param id the product ID
     * @param delta the quantity to add (positive) or remove (negative)
     * @return the updated product
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the adjustment would result in negative stock
     */
    public Product adjustStock(Long id, int delta) {
        Product product = getProductById(id);
        product.adjustStock(delta);
        return repository.update(product);
    }

    // ── Analytics ───────────────────────────────────────────────────

    /**
     * Returns an inventory summary with totals, low-stock count,
     * total value, and category breakdown.
     *
     * @return a map containing summary statistics
     */
    public Map<String, Object> getInventorySummary() {
        List<Product> all = repository.findAll();
        List<Product> lowStock = repository.findLowStock();

        double totalValue = all.stream()
                .mapToDouble(Product::getInventoryValue)
                .sum();

        Map<String, Long> categoryBreakdown = new LinkedHashMap<>();
        for (Product p : all) {
            categoryBreakdown.merge(p.getCategory(), 1L, Long::sum);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalProducts", all.size());
        summary.put("lowStockCount", lowStock.size());
        summary.put("totalInventoryValue", Math.round(totalValue * 100.0) / 100.0);
        summary.put("categoryBreakdown", categoryBreakdown);

        return summary;
    }

    // ── Validation ──────────────────────────────────────────────────

    private void validateProduct(Product product) {
        List<String> errors = new ArrayList<>();

        if (product.getSku() == null || product.getSku().trim().isEmpty()) {
            errors.add("SKU is required");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            errors.add("Product name is required");
        }
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            errors.add("Category is required");
        }
        if (product.getUnitPrice() <= 0) {
            errors.add("Unit price must be greater than zero");
        }
        if (product.getQuantityOnHand() < 0) {
            errors.add("Quantity on hand cannot be negative");
        }
        if (product.getReorderPoint() < 0) {
            errors.add("Reorder point cannot be negative");
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + String.join("; ", errors));
        }
    }
}
