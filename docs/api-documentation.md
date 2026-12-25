# BuildKart API Reference

Base path: `/api`. Content type: `application/json`. Protected routes require `Authorization: Bearer <JWT>`. API error responses contain `timestamp`, `status`, `error`, `message`, `path` and, for validation, a `fieldErrors` object. The API returns DTOs; JPA entities and password hashes are not exposed.

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Access matrix

| Area | Public | Buyer | Seller | Admin |
|---|---:|---:|---:|---:|
| Register / login | Yes | Yes | Yes | No public registration |
| Browse product catalogue and categories | Yes | Yes | Yes | Yes |
| Create and manage own material requests | — | Yes | — | — |
| Compare / accept / reject own requests' offers | — | Yes | — | — |
| Manage own products | — | — | Approved seller only | — |
| View open requests / submit offers | — | — | Approved seller only | — |
| Manage users / approve sellers / categories | — | — | — | Yes |

## Authentication

### `POST /auth/register`
Public. Creates a buyer or seller account. `accountType` must be `BUYER` or `SELLER`; seller registration also requires business fields.

Buyer example:

```json
{
  "fullName": "Aarav Sharma",
  "email": "aarav@example.com",
  "phone": "9876543210",
  "password": "StrongPass123",
  "accountType": "BUYER"
}
```

Seller fields: `businessName`, `description`, `businessAddress`, `city`, `state`. A seller profile begins as `PENDING`.

### `POST /auth/login`
Public. Body: `{ "email": "buyer@buildkart.local", "password": "BuildKart@123" }`. Response: `{ "token": "...", "user": { ... } }`.

### `GET /auth/me`
Authenticated. Returns the current user's public profile DTO.

### `PUT /auth/me`
Authenticated. Updates `fullName` and `phone` for the current user.

## Public catalogue

### `GET /products`
Public, paginated. Query parameters: `q`, `categoryId`, `city`, `minPrice`, `maxPrice`, `page` (0-based), `size` (max 50), `sort` (`createdAt`, `price`, `productName`) and `direction` (`asc` / `desc`).

### `GET /products/{id}`
Public. Returns an active product listing only when its seller account is enabled and approved.

### `GET /categories`
Public. Returns active categories.

## Seller product operations

All require `SELLER`; create, update and deactivate require `APPROVED` seller status.

| Method | Path | Purpose |
|---|---|---|
| GET | `/seller/profile` | Current seller business name, city and approval state |
| GET | `/seller/products` | Current seller's products |
| POST | `/seller/products` | Create a product |
| PUT | `/seller/products/{id}` | Update an owned product |
| DELETE | `/seller/products/{id}` | Deactivate an owned product |

Product request fields: `categoryId`, `productName`, `description`, `brand`, `price`, `unit`, `quantity`, `minimumOrderQuantity`, `city`, `active`. Monetary amounts are decimal numbers; price must be positive, stock cannot be negative and minimum order quantity must be positive.

## Buyer material requests and quotations

### Buyer endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/quote-requests` | Create a material requirement |
| GET | `/quote-requests/my` | List current buyer's requests |
| PUT | `/quote-requests/{id}/cancel` | Cancel an eligible owned request |
| GET | `/buyer/quote-requests/{id}/quotes` | Compare offers for an owned request |
| PUT | `/quotes/{id}/accept` | Accept one offer transactionally |
| PUT | `/quotes/{id}/reject` | Reject a pending offer for an owned request |

Request body example:

```json
{
  "categoryId": 1,
  "materialName": "Cement",
  "requestedQuantity": 100,
  "unit": "BAG",
  "deliveryCity": "Pune",
  "deliveryAddress": "Baner, Pune",
  "additionalNotes": "Required for house construction."
}
```

A request moves from `OPEN` to `QUOTED` when an offer is submitted. It remains eligible for additional sellers while in `OPEN` or `QUOTED`. A buyer may cancel an `OPEN` or `QUOTED` request. A request becomes `ACCEPTED` when a buyer accepts an offer.

### Seller quotation endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/seller/quote-requests/open` | Browse `OPEN` and `QUOTED` buyer requirements |
| POST | `/quote-requests/{id}/quotes` | Submit one offer for a request |
| GET | `/seller/quotes/my` | View own submitted quotations |

Quotation body:

```json
{
  "productId": 1,
  "unitPrice": 380.00,
  "deliveryCharge": 450.00,
  "estimatedDeliveryDays": 3,
  "description": "Local delivery can be arranged."
}
```

The selected product must belong to the seller, be active, match the request's category and unit, meet its minimum order quantity and have sufficient recorded stock. A unique database constraint and service validation prevent duplicate seller offers for one request.

### Quotation acceptance behavior

The backend locks the request row during quote submission/accept/reject/cancel operations. Accepting an offer marks it `ACCEPTED`, marks the other offers for that request `REJECTED` and sets the request to `ACCEPTED` in the same transaction. This records a selection only; there is no payment integration.

## Administrator endpoints

All require `ADMIN`.

| Method | Path | Purpose |
|---|---|---|
| GET | `/admin/dashboard` | Database-backed marketplace totals |
| GET | `/admin/users` | List public user details |
| GET | `/admin/products` | Review all product listings, including inactive |
| GET | `/admin/sellers/pending` | List seller profiles awaiting review |
| PUT | `/admin/sellers/{id}/approve` | Approve a pending seller profile |
| PUT | `/admin/sellers/{id}/reject` | Reject a pending seller profile |
| PUT | `/admin/users/{id}/status` | Enable or disable a non-admin account |
| GET | `/admin/categories` | List all categories, including inactive |
| POST | `/admin/categories` | Create a category |
| PUT | `/admin/categories/{id}` | Update a category |
| DELETE | `/admin/categories/{id}` | Deactivate a category |

For user status, request body is `{ "enabled": false }`. Category create/update fields: `name`, `description`, optional `active`.

## Operational endpoints

- `GET /actuator/health`: health endpoint.
- Swagger UI: `/swagger-ui/index.html`.
- OpenAPI JSON: `/v3/api-docs`.
