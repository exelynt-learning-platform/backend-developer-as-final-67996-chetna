# Resource Booking System

REST API built with Spring Boot 3, Java 17, PostgreSQL, JPA/Hibernate, Spring Security, JWT, and OpenAPI.

## Setup

1. Create a PostgreSQL database named `booking_db`.
2. Set `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` in `src/main/resources/application.properties`, or provide the matching environment-backed values in your deployment configuration.
3. Set `JWT_SECRET` to a secure value of at least 32 bytes. The application fails during startup when it is missing or too short.
4. Start the application with `mvn spring-boot:run`.

The schema is created/updated by Hibernate with `spring.jpa.hibernate.ddl-auto=update`. Account seeding is disabled by default. To seed BCrypt-protected accounts, set all four `SEED_*` environment variables explicitly before startup.

| Role | Username | Password |
| --- | --- | --- |
| ADMIN | `SEED_ADMIN_USERNAME` | `SEED_ADMIN_PASSWORD` |
| USER | `SEED_USER_USERNAME` | `SEED_USER_PASSWORD` |

Never use predictable credentials in production.

## API

Authenticate with `POST /auth/login`:

```json
{"username":"user","password":"user123"}
```

Send the returned token as `Authorization: Bearer <token>`.

- `GET /resources` and `GET /resources/{id}` are available to both roles.
- `POST`, `PUT`, and `DELETE /resources/**` are ADMIN-only.
- `POST /reservations` creates a reservation for the JWT user; the request cannot choose an owner.
- `GET /reservations` returns only the current user's reservations for USER and all reservations for ADMIN.
- `PUT` and `DELETE /reservations/{id}` are ADMIN-only.
- Reservation listing supports `status`, `minPrice`, `maxPrice`, `page`, `size`, and `sort`, for example `sort=price,desc`.

Reservation status values are `PENDING`, `CONFIRMED`, and `CANCELLED`. `endTime` must be after `startTime`, and prices use decimal values.

## Documentation

After startup, Swagger UI is available at `http://localhost:8080/swagger-ui.html` and the OpenAPI document at `http://localhost:8080/api-docs`.
