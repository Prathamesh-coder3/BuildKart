# BuildKart Database Design

PostgreSQL is the system of record. Flyway migration `V1__initial_schema.sql` creates the schema. Hibernate runs with `ddl-auto: validate`, so it validates rather than silently changing the database structure.

## Entities and key constraints

| Table | Purpose | Important constraints / indexes |
|---|---|---|
| `app_user` | Shared buyer, seller and admin account | Unique email; role check; role index |
| `seller_profile` | Seller business identity and approval | Unique `user_id`; approval-state index |
| `category` | Product and requirement taxonomy | Unique name and slug; active index |
| `product` | Seller inventory listing | User/category foreign keys; price and stock checks; name/city/active/category indexes |
| `quote_request` | Buyer material requirement | Buyer/category foreign keys; positive quantity; buyer/status/city indexes |
| `quote` | Seller quotation against a request | Request/seller/product foreign keys; unique request + seller; amount/day checks; request index |

All monetary values use `NUMERIC(14,2)` and Java `BigDecimal`. Quantities use `NUMERIC(14,3)`. Persisted event times use `TIMESTAMPTZ` and Java `Instant`.

## ER diagram

```mermaid
erDiagram
    APP_USER ||--o| SELLER_PROFILE : has
    APP_USER ||--o{ PRODUCT : lists
    CATEGORY ||--o{ PRODUCT : classifies
    APP_USER ||--o{ QUOTE_REQUEST : creates
    CATEGORY ||--o{ QUOTE_REQUEST : requested_as
    QUOTE_REQUEST ||--o{ QUOTE : receives
    APP_USER ||--o{ QUOTE : submits
    PRODUCT ||--o{ QUOTE : quoted_product

    APP_USER {
      bigint id PK
      varchar full_name
      varchar email UK
      varchar password_hash
      varchar phone
      varchar role
      boolean enabled
      timestamptz created_at
      timestamptz updated_at
    }
    SELLER_PROFILE {
      bigint id PK
      bigint user_id FK_UK
      varchar business_name
      varchar business_address
      varchar city
      varchar state
      varchar approval_status
    }
    CATEGORY {
      bigint id PK
      varchar name UK
      varchar slug UK
      varchar description
      boolean active
    }
    PRODUCT {
      bigint id PK
      bigint seller_id FK
      bigint category_id FK
      varchar product_name
      numeric price
      varchar unit
      numeric quantity
      numeric minimum_order_quantity
      varchar city
      boolean active
    }
    QUOTE_REQUEST {
      bigint id PK
      bigint buyer_id FK
      bigint category_id FK
      varchar material_name
      numeric requested_quantity
      varchar unit
      varchar delivery_city
      varchar status
    }
    QUOTE {
      bigint id PK
      bigint request_id FK
      bigint seller_id FK
      bigint product_id FK
      numeric unit_price
      numeric delivery_charge
      integer estimated_delivery_days
      varchar status
    }
```

## Relationship and lifecycle notes

- Each public account has one role. A seller has one associated business profile.
- A seller may create many products; every product belongs to one category.
- A buyer may create many requirements; each requirement belongs to one category.
- A requirement may receive many offers. A seller can submit at most one offer for each requirement.
- Each offer references a seller-owned product; service checks require an active product whose category and unit match the request and whose recorded stock covers the requested quantity.
- Product/category deactivation is logical (`active = false`) to preserve historical references.
- Request and quotation state transitions are enforced by service transactions.
