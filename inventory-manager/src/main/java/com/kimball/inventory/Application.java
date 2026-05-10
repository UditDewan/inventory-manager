package com.kimball.inventory;

import com.kimball.inventory.config.DataSeeder;
import com.kimball.inventory.controller.ProductController;
import com.kimball.inventory.repository.InMemoryProductRepository;
import com.kimball.inventory.repository.ProductRepository;
import com.kimball.inventory.service.ProductService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * Application entry point.
 * 
 * Bootstraps the HTTP server, wires up the layered architecture
 * (Repository → Service → Controller), seeds sample data, and
 * starts listening on port 8080.
 * 
 * No frameworks required — demonstrates that clean architecture
 * is a design decision, not a framework feature.
 */
public class Application {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        // Wire up layers (manual dependency injection)
        ProductRepository repository = new InMemoryProductRepository();
        ProductService service = new ProductService(repository);
        ProductController controller = new ProductController(service);

        // Seed sample data
        DataSeeder seeder = new DataSeeder(service);
        seeder.seed();

        // Start HTTP server
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/products", controller);
        server.setExecutor(null); // default executor
        server.start();

        System.out.println("[INFO] Starting Inventory Manager on port " + PORT);
        System.out.println("[INFO] Server ready — http://localhost:" + PORT + "/api/products");
        System.out.println("[INFO] Press Ctrl+C to stop");
    }
}
