# Translink — Backend API (translink-be)

Production-grade **Java 21 + Spring Boot 3.3.x** REST API backend for the Translink Fleet Management System, built exclusively with **Maven** (`pom.xml` + Maven Wrapper).

- **Architecture:** Spring Boot Web + Spring Security (Stateless JWT + RBAC) + Spring Data JPA + **PostgreSQL (Neon, serverless)** + Jackson + Bean Validation.
- **Port:** `4000` (matches frontend dev proxy).
- **Configuration:** Exclusively configured via `src/main/resources/application.yml` (NO `.env` files used).

## Run the Backend

### Linux / macOS / WSL / Git Bash
```bash
cd translink-be
./mvnw spring-boot:run
```

### Windows (cmd / PowerShell)
```cmd
cd translink-be
mvnw.cmd spring-boot:run
```

### Run the packaged JAR
```bash
cd translink-be
./mvnw clean package -DskipTests
java -jar target/translink-be-0.1.0.jar
```

The API starts on **http://localhost:4000**. First boot connects to Neon, auto-creates the schema
(`ddl-auto: update`), then runs `DataSeeder` — expect ~90s against a cold Neon endpoint. Wait for
this log line before calling the API:

```
Translink data seeder completed successfully. Admin login: admin@fleet.local / Admin@123
```

Default Seeded Admin: **`admin@fleet.local`** / **`Admin@123`** (Role: System Admin).

Smoke test:
```bash
curl -X POST http://localhost:4000/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@fleet.local","password":"Admin@123"}'
```

Run alongside the frontend (`cd translink-fe && npm run dev`, port `5173`), which proxies `/api`
to `:4000`. A 500 from `/api/v1/...` in the browser usually just means the backend is not up yet.

## Database — PostgreSQL (Neon)

Configured in `src/main/resources/application.yml`. Every value is env-overridable; the committed
defaults point at the shared Neon instance:

| Setting | Env var | Default |
| --- | --- | --- |
| JDBC URL | `DATABASE_URL` | `jdbc:postgresql://ep-icy-snow-a6u57fl9-pooler.us-west-2.aws.neon.tech/neondb?sslmode=require&channelBinding=require` |
| Username | `DATABASE_USERNAME` | `neondb_owner` |
| Password | `DATABASE_PASSWORD` | `npg_XS0QTJP1xeWH` |

Neon hands out a libpq URL; translating it to JDBC form means `postgresql://` → `jdbc:postgresql://`,
moving the inline `user:password@` credentials into `username`/`password`, and renaming
`channel_binding` to pgjdbc's camelCase `channelBinding`.

Override at runtime instead of editing the file:
```bash
export DATABASE_URL='jdbc:postgresql://<host>/<db>?sslmode=require'
export DATABASE_USERNAME='<user>'
export DATABASE_PASSWORD='<password>'
./mvnw spring-boot:run
```

> **Security:** the credentials above sit in plaintext in `application.yml`. Move them to env vars
> before initializing a git repo, or they land in its history permanently.

### Offline fallback (H2)

The old file-based H2 database is still wired up as a Spring profile, useful with no network:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
# or:  java -jar target/translink-be-0.1.0.jar --spring.profiles.active=h2
```

### Postgres portability notes

Two things had to change when moving off H2 — worth knowing before writing new queries:

1. **Nullable search params need an explicit cast.** `LOWER(CONCAT('%', :query, '%'))` leaves the
   parameter untyped, so Postgres resolves `||` to `bytea` and fails with
   `function lower(bytea) does not exist`. Write `CAST(:query AS string)`, as the seven
   `search*` repository queries now do.
2. **Avoid `@Lob` on `String` fields.** Hibernate maps it to a Postgres large-object OID, which
   breaks reads. Use `@Column(columnDefinition = "TEXT")` on its own — see `AuditLog`.

## Build & Test

```bash
cd translink-be
./mvnw clean compile
./mvnw test
./mvnw clean package
```

## Architecture Map

```
translink-be/
├── pom.xml
├── mvnw / mvnw.cmd / .mvn/
├── src/main/java/com/translink/api/
│   ├── TranslinkApplication.java
│   ├── config/       (SecurityConfig, WebConfig, AppProperties, JacksonConfig)
│   ├── security/     (JwtTokenProvider, JwtAuthenticationFilter, CustomUserDetailsService, UserPrincipal)
│   ├── model/        (JPA Entities: Tenant, User, Role, Permission, VehicleOwner, Vehicle, Driver, Trip, Expense, Wallet, Approvals, Notification, AuditLog)
│   ├── repository/   (Spring Data JPA Repositories)
│   ├── dto/          (ApiResponse envelope, Auth, Vehicles, Drivers, Owners, Trips, Expenses, Wallet, Approvals, Reports)
│   ├── exception/    (GlobalExceptionHandler, ApiException, ResourceNotFoundException, BadRequestException)
│   ├── service/      (Business logic & transactions: Auth, User, Owner, Driver, Vehicle, Trip, Expense, Wallet, Approval, Notification, Report, Audit)
│   ├── controller/   (REST API Endpoints: Auth, Users, Roles, Owners, Drivers, Vehicles, Trips, Expenses, Wallet, Approvals, Notifications, Reports, Audit, Health)
│   └── seeder/       (DataSeeder: seeds permissions, roles, admin user, sample masters)
└── src/main/resources/
    └── application.yml (Port 4000, Neon PostgreSQL datasource, `h2` fallback profile, JWT config, CORS)
```

## Key Architectural Highlights

1. **Strict Business Rules Enforced**:
   - **BR-V5 (Driver-Vehicle Link)**: Atomic primary driver assignment with automatic demotion of any existing primary driver on the vehicle.
   - **BR-V6 (Owner Deletion Guard)**: Prevents deletion of a vehicle owner if active vehicles are attached.
   - **BR-W1 (Wallet Constraint)**: Strictly internal advance workflows (requested/approved/used amounts) with **zero** payment methods, bank fields, or money movements.
2. **Standard Response Envelope**:
   - Single item: `{ "data": { ... } }`
   - Paginated list: `{ "data": [ ... ], "pagination": { "page": 1, "size": 50, "total": 12, "totalPages": 1 } }`
   - Errors: `{ "error": { "message": "...", "code": "..." } }`
# translink-be
