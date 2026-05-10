package com.kimball.inventory.repository;

import com.kimball.inventory.model.Product;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory implementation of {@link ProductRepository}.
 * 
 * Uses {@link ConcurrentHashMap} for concurrent read/write access and
 * {@link AtomicLong} for lock-free ID generation. Suitable for development,
 * testing, and demo purposes — swap with a JDBC implementation for production.
 */
public class InMemoryProductRepository implements ProductRepository {

    private final ConcurrentHashMap<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public List<Product> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Product::getName))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return store.values().stream()
                .filter(p -> p.getSku().equalsIgnoreCase(sku))
                .findFirst();
    }

    @Override
    public List<Product> search(String query) {
        String lower = query.toLowerCase();
        return store.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower)
                          || p.getSku().toLowerCase().contains(lower))
                .sorted(Comparator.comparing(Product::getName))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findLowStock() {
        return store.values().stream()
                .filter(Product::isLowStock)
                .sorted(Comparator.comparingInt(Product::getQuantityOnHand))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findDistinctCategories() {
        return store.values().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public Product save(Product product) {
        Long id = idGenerator.getAndIncrement();
        product.setId(id);
        store.put(id, product);
        return product;
    }

    @Override
    public Product update(Product product) {
        store.put(product.getId(), product);
        return product;
    }

    @Override
    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
