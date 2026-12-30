# MMQR Mall — Complete Flow

Combined MMQR mall application: Mall (catalog, products, order creation) + QR payment (MMQR generation, payment confirmation, PIN delivery). MMK currency, sample data only.

## Prerequisites

- JDK 8+, Maven 3.6+
- Node.js 18+
- PostgreSQL with database `mmqr_mall1`

## Backend

```bash
cd backend
mvn spring-boot:run     # http://localhost:8081
```

Spring Boot 2.7.x / Java 8. Flyway creates `category`, `product`, `customer_order`, `payment`, and `pin_delivery` tables on first start. Seeds 2 categories + 5 products (1 out of stock). QR images are generated with ZXing (Java 8).

QR payload format:
`MMQR|v1|order=<id>|product=<id>|amount=<mmk>|ts=<timestamp>|n=<nonce>`
— unique per order.

### API paths

|| Method | Path | Purpose |
||---|---|---|
|| GET | `/api/categories` | List categories |
|| GET | `/api/products?search=` | List products; `search` filters name, category, description |
|| GET | `/api/products/{id}` | Get one product (404 if missing) |
|| POST | `/api/orders` | Create a DRAFT order — body `{productId, email, country, termsAccepted}`; 400 on bad email/terms, 409 if out of stock |
|| GET | `/api/orders/{orderId}` | Order + payment status + PIN records |
|| GET | `/api/orders/{orderId}/qr` | Dynamic MMQR PNG (`image/png`) |
|| POST | `/api/orders/{orderId}/payment/confirm` | Mark PAID, write PIN row (`RECORDED`); `?simulateFailure=true` demos a failure |
|| POST | `/api/orders/{orderId}/payment/fail` | Mark payment FAILED, order stays unpaid |
|| POST | `/api/orders/{orderId}/payment/cancel` | Mark payment CANCELLED, order stays unpaid |

Example:

```powershell
# Mall flow
curl "http://localhost:8081/api/products?search=mahar"
curl -X POST http://localhost:8081/api/orders `
  -H "Content-Type: application/json" `
  -d '{"productId":1,"email":"aung@mail.com","country":"Myanmar","termsAccepted":true}'
# -> {"id":1,"status":"DRAFT",...}

# QR payment flow
curl -o qr.png http://localhost:8081/api/orders/1/qr
curl -X POST http://localhost:8081/api/orders/1/payment/confirm
curl http://localhost:8081/api/orders/1   # status PAID + pin record
```

## Frontend

```bash
cd frontend
npm install
npm start        # ng serve -> http://localhost:4200
```

The UI calls the backend on port 8081.

### Routes

|| Route | Screen |
||---|---|
|| `/` | Mall — search, Game Pin / Mahar Pin groups, MMK prices, out-of-stock label, Buy Now |
|| `/product/:id` | Product details — country dropdown (default Myanmar), MMQR method, order summary, terms checkbox + email dialog |
|| `/orders/:orderId/confirm` | Review product/amount/email → Pay with MMQR |
|| `/orders/:orderId/qr` | Dynamic MMQR PNG + order summary; Confirm Payment / Simulate Failed / Cancel |

## Demo path

1. Browse Mall → Select product → Accept terms → Enter email → Creates DRAFT order.
2. Redirect to `/orders/{id}/confirm` → Review order details.
3. Click "Pay with MMQR" → Redirect to `/orders/{id}/qr` → QR screen shows the code.
4. Confirm Payment → order `PAID`, `payment` row `PAID`, `pin_delivery` row `RECORDED`.
5. Cancel or Simulate Failed leaves the order unpaid; paid orders reject the QR/confirm endpoints with 409.
