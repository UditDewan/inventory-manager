package com.kimball.inventory.service;

import com.kimball.inventory.exception.DuplicateSkuException;
import com.kimball.inventory.exception.ProductNotFoundException;
import com.kimball.inventory.model.Product;
import com.kimball.inventory.repository.InMemoryProductRepository;
import com.kimball.inventory.repository.ProductRepository;

import java.util.List;
import java.util.Map;

/**
 * Unit tests for {@link ProductService}.
 * 
 * Each test gets a fresh repository instance for isolation.
 * Covers CRUD operations, validation rules, search, stock management,
 * analytics, and edge cases.
 * 
 * Uses a simple assertion framework (no JUnit dependency required).
 */
public class ProductServiceTest {

    private ProductRepository repository;
    private ProductService service;
    private int passed = 0;
    private int failed = 0;

    public static void main(String[] args) {
        ProductServiceTest tests = new ProductServiceTest();
        tests.runAll();
    }

    private void setUp() {
        repository = new InMemoryProductRepository();
        service = new ProductService(repository);
    }

    private Product sampleProduct(String sku, String name) {
        return new Product(sku, name, "Fasteners", "Test product", 10.00, 100, 25, "A-101");
    }

    public void runAll() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       ProductService Unit Tests          ║");
        System.out.println("╚══════════════════════════════════════════╝\n");

        test_createProduct_assignsId();
        test_createProduct_normalizesSku();
        test_createProduct_rejectsDuplicateSku();
        test_createProduct_rejectsEmptySku();
        test_createProduct_rejectsEmptyName();
        test_createProduct_rejectsNegativePrice();
        test_getProductById_returnsProduct();
        test_getProductById_throwsWhenNotFound();
        test_getAllProducts_returnsSorted();
        test_updateProduct_updatesFields();
        test_updateProduct_rejectsSkuConflict();
        test_deleteProduct_removesProduct();
        test_deleteProduct_throwsWhenNotFound();
        test_searchProducts_findsByName();
        test_searchProducts_findsBySku();
        test_getLowStockProducts_findsCorrectProducts();
        test_getInventorySummary_calculatesCorrectly();

        System.out.println("\n══════════════════════════════════════════");
        System.out.printf("Results: %d passed, %d failed, %d total%n", passed, failed, passed + failed);
        System.out.println("══════════════════════════════════════════");

        if (failed > 0) {
            System.exit(1);
        }
    }

    // ── CRUD Tests ──────────────────────────────────────────────────

    private void test_createProduct_assignsId() {
        setUp();
        Product created = service.createProduct(sampleProduct("FAS-0001", "Test Bolt"));
        assertNotNull("createProduct assigns an ID", created.getId());
    }

    private void test_createProduct_normalizesSku() {
        setUp();
        Product created = service.createProduct(sampleProduct("fas-0001", "Test Bolt"));
        assertEquals("createProduct normalizes SKU to uppercase", "FAS-0001", created.getSku());
    }

    private void test_createProduct_rejectsDuplicateSku() {
        setUp();
        service.createProduct(sampleProduct("FAS-0001", "Bolt A"));
        assertThrows("createProduct rejects duplicate SKU", DuplicateSkuException.class, () -> {
            service.createProduct(sampleProduct("FAS-0001", "Bolt B"));
        });
    }

    private void test_createProduct_rejectsEmptySku() {
        setUp();
        assertThrows("createProduct rejects empty SKU", IllegalArgumentException.class, () -> {
            service.createProduct(sampleProduct("", "Test Bolt"));
        });
    }

    private void test_createProduct_rejectsEmptyName() {
        setUp();
        assertThrows("createProduct rejects empty name", IllegalArgumentException.class, () -> {
            service.createProduct(sampleProduct("FAS-0001", ""));
        });
    }

    private void test_createProduct_rejectsNegativePrice() {
        setUp();
        Product p = sampleProduct("FAS-0001", "Test");
        p.setUnitPrice(-5.00);
        assertThrows("createProduct rejects negative price", IllegalArgumentException.class, () -> {
            service.createProduct(p);
        });
    }

    private void test_getProductById_returnsProduct() {
        setUp();
        Product created = service.createProduct(sampleProduct("FAS-0001", "Test Bolt"));
        Product found = service.getProductById(created.getId());
        assertEquals("getProductById returns correct product", "FAS-0001", found.getSku());
    }

    private void test_getProductById_throwsWhenNotFound() {
        setUp();
        assertThrows("getProductById throws when not found", ProductNotFoundException.class, () -> {
            service.getProductById(999L);
        });
    }

    private void test_getAllProducts_returnsSorted() {
        setUp();
        service.createProduct(sampleProduct("FAS-0002", "Zulu Washer"));
        service.createProduct(sampleProduct("FAS-0001", "Alpha Bolt"));
        List<Product> all = service.getAllProducts();
        assertEquals("getAllProducts returns sorted by name", "Alpha Bolt", all.get(0).getName());
    }

    private void test_updateProduct_updatesFields() {
        setUp();
        Product created = service.createProduct(sampleProduct("FAS-0001", "Old Name"));
        Product updated = sampleProduct("FAS-0001", "New Name");
        updated.setUnitPrice(25.00);
        Product result = service.updateProduct(created.getId(), updated);
        assertEquals("updateProduct changes name", "New Name", result.getName());
        assertEquals("updateProduct changes price", 25.00, result.getUnitPrice());
    }

    private void test_updateProduct_rejectsSkuConflict() {
        setUp();
        service.createProduct(sampleProduct("FAS-0001", "Bolt A"));
        Product second = service.createProduct(sampleProduct("FAS-0002", "Bolt B"));
        Product conflict = sampleProduct("FAS-0001", "Bolt B Updated");
        assertThrows("updateProduct rejects SKU conflict", DuplicateSkuException.class, () -> {
            service.updateProduct(second.getId(), conflict);
        });
    }

    private void test_deleteProduct_removesProduct() {
        setUp();
        Product created = service.createProduct(sampleProduct("FAS-0001", "Test"));
        service.deleteProduct(created.getId());
        assertThrows("deleteProduct removes product", ProductNotFoundException.class, () -> {
            service.getProductById(created.getId());
        });
    }

    private void test_deleteProduct_throwsWhenNotFound() {
        setUp();
        assertThrows("deleteProduct throws when not found", ProductNotFoundException.class, () -> {
            service.deleteProduct(999L);
        });
    }

    // ── Query Tests ─────────────────────────────────────────────────

    private void test_searchProducts_findsByName() {
        setUp();
        service.createProduct(sampleProduct("FAS-0001", "Hex Cap Screw"));
        service.createProduct(sampleProduct("FAS-0002", "Lock Nut"));
        List<Product> results = service.searchProducts("hex");
        assertEquals("searchProducts finds by name", 1, results.size());
    }

    private void test_searchProducts_findsBySku() {
        setUp();
        service.createProduct(sampleProduct("FAS-0001", "Bolt A"));
        service.createProduct(sampleProduct("CUT-2001", "Drill Bit"));
        List<Product> results = service.searchProducts("CUT");
        assertEquals("searchProducts finds by SKU", 1, results.size());
    }

    private void test_getLowStockProducts_findsCorrectProducts() {
        setUp();
        Product ok = sampleProduct("FAS-0001", "Well Stocked");
        ok.setQuantityOnHand(100);
        ok.setReorderPoint(25);
        service.createProduct(ok);

        Product low = sampleProduct("FAS-0002", "Low Stock Item");
        low.setQuantityOnHand(10);
        low.setReorderPoint(50);
        service.createProduct(low);

        List<Product> lowStock = service.getLowStockProducts();
        assertEquals("getLowStockProducts finds only low stock items", 1, lowStock.size());
        assertEquals("getLowStockProducts returns correct product", "Low Stock Item", lowStock.get(0).getName());
    }

    // ── Analytics Tests ─────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void test_getInventorySummary_calculatesCorrectly() {
        setUp();
        Product a = sampleProduct("FAS-0001", "Product A");
        a.setUnitPrice(10.00);
        a.setQuantityOnHand(100);
        service.createProduct(a);

        Product b = sampleProduct("CUT-0001", "Product B");
        b.setCategory("Cutting Tools");
        b.setUnitPrice(20.00);
        b.setQuantityOnHand(50);
        service.createProduct(b);

        Map<String, Object> summary = service.getInventorySummary();
        assertEquals("summary totalProducts", 2, summary.get("totalProducts"));
        assertEquals("summary totalInventoryValue", 2000.0, summary.get("totalInventoryValue"));
    }

    // ── Assertion Helpers ───────────────────────────────────────────

    private void assertEquals(String label, Object expected, Object actual) {
        if (expected.equals(actual)) {
            System.out.println("  ✓ " + label);
            passed++;
        } else {
            System.out.println("  ✗ " + label + " — expected: " + expected + ", got: " + actual);
            failed++;
        }
    }

    private void assertNotNull(String label, Object value) {
        if (value != null) {
            System.out.println("  ✓ " + label);
            passed++;
        } else {
            System.out.println("  ✗ " + label + " — expected non-null");
            failed++;
        }
    }

    private void assertThrows(String label, Class<? extends Exception> expected, Runnable action) {
        try {
            action.run();
            System.out.println("  ✗ " + label + " — expected " + expected.getSimpleName() + " but none thrown");
            failed++;
        } catch (Exception e) {
            if (expected.isInstance(e)) {
                System.out.println("  ✓ " + label);
                passed++;
            } else {
                System.out.println("  ✗ " + label + " — expected " + expected.getSimpleName() + " but got " + e.getClass().getSimpleName());
                failed++;
            }
        }
    }
}
