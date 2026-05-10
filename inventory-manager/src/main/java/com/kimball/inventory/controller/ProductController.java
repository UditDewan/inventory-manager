package com.kimball.inventory.controller;

import com.kimball.inventory.exception.DuplicateSkuException;
import com.kimball.inventory.exception.ProductNotFoundException;
import com.kimball.inventory.model.Product;
import com.kimball.inventory.service.ProductService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * REST controller for the Product API.
 * 
 * Handles HTTP routing, JSON serialization/deserialization, CORS headers,
 * and maps domain exceptions to appropriate HTTP status codes.
 * 
 * This is a thin layer — all business logic lives in {@link ProductService}.
 */
public class ProductController implements HttpHandler {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS headers for frontend access
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, PATCH, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Content-Type", "application/json");

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.equals("/api/products") && "GET".equals(method)) {
                handleGetAll(exchange);
            } else if (path.equals("/api/products") && "POST".equals(method)) {
                handleCreate(exchange);
            } else if (path.matches("/api/products/\\d+") && "GET".equals(method)) {
                handleGetById(exchange, extractId(path));
            } else if (path.matches("/api/products/\\d+") && "PUT".equals(method)) {
                handleUpdate(exchange, extractId(path));
            } else if (path.matches("/api/products/\\d+") && "DELETE".equals(method)) {
                handleDelete(exchange, extractId(path));
            } else if (path.matches("/api/products/\\d+/stock") && "PATCH".equals(method)) {
                handleStockAdjust(exchange, extractId(path));
            } else if (path.equals("/api/products/search") && "GET".equals(method)) {
                handleSearch(exchange);
            } else if (path.equals("/api/products/low-stock") && "GET".equals(method)) {
                handleLowStock(exchange);
            } else if (path.equals("/api/products/categories") && "GET".equals(method)) {
                handleCategories(exchange);
            } else if (path.equals("/api/products/summary") && "GET".equals(method)) {
                handleSummary(exchange);
            } else {
                sendError(exchange, 404, "Endpoint not found");
            }
        } catch (ProductNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (DuplicateSkuException e) {
            sendError(exchange, 409, e.getMessage());
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            sendError(exchange, 500, "Internal server error: " + e.getMessage());
        }
    }

    // ── Route Handlers ──────────────────────────────────────────────

    private void handleGetAll(HttpExchange exchange) throws IOException {
        List<Product> products = service.getAllProducts();
        sendJson(exchange, 200, toJsonArray(products));
    }

    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        Product product = service.getProductById(id);
        sendJson(exchange, 200, toJson(product));
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        Product product = parseProduct(exchange);
        Product created = service.createProduct(product);
        sendJson(exchange, 201, toJson(created));
    }

    private void handleUpdate(HttpExchange exchange, Long id) throws IOException {
        Product product = parseProduct(exchange);
        Product updated = service.updateProduct(id, product);
        sendJson(exchange, 200, toJson(updated));
    }

    private void handleDelete(HttpExchange exchange, Long id) throws IOException {
        service.deleteProduct(id);
        sendJson(exchange, 204, "");
    }

    private void handleStockAdjust(HttpExchange exchange, Long id) throws IOException {
        String body = readBody(exchange);
        int delta = Integer.parseInt(extractJsonValue(body, "delta"));
        Product updated = service.adjustStock(id, delta);
        sendJson(exchange, 200, toJson(updated));
    }

    private void handleSearch(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String q = "";
        if (query != null) {
            for (String param : query.split("&")) {
                if (param.startsWith("q=")) {
                    q = java.net.URLDecoder.decode(param.substring(2), StandardCharsets.UTF_8);
                }
            }
        }
        List<Product> results = service.searchProducts(q);
        sendJson(exchange, 200, toJsonArray(results));
    }

    private void handleLowStock(HttpExchange exchange) throws IOException {
        List<Product> products = service.getLowStockProducts();
        sendJson(exchange, 200, toJsonArray(products));
    }

    private void handleCategories(HttpExchange exchange) throws IOException {
        List<String> categories = service.getCategories();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < categories.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escapeJson(categories.get(i))).append("\"");
        }
        sb.append("]");
        sendJson(exchange, 200, sb.toString());
    }

    private void handleSummary(HttpExchange exchange) throws IOException {
        Map<String, Object> summary = service.getInventorySummary();
        sendJson(exchange, 200, toJsonMap(summary));
    }

    // ── JSON Helpers (minimal, no external dependencies) ────────────

    private Product parseProduct(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);
        Product p = new Product();
        p.setSku(extractJsonValue(body, "sku"));
        p.setName(extractJsonValue(body, "name"));
        p.setCategory(extractJsonValue(body, "category"));
        p.setDescription(extractJsonValue(body, "description"));

        String price = extractJsonValue(body, "unitPrice");
        if (price != null && !price.isEmpty()) {
            p.setUnitPrice(Double.parseDouble(price));
        }

        String qty = extractJsonValue(body, "quantityOnHand");
        if (qty != null && !qty.isEmpty()) {
            p.setQuantityOnHand(Integer.parseInt(qty));
        }

        String reorder = extractJsonValue(body, "reorderPoint");
        if (reorder != null && !reorder.isEmpty()) {
            p.setReorderPoint(Integer.parseInt(reorder));
        }

        p.setWarehouseLocation(extractJsonValue(body, "warehouseLocation"));
        return p;
    }

    private String toJson(Product p) {
        return String.format(
            "{\"id\":%d,\"sku\":\"%s\",\"name\":\"%s\",\"category\":\"%s\"," +
            "\"description\":\"%s\",\"unitPrice\":%.2f,\"quantityOnHand\":%d," +
            "\"reorderPoint\":%d,\"warehouseLocation\":\"%s\",\"lowStock\":%b," +
            "\"inventoryValue\":%.2f,\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}",
            p.getId(), escapeJson(p.getSku()), escapeJson(p.getName()),
            escapeJson(p.getCategory()), escapeJson(p.getDescription() != null ? p.getDescription() : ""),
            p.getUnitPrice(), p.getQuantityOnHand(), p.getReorderPoint(),
            escapeJson(p.getWarehouseLocation() != null ? p.getWarehouseLocation() : ""),
            p.isLowStock(), p.getInventoryValue(),
            p.getCreatedAt(), p.getUpdatedAt()
        );
    }

    private String toJsonArray(List<Product> products) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < products.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(products.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private String toJsonMap(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (i++ > 0) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":");
            Object val = entry.getValue();
            if (val instanceof Map) {
                sb.append(toJsonMap((Map<String, Object>) val));
            } else if (val instanceof Number) {
                sb.append(val);
            } else {
                sb.append("\"").append(escapeJson(val.toString())).append("\"");
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return "";
        int colonIdx = json.indexOf(':', idx + search.length());
        if (colonIdx == -1) return "";
        int start = colonIdx + 1;
        while (start < json.length() && json.charAt(start) == ' ') start++;
        if (start >= json.length()) return "";
        if (json.charAt(start) == '"') {
            int end = json.indexOf('"', start + 1);
            return end == -1 ? "" : json.substring(start + 1, end);
        } else {
            int end = start;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
            return json.substring(start, end).trim();
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    // ── HTTP Helpers ────────────────────────────────────────────────

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        if (json.isEmpty()) {
            exchange.sendResponseHeaders(status, -1);
        } else {
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        String json = "{\"error\":\"" + escapeJson(message) + "\",\"status\":" + status + "}";
        sendJson(exchange, status, json);
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Long extractId(String path) {
        String[] parts = path.split("/");
        // /api/products/{id} or /api/products/{id}/stock
        return Long.parseLong(parts[3]);
    }
}
