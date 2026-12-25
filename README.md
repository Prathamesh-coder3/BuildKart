# BuildKart

**BuildKart** is an independently designed, full-stack construction materials marketplace portfolio project. It connects buyers looking for construction materials with local suppliers who publish product listings and submit quotations.

> BuildKart is an educational/demo application. It is not affiliated with another marketplace or supplier. It does not process payments, book transport, guarantee stock, or confirm physical purchases. Accepting a quotation only records a buyer's selection in the application; the buyer and supplier must confirm final terms separately.

## 1. What is implemented

### Public marketplace
- Responsive home, about, contact, product catalogue and product detail pages.
- Product search by name/brand, category and city; minimum/maximum price filters; sorting and pagination.
- Public category list and active product details.
- Supplier business name and location shown with each listing.

### Authentication and roles
- Buyer and seller registration; administrator registration is prohibited.
- Login, signed JWT access tokens and `/api/auth/me`.
- BCrypt password hashing; the API never returns password hashes.
- Role-protected buyer, seller and administrator API operations.
- Client-side logout invalidates the stored session token. JWTs are short-lived (24 hours by default); there is no server-side token blacklist or refresh-token service in this demo.
- Seller profiles start in `PENDING` state and require an administrator approval before seller inventory and quotation actions are available.

### Buyer workflow
- Create material requests with category, material, quantity, unit and delivery details.
- View and cancel eligible requests.
- Compare supplier offers by seller, location, unit price, material total, delivery charge, total quoted cost and estimated delivery.
- Accept one quotation per request; other pending quotations are rejected in the same transaction.

### Seller workflow
- Read seller approval status.
- Create, update and deactivate owned product listings.
- Browse open/quoted buyer requirements.
- Submit at most one quotation per seller for a given request, using a matching active product, category and unit with sufficient stock.
- View submitted quotation history.

### Administrator workflow
- Database-backed dashboard counts.
- View all users and enable/disable non-admin accounts.
- Approve or reject pending seller profiles.
- Create, update and deactivate categories (deactivation preserves historical references).

### Engineering and developer tooling
- Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA/Hibernate, Spring Security, JWT, BCrypt, Bean Validation, Flyway, PostgreSQL, Actuator and springdoc OpenAPI.
- React, TypeScript, Vite, Tailwind CSS, React Router, Axios, React Hook Form, Zod and Lucide React.
- JUnit 5 / Mockito service tests and Vitest / Testing Library frontend tests.
- Dockerfiles, Docker Compose, health checks, Postman collection/environment and architecture/database/API docs.

## 2. Technology overview

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.4.5, Maven |
| API | Spring Web, DTOs, Bean Validation, springdoc OpenAPI |
| Security | Spring Security, JWT (JJWT), BCrypt |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| Migrations | Flyway |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS |
| Frontend data/forms | Axios, React Router, React Hook Form, Zod |
| Testing | JUnit 5, Mockito, Vitest, Testing Library |
| Local infrastructure | Docker, Docker Compose |

## 3. Project structure

```text
buildkart/
├── backend/
│   ├── src/main/java/com/buildkart/
│   │   ├── config/          # security, demo seed data
│   │   ├── controller/      # REST endpoints
│   │   ├── dto/             # request/response contracts
│   │   ├── entity/          # JPA entities
│   │   ├── enums/           # roles and workflow states
│   │   ├── exception/       # API errors and exception handler
│   │   ├── repository/      # Spring Data repositories
│   │   ├── security/        # JWT filter and token service
│   │   └── service/         # business rules and transactions
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/    # Flyway SQL migrations
├── frontend/
│   ├── src/components/     # layout, reusable UI and guards
│   ├── src/context/        # authentication context
│   ├── src/pages/          # public and role-specific pages
│   └── src/services/       # Axios API client
├── docs/                   # architecture, database and API docs
├── postman/                # importable collection and environment
├── docker-compose.yml
└── .env.example
```

## 4. Run locally with Docker (recommended)

Requirements: Docker Desktop with Docker Compose v2.

**Windows PowerShell**

```powershell
cd path\to\buildkart
Copy-Item .env.example .env
# Edit .env and replace the demo DB password and JWT_SECRET before sharing/deploying.
docker compose up --build
```

**macOS / Linux**

```bash
cd /path/to/buildkart
cp .env.example .env
# Edit .env before exposing the application outside your computer.
docker compose up --build
```

The Compose stack starts PostgreSQL, waits for its health check, starts the Spring Boot API (Flyway migrates the schema), then serves the Vite production build through Nginx.

| Service | Address |
|---|---|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Health | http://localhost:8080/actuator/health |
| PostgreSQL | localhost:5432 |

Stop containers with `Ctrl+C`, or run `docker compose down`. To remove the local database volume as well, use `docker compose down -v` (this permanently deletes the local demo data).

## 5. Manual development run

