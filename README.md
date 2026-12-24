# MMQR Mall — QR

Payment side of the MMQR mall assignment: dynamic MMQR code, confirm &
pay, cancel/fail outcomes, PIN record. MMK currency, sample data only.

## Prerequisites

- JDK 8+, Maven 3.6+
- Node.js 18+
- PostgreSQL with database `mall` (shared with the Mall app)

## Backend

```bash
cd backend
mvn spring-boot:run     # http://localhost:8080
```

Spring Boot 2.7.x / Java 8. Flyway creates `payment` and `pin_delivery`
on first start (baselined onto the existing schema). `customer_order`
and `product` belong to the Mall app — this service only reads them and
updates `customer_order.status` to `PAID` on confirm. QR images are
generated with ZXing (Java 8).

QR payload format:
`MMQR|v1|order=<id>|product=<id>|amount=<mmk>|ts=<timestamp>|n=<nonce>`
— unique per order.

### API paths

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/orders/{orderId}` | Order + payment status + PIN records |
| GET | `/api/orders/{orderId}/qr` | Dynamic MMQR PNG (`image/png`) |
| POST | `/api/orders/{orderId}/payment/confirm` | Mark PAID, write PIN row (`RECORDED`); `?simulateFailure=true` demos a failure |
| POST | `/api/orders/{orderId}/payment/fail` | Mark payment FAILED, order stays unpaid |
| POST | `/api/orders/{orderId}/payment/cancel` | Mark payment CANCELLED, order stays unpaid |

Example:

```powershell
curl -o qr.png http://localhost:8080/api/orders/1/qr
curl -X POST http://localhost:8080/api/orders/1/payment/confirm
curl http://localhost:8080/api/orders/1   # status PAID + pin record
```

## Frontend

```bash
cd frontend
npm install
npm start        # ng serve -> http://localhost:4200, proxies /api -> :8080
```

Note: the Mall app also defaults to port 4200 — run one at a time or use
`ng serve --port 4201` for one of them.

### Routes

| Route | Screen |
|---|---|
| `/orders/:orderId/confirm` | Review product/amount/email → Pay with MMQR |
| `/orders/:orderId/qr` | Dynamic MMQR PNG + order summary; Confirm Payment / Simulate Failed / Cancel |
| `/` | Stub page linking to the Mall app |

Success/failed pages and the PIN record display are the next milestone.

## Demo path

1. Mall app creates a DRAFT order (`POST /api/orders` on :8081).
2. Open `http://localhost:4200/orders/{id}/confirm` here.
3. Review → Pay with MMQR → QR screen shows the code.
4. Confirm Payment → order `PAID`, `payment` row `PAID`, `pin_delivery`
   row `RECORDED`.
5. Cancel or Simulate Failed leaves the order unpaid; paid orders reject
   the QR/confirm endpoints with 409.
