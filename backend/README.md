# Moorthys Kitchen Backend

Spring Boot 4.2 backend for menu management, authentication, customer orders, and Stripe payments.

## Requirements

- Java 17
- Oracle Database
- Oracle service `XEPDB1`

## Environment variables

```powershell
$env:DB_PASSWORD="your-oracle-password"
$env:JWT_SECRET="base64-encoded-32-byte-or-longer-secret"
$env:MAIL_USERNAME="your-smtp-user"
$env:MAIL_PASSWORD="your-smtp-password"
$env:STRIPE_SECRET_KEY="sk_test_or_sk_live_key"
$env:STRIPE_SUCCESS_URL="http://localhost:4200/?payment=success"
$env:STRIPE_CANCEL_URL="http://localhost:4200/?payment=cancelled"
```

## Database

Run `src/main/resources/sql/menu-schema-oracle.sql` in Oracle SQL Developer or SQLcl.
JPA is configured with `spring.jpa.hibernate.ddl-auto=update` and will also update entity tables at startup.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`.

## Main APIs

- `GET /api/menu/database`
- `POST /api/menu`
- `PUT /api/menu/{id}`
- `DELETE /api/menu/{id}`
- `POST /api/orders`
- `GET /api/orders/{id}/payment-status`
- `GET /api/admin/orders`
- `PATCH /api/admin/orders/{id}/status`