Requirements: Java 21, Maven 3.9+, Node.js 20+ / npm 10+, and a running PostgreSQL 15+ instance.

Create a database and local user (example using `psql`):

```sql
CREATE USER buildkart WITH PASSWORD 'buildkart_local_password';
CREATE DATABASE buildkart OWNER buildkart;
```

Set the environment values before starting the backend. The application defaults are intended for a local development database:

**PowerShell**

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/buildkart"
$env:DB_USERNAME = "buildkart"
$env:DB_PASSWORD = "buildkart_local_password"
$env:JWT_SECRET = "BuildKartDevelopmentSecretKeyMustBeAtLeast64CharactersLongForHmacSha256!"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"
$env:SPRING_PROFILES_ACTIVE = "dev"
cd backend
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
export DB_URL=jdbc:postgresql://localhost:5432/buildkart
export DB_USERNAME=buildkart
export DB_PASSWORD=buildkart_local_password
export JWT_SECRET='BuildKartDevelopmentSecretKeyMustBeAtLeast64CharactersLongForHmacSha256!'
export CORS_ALLOWED_ORIGINS=http://localhost:5173
export SPRING_PROFILES_ACTIVE=dev
cd backend
./mvnw spring-boot:run
```

The included lightweight Maven bootstrap script uses an installed Maven when present, otherwise downloads Maven 3.9.9. Internet access is required only for that first bootstrap and dependency resolution. Alternatively, install Maven and run `mvn spring-boot:run`.

In a second terminal:

```bash
cd frontend
cp .env.example .env    # PowerShell: Copy-Item .env.example .env
npm install
npm run dev
```

Vite will print the local development URL (normally http://localhost:5173). Set `VITE_API_BASE_URL` in `frontend/.env` if the API is hosted elsewhere.

## 6. Development demo accounts

The demo seeder runs only while the `dev` Spring profile is active. It inserts the following accounts once, and stores passwords with BCrypt:

| Role | Email | Development password |
|---|---|---|
| Admin | `admin@buildkart.local` | `BuildKart@123` |
| Buyer | `buyer@buildkart.local` | `BuildKart@123` |
| Buyer | `buyer2@buildkart.local` | `BuildKart@123` |
| Approved seller | `seller@buildkart.local` | `BuildKart@123` |
| Approved seller | `deccan@buildkart.local` | `BuildKart@123` |
| Approved seller | `western@buildkart.local` | `BuildKart@123` |
| Pending seller | `pending@buildkart.local` | `BuildKart@123` |

The seeder adds ten material categories, twelve supplier product listings, three buyer requirements and sample quotations. These are local demo credentials only. Do not use them for an internet-facing deployment. For a non-demo run, activate the `prod` profile and provision the first administrator through a secure operational process; no administrator is publicly registerable.

## 7. Tests and build commands

Backend (from `backend/`):

```bash
./mvnw test
./mvnw clean package
```

Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
```

Frontend (from `frontend/`):

```bash
npm install
npm test
npm run build
```

The backend tests cover BCrypt registration, quotation acceptance status consistency and duplicate quotation protection. Frontend tests cover basic reusable UI rendering. Run the commands above in an environment with Maven, package registry access and PostgreSQL/Docker as appropriate. See [the verification record](docs/verification.md) for the exact checks that were actually possible in the build environment used for this artifact.

## 8. Postman

Import:
- `postman/BuildKart.postman_collection.json`
- `postman/BuildKart-Local.postman_environment.json`

Select **BuildKart Local**. Login requests save JWTs to `buyerToken`, `sellerToken` and `adminToken`. The collection includes public, buyer, seller and administrator calls. Run the create-request call before seller quote submission, and set `requestId`, `productId`, `categoryId`, `quoteId` and `sellerProfileId` to records that exist in your local database.

## 9. API and design documentation

- [Architecture](docs/architecture.md)
- [Database design and ER diagram](docs/database-design.md)
- [API reference](docs/api-documentation.md)

Swagger UI is available at `/swagger-ui/index.html` when the backend is running.

## 10. Known limitations and future improvements

- No payment gateway, invoice, logistics booking, delivery tracking, refunds or purchase-order fulfilment.
- JWT access tokens are stateless and expire; server-side logout/revocation and refresh tokens are not implemented.
- No file/document upload, image hosting, email/SMS/OTP, password reset or multi-factor authentication.
- Seller business verification is a manual administrator approval state, not an external KYC check.
- The app has no production observability stack, rate limiting, security scanning pipeline, cloud deployment configuration or load/performance certification.
- The local development seeder uses fixed demo passwords and must remain disabled in production.
- Automated test coverage is a focused foundation, not exhaustive end-to-end or penetration testing.

Potential next steps: add refresh-token rotation and revocation, editable seller business details, external seller verification, uploaded product images, richer admin audit logs, integration tests against PostgreSQL, accessibility review, CI checks and deployment-specific secret management.
