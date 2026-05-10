# Frontend Demos

Two React-based dashboards that simulate the Java backend for interactive demos.

## inventory-dashboard.jsx

Grid/table view with full CRUD operations. Features:
- Search by name or SKU
- Category filtering with toggle buttons
- Grid and table view switching
- Add/edit/delete products with modals
- Low stock alerts with amber badges
- Toast notifications

## inventory-manager.jsx

Full management console with three tabs:
- **Products** — sortable table with stock level bars, search, category/stock filters
- **Orders** — order management with status workflow (Pending → Processing → Shipped → Delivered)
- **Reports** — category value breakdown, top products, order analytics, reorder alerts

Both components include a simulated backend that mirrors the Java service layer's validation and business logic.

## Running

These are standalone React components. Drop either into any React environment (Create React App, Vite, Next.js, etc.) and render as a default export.
