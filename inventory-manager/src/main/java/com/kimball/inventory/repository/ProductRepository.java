package com.kimball.inventory.repository;

import com.kimball.inventory.model.Product;
import java.util.List;
import java.util.Optional;

/**
 * Data access interface for Product entities.
 * 
 * Abstracts storage details so the service layer can be tested
 * independently and the implementation can be swapped (e.g., from
 * in-memory to JDBC) without changing business logic.
 */
public interface ProductRepository {

    /**
     * Retrieves all products, sorted by name.
     *
     * @return a list of all products in the repository
     */
    List<Product> findAll();

    /**
     * Finds a product by its unique ID.
     *
     * @param id the product ID
     * @return an Optional containing the product if found, or empty
     */
    Optional<Product> findById(Long id);

    /**
     * Finds a product by its SKU (case-insensitive).
     *
     * @param sku the stock keeping unit code
     * @return an Optional containing the product if found, or empty
     */
    Optional<Product> findBySku(String sku);

    /**
     * Searches products by name or SKU containing the given query string.
     *
     * @param query the search term (case-insensitive)
     * @return a list of matching products
     */
    List<Product> search(String query);

    /**
     * Finds all products whose quantity on hand is at or below their reorder point.
     *
     * @return a list of low-stock products, sorted by quantity ascending
     */
    List<Product> findLowStock();

    /**
     * Returns a sorted list of distinct product categories.
     *
     * @return list of category names
     */
    List<String> findDistinctCategories();

    /**
     * Persists a new product and assigns it a unique ID.
     *
     * @param product the product to save
     * @return the saved product with its assigned ID
     */
    Product save(Product product);

    /**
     * Updates an existing product in the repository.
     *
     * @param product the product with updated fields
     * @return the updated product
     */
    Product update(Product product);

    /**
     * Deletes a product by its ID.
     *
     * @param id the product ID to delete
     * @return true if the product was found and deleted, false otherwise
     */
    boolean deleteById(Long id);
}
