# MMQR Mall — Mall

Shop side of the MMQR mall assignment: Game Pin & Mahar Pin products,
MMK currency, sample data only.

## Prerequisites

- JDK 8+, Maven 3.6+
- Node.js 18+
- PostgreSQL with database `mall` (shared with the QR payment app)

## Backend

```bash
cd backend
mvn spring-boot:run     # http://localhost:8081
```

Spring Boot 2.7.x / Java 8. Flyway creates `category`, `product`, and
`customer_order` on first start and seeds 2 categories + 5 products
(1 out of stock). Uses its own Flyway history table
(`flyway_schema_history_p1`) so it does not clash with the QR app on the
shared database.

### API paths

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/categories` | List categories |
| GET | `/api/products?search=` | List products; `search` filters name, category, description |
| GET | `/api/products/{id}` | Get one product (404 if missing) |
| POST | `/api/orders` | Create a DRAFT order — body `{productId, email, country, termsAccepted}`; 400 on bad email/terms, 409 if out of stock |

Example:

```powershell
curl "http://localhost:8081/api/products?search=mahar"
curl -X POST http://localhost:8081/api/orders `
  -H "Content-Type: application/json" `
  -d '{"productId":1,"email":"aung@mail.com","country":"Myanmar","termsAccepted":true}'
# -> {"id":1,"status":"DRAFT",...} — pass the id to the QR app's /orders/{id}/confirm
```

## Frontend

```bash
cd frontend
npm install
npm start        # ng serve -> http://localhost:4200
```

The UI calls the backend on port 8081 via `CatalogService`. If the
backend is down, the mall shows "Could not load products."

### Routes

| Route | Screen |
|---|---|
| `/` | Mall — search, Game Pin / Mahar Pin groups, MMK prices, out-of-stock label, Buy Now |
| `/product/:id` | Product details — country dropdown (default Myanmar), MMQR method, order summary, terms checkbox |

The email dialog → DRAFT order step routes to the QR app's
`/orders/{orderId}/confirm` screen once it is built.
