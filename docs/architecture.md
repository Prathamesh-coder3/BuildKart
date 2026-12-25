# BuildKart Architecture

## Application boundaries

BuildKart is a three-tier application. The React SPA is responsible for presentation, client-side routing and form validation. It calls the Spring Boot REST API using Axios. The Spring Boot service layer owns authentication, authorization and marketplace business rules. PostgreSQL persists all user, seller, catalogue, request and quotation data.

```mermaid
flowchart LR
    U[Buyer / Seller / Admin] --> FE[React + TypeScript SPA]
    FE -->|HTTPS / JSON + JWT| API[Spring Boot REST API]
    API --> SEC[Spring Security + JWT Filter]
    SEC --> C[Controllers + DTO Validation]
    C --> S[Transactional Services]
    S --> R[Spring Data JPA Repositories]
    R --> DB[(PostgreSQL)]
    DB --> FM[Flyway Migrations]
```

## Backend package responsibilities

- `controller`: REST mapping, request body validation and HTTP response contracts.
- `dto`: external API request/response records. JPA entities are not returned by controllers.
- `entity`: persistence model and entity relationships.
- `enums`: account roles, seller approval state, buyer request state and quotation state.
- `repository`: Spring Data JPA access patterns and the pessimistic lock query for request-level operations.
- `service`: domain rules, ownership checks, DTO mapping and transaction boundaries.
- `security`: JWT generation/validation, request filter and user-details lookup.
- `config`: stateless security, CORS and dev-profile demo data seeding.
- `exception`: central API error mapping.

## Authentication and request authorization

1. Public registration creates only `BUYER` or `SELLER` accounts. The backend hashes passwords with BCrypt.
2. A new seller receives a `SellerProfile` with `PENDING` approval state.
3. Login authenticates using Spring Security and returns a signed JWT with the user's email as its subject.
4. The JWT filter validates the signature and expiration, loads the current user and adds the role-bearing principal to the security context.
5. Controller method security and service-level ownership checks enforce buyer, seller and admin permissions.
6. Public browsing is allowed for active categories and active products whose seller accounts are enabled and approved. Admin endpoints are role restricted.

The frontend stores the token in local storage and attaches it as a Bearer token. Client logout removes it. There is no server-side token blacklist or refresh token implementation in this version.

## Quotation workflow and consistency

```mermaid
flowchart TD
    A[Buyer creates request] --> B[Request OPEN]
    B --> C[Approved seller submits offer]
    C --> D[Request QUOTED]
    D --> E{More sellers?}
    E -->|Yes| C
    E -->|No / buyer compares| F[Buyer reviews offers]
    F --> G{Accept one offer?}
    G -->|No| F
    G -->|Yes| H[Lock request row]
    H --> I[Selected quote ACCEPTED]
    I --> J[Other quotes REJECTED]
    J --> K[Request ACCEPTED]
```

The `quote_request` row is locked with `PESSIMISTIC_WRITE` while offers are submitted, accepted, rejected or cancelled. The unique constraint on `(request_id, seller_id)` prevents duplicate offers by one seller for a request. Accepting an offer updates the selected quote, other offers and request status in one transaction. The application does not take payment.

## Frontend structure

- `context/AuthContext.tsx`: login/register session state, current user hydration and logout.
- `services/api.ts`: single Axios client, API base URL and JWT request interceptor.
- `components/ProtectedRoute.tsx`: client-side role-aware route guard. Backend security remains authoritative.
- `components/SiteLayout.tsx`: public navigation and footer.
- `pages`: public catalogue/auth pages and separate buyer, seller and admin workspaces.
- React Hook Form and Zod provide client-side form feedback; the backend repeats validation and all business checks.

## Runtime topology

Docker Compose runs PostgreSQL, the Spring Boot service and an Nginx-served production frontend build. PostgreSQL health is checked before the backend starts. The backend exposes an Actuator health endpoint; frontend API calls use the configured API base URL.

## Security notes

- Password hashes are never included in response DTOs.
- Registration cannot create admins.
- Seller product and quote operations require an approved seller profile.
- Product updates/deactivation are scoped to the authenticated seller.
- Buyer request and quote operations check request ownership.
- Production deployments must replace the local JWT/database credentials, disable the `dev` profile and configure HTTPS, trusted CORS origins, rate limiting, secret storage and monitoring.
