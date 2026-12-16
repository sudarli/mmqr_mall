# MMQR Mall — QR Merchant Flow

## Tech Stack
- **Backend:** Java 8, Spring Boot 2.7.18, Spring Data JPA, Maven (`mvnw.cmd`)
- **Database:** PostgreSQL (`mmqr_mall`)
- **Frontend:** Angular (`http://localhost:4200`)

## 1. Database Setup
1. Open PostgreSQL (pgAdmin 4 or `psql`) and create database `mmqr_mall`.
2. Create tables (`category`, `product`, `customer_order`) and insert seed data.
3. Verify database URL, username, and password in:
   `backend/demo/demo/src/main/resources/application.properties`

## 2. Run Backend (`http://localhost:8080`)
```powershell
cd C:\Users\Asus Zenbook\Documents\GitHub\mmqr_mall\backend\demo\demo
.\mvnw.cmd clean spring-boot:run

## 3. API Endpoints

### Create Order (`POST /api/orders`)
- **URL:** `http://localhost:8080/api/orders`
- **Method:** `POST`
- **Request Body:**
```json
{
  "productId": 1,
  "amountMmk": 15000,
  "email": "test@example.com",
  "country": "Myanmar",
  "termsAccepted": true
  ```
  - **Response (`201 Created`):** Returns the saved `CustomerOrder` JSON object (`id`, `product`, `amountMmk`, `email`, `country`, `termsAccepted`, `status`, `createdAt`).
}