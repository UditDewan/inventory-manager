package com.kimball.inventory.config;

import com.kimball.inventory.model.Product;
import com.kimball.inventory.service.ProductService;

/**
 * Seeds the repository with sample industrial supply products.
 * 
 * Data represents a realistic Kimball Midwest-style inventory
 * spanning fasteners, cutting tools, safety equipment, lubricants,
 * electrical supplies, and abrasives.
 */
public class DataSeeder {

    private final ProductService service;

    public DataSeeder(ProductService service) {
        this.service = service;
    }

    /**
     * Loads 16 sample products across 6 categories.
     * Some products are deliberately set at or below their reorder point
     * to demonstrate the low-stock alert system.
     */
    public void seed() {
        // Fasteners
        service.createProduct(new Product("FAS-1001", "Hex Cap Screw 1/4-20 x 1\"", "Fasteners",
                "Grade 5 zinc-plated hex cap screw. Box of 100.", 12.49, 2500, 500, "A-101"));
        service.createProduct(new Product("FAS-1002", "Lock Nut Nylon Insert 3/8-16", "Fasteners",
                "Zinc-plated nylon insert lock nut. Box of 50.", 8.99, 1800, 400, "A-102"));
        service.createProduct(new Product("FAS-1003", "Flat Washer SAE 5/16\"", "Fasteners",
                "Zinc-plated SAE flat washer. Box of 100.", 5.29, 3200, 600, "A-103"));

        // Cutting Tools
        service.createProduct(new Product("CUT-2001", "Cobalt Drill Bit Set 1/16-1/2", "Cutting Tools",
                "29-piece cobalt drill bit set in metal index.", 89.95, 150, 30, "B-201"));
        service.createProduct(new Product("CUT-2002", "Bi-Metal Hole Saw Kit", "Cutting Tools",
                "13-piece bi-metal hole saw kit with arbors.", 74.50, 85, 20, "B-202"));
        service.createProduct(new Product("CUT-2003", "Carbide Burr Set 10pc", "Cutting Tools",
                "Double-cut carbide burr set for deburring.", 45.99, 12, 25, "B-203"));

        // Safety
        service.createProduct(new Product("SAF-3001", "Nitrile Gloves Large Box/100", "Safety",
                "Powder-free disposable nitrile gloves. 4 mil.", 14.99, 800, 200, "C-301"));
        service.createProduct(new Product("SAF-3002", "Safety Glasses Clear Anti-Fog", "Safety",
                "ANSI Z87.1+ rated clear safety glasses.", 6.49, 45, 100, "C-302"));
        service.createProduct(new Product("SAF-3003", "Hearing Protection NRR 32dB", "Safety",
                "Over-the-head earmuff hearing protector.", 22.95, 320, 75, "C-303"));

        // Lubricants
        service.createProduct(new Product("LUB-4001", "Penetrating Oil 11oz Aerosol", "Lubricants",
                "Fast-acting penetrating oil.", 9.49, 600, 150, "D-401"));
        service.createProduct(new Product("LUB-4002", "White Lithium Grease 14oz", "Lubricants",
                "Multi-purpose white lithium grease cartridge.", 7.99, 10, 100, "D-402"));
        service.createProduct(new Product("LUB-4003", "Thread Sealant Tape 1/2x520", "Lubricants",
                "PTFE thread sealant tape. Pack of 10.", 11.49, 450, 100, "D-403"));

        // Electrical
        service.createProduct(new Product("ELE-5001", "Wire Terminal Assortment Kit", "Electrical",
                "175-piece insulated wire terminal assortment.", 29.95, 200, 50, "E-501"));
        service.createProduct(new Product("ELE-5002", "Cable Tie 8\" Black 100-Pack", "Electrical",
                "UV-resistant nylon cable ties.", 4.99, 1500, 300, "E-502"));

        // Abrasives
        service.createProduct(new Product("ABR-6001", "Flap Disc 4.5\" 60-Grit", "Abrasives",
                "Zirconia alumina flap disc.", 6.79, 5, 50, "F-601"));
        service.createProduct(new Product("ABR-6002", "Cut-Off Wheel 4.5\" x .045\"", "Abrasives",
                "Type 27 aluminum oxide cutting wheel. 25pk.", 18.99, 280, 60, "F-602"));

        System.out.println("[INFO] DataSeeder: loaded 16 products across 6 categories");
    }
}
