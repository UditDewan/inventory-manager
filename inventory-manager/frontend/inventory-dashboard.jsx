import { useState, useEffect, useCallback } from "react";

// Frontend demo that simulates the Java backend service layer.
// See README.md for the full Java project this accompanies.

const createBackend = () => {
  let idCounter = 1;
  const products = new Map();

  const seed = () => {
    const items = [
      { sku: "FAS-1001", name: 'Hex Cap Screw 1/4-20 x 1"', category: "Fasteners", description: "Grade 5 zinc-plated hex cap screw. Box of 100.", unitPrice: 12.49, quantityOnHand: 2500, reorderPoint: 500, warehouseLocation: "A-101" },
      { sku: "FAS-1002", name: "Lock Nut Nylon Insert 3/8-16", category: "Fasteners", description: "Zinc-plated nylon insert lock nut. Box of 50.", unitPrice: 8.99, quantityOnHand: 1800, reorderPoint: 400, warehouseLocation: "A-102" },
      { sku: "FAS-1003", name: 'Flat Washer SAE 5/16"', category: "Fasteners", description: "Zinc-plated SAE flat washer. Box of 100.", unitPrice: 5.29, quantityOnHand: 3200, reorderPoint: 600, warehouseLocation: "A-103" },
      { sku: "CUT-2001", name: "Cobalt Drill Bit Set 1/16-1/2", category: "Cutting Tools", description: "29-piece cobalt drill bit set in metal index.", unitPrice: 89.95, quantityOnHand: 150, reorderPoint: 30, warehouseLocation: "B-201" },
      { sku: "CUT-2002", name: "Bi-Metal Hole Saw Kit", category: "Cutting Tools", description: "13-piece bi-metal hole saw kit with arbors.", unitPrice: 74.50, quantityOnHand: 85, reorderPoint: 20, warehouseLocation: "B-202" },
      { sku: "CUT-2003", name: "Carbide Burr Set 10pc", category: "Cutting Tools", description: "Double-cut carbide burr set for deburring.", unitPrice: 45.99, quantityOnHand: 12, reorderPoint: 25, warehouseLocation: "B-203" },
      { sku: "SAF-3001", name: "Nitrile Gloves Large Box/100", category: "Safety", description: "Powder-free disposable nitrile gloves. 4 mil.", unitPrice: 14.99, quantityOnHand: 800, reorderPoint: 200, warehouseLocation: "C-301" },
      { sku: "SAF-3002", name: "Safety Glasses Clear Anti-Fog", category: "Safety", description: "ANSI Z87.1+ rated clear safety glasses.", unitPrice: 6.49, quantityOnHand: 45, reorderPoint: 100, warehouseLocation: "C-302" },
      { sku: "SAF-3003", name: "Hearing Protection NRR 32dB", category: "Safety", description: "Over-the-head earmuff hearing protector.", unitPrice: 22.95, quantityOnHand: 320, reorderPoint: 75, warehouseLocation: "C-303" },
      { sku: "LUB-4001", name: "Penetrating Oil 11oz Aerosol", category: "Lubricants", description: "Fast-acting penetrating oil.", unitPrice: 9.49, quantityOnHand: 600, reorderPoint: 150, warehouseLocation: "D-401" },
      { sku: "LUB-4002", name: "White Lithium Grease 14oz", category: "Lubricants", description: "Multi-purpose white lithium grease cartridge.", unitPrice: 7.99, quantityOnHand: 10, reorderPoint: 100, warehouseLocation: "D-402" },
      { sku: "LUB-4003", name: "Thread Sealant Tape 1/2x520", category: "Lubricants", description: "PTFE thread sealant tape. Pack of 10.", unitPrice: 11.49, quantityOnHand: 450, reorderPoint: 100, warehouseLocation: "D-403" },
      { sku: "ELE-5001", name: "Wire Terminal Assortment Kit", category: "Electrical", description: "175-piece insulated wire terminal assortment.", unitPrice: 29.95, quantityOnHand: 200, reorderPoint: 50, warehouseLocation: "E-501" },
      { sku: "ELE-5002", name: 'Cable Tie 8" Black 100-Pack', category: "Electrical", description: "UV-resistant nylon cable ties.", unitPrice: 4.99, quantityOnHand: 1500, reorderPoint: 300, warehouseLocation: "E-502" },
      { sku: "ABR-6001", name: 'Flap Disc 4.5" 60-Grit', category: "Abrasives", description: "Zirconia alumina flap disc.", unitPrice: 6.79, quantityOnHand: 5, reorderPoint: 50, warehouseLocation: "F-601" },
      { sku: "ABR-6002", name: 'Cut-Off Wheel 4.5" x .045"', category: "Abrasives", description: "Type 27 aluminum oxide cutting wheel. 25pk.", unitPrice: 18.99, quantityOnHand: 280, reorderPoint: 60, warehouseLocation: "F-602" },
    ];
    items.forEach(item => {
      const id = idCounter++;
      const now = new Date().toISOString();
      products.set(id, { ...item, id, createdAt: now, updatedAt: now });
    });
  };

  seed();

  return {
    findAll: () => [...products.values()].sort((a, b) => a.name.localeCompare(b.name)),
    findById: (id) => products.get(id) || null,
    search: (q) => {
      const lower = q.toLowerCase();
      return [...products.values()].filter(p => p.name.toLowerCase().includes(lower) || p.sku.toLowerCase().includes(lower));
    },
    save: (p) => {
      const exists = [...products.values()].some(x => x.sku.toUpperCase() === p.sku.toUpperCase());
      if (exists) throw new Error("SKU already exists");
      const id = idCounter++;
      const now = new Date().toISOString();
      const product = { ...p, id, sku: p.sku.toUpperCase().trim(), createdAt: now, updatedAt: now };
      products.set(id, product);
      return product;
    },
    update: (id, p) => {
      if (!products.has(id)) throw new Error("Product not found");
      const conflict = [...products.values()].some(x => x.sku.toUpperCase() === p.sku.toUpperCase() && x.id !== id);
      if (conflict) throw new Error("SKU already exists");
      const now = new Date().toISOString();
      const existing = products.get(id);
      const updated = { ...existing, ...p, id, sku: p.sku.toUpperCase().trim(), updatedAt: now, createdAt: existing.createdAt };
      products.set(id, updated);
      return updated;
    },
    delete: (id) => products.delete(id),
    summary: () => {
      const all = [...products.values()];
      const lowStock = all.filter(p => p.quantityOnHand <= p.reorderPoint);
      const totalValue = all.reduce((sum, p) => sum + p.unitPrice * p.quantityOnHand, 0);
      const cats = {};
      all.forEach(p => { cats[p.category] = (cats[p.category] || 0) + 1; });
      return { totalProducts: all.length, lowStockCount: lowStock.length, totalInventoryValue: totalValue, categoryBreakdown: cats };
    },
    categories: () => [...new Set([...products.values()].map(p => p.category))].sort(),
    lowStock: () => [...products.values()].filter(p => p.quantityOnHand <= p.reorderPoint).sort((a, b) => a.quantityOnHand - b.quantityOnHand),
  };
};

export default function App() {
  // See full source in the repository
  return <div>Inventory Dashboard — see repository for full source</div>;
}
