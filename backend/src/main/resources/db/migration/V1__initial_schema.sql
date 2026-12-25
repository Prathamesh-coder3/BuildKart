CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('BUYER','SELLER','ADMIN')),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_user_role ON app_user(role);

CREATE TABLE seller_profile (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES app_user(id),
    business_name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    business_address VARCHAR(300) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    approval_status VARCHAR(20) NOT NULL CHECK (approval_status IN ('PENDING','APPROVED','REJECTED'))
);
CREATE INDEX idx_seller_approval ON seller_profile(approval_status);

CREATE TABLE category (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(120) NOT NULL UNIQUE,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_category_active ON category(active);

CREATE TABLE product (
    id BIGSERIAL PRIMARY KEY,
    seller_id BIGINT NOT NULL REFERENCES app_user(id),
    category_id BIGINT NOT NULL REFERENCES category(id),
    product_name VARCHAR(180) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    brand VARCHAR(120),
    price NUMERIC(14,2) NOT NULL CHECK (price > 0),
    unit VARCHAR(30) NOT NULL,
    quantity NUMERIC(14,3) NOT NULL CHECK (quantity >= 0),
    minimum_order_quantity NUMERIC(14,3) NOT NULL CHECK (minimum_order_quantity > 0),
    city VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_product_name ON product(product_name);
CREATE INDEX idx_product_city ON product(city);
CREATE INDEX idx_product_active ON product(active);
CREATE INDEX idx_product_category ON product(category_id);
CREATE INDEX idx_product_seller ON product(seller_id);

CREATE TABLE quote_request (
    id BIGSERIAL PRIMARY KEY,
    buyer_id BIGINT NOT NULL REFERENCES app_user(id),
    category_id BIGINT NOT NULL REFERENCES category(id),
    material_name VARCHAR(180) NOT NULL,
    requested_quantity NUMERIC(14,3) NOT NULL CHECK (requested_quantity > 0),
    unit VARCHAR(30) NOT NULL,
    delivery_city VARCHAR(100) NOT NULL,
    delivery_address VARCHAR(300),
    additional_notes VARCHAR(1500),
    status VARCHAR(20) NOT NULL CHECK (status IN ('OPEN','QUOTED','ACCEPTED','CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_request_buyer ON quote_request(buyer_id);
CREATE INDEX idx_request_status ON quote_request(status);
CREATE INDEX idx_request_city ON quote_request(delivery_city);

CREATE TABLE quote (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL REFERENCES quote_request(id),
    seller_id BIGINT NOT NULL REFERENCES app_user(id),
    product_id BIGINT NOT NULL REFERENCES product(id),
    unit_price NUMERIC(14,2) NOT NULL CHECK (unit_price > 0),
    delivery_charge NUMERIC(14,2) NOT NULL CHECK (delivery_charge >= 0),
    estimated_delivery_days INTEGER NOT NULL CHECK (estimated_delivery_days BETWEEN 1 AND 365),
    description VARCHAR(1000),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','ACCEPTED','REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_quote_request_seller UNIQUE (request_id, seller_id)
);
CREATE INDEX idx_quote_request ON quote(request_id);
CREATE INDEX idx_quote_seller ON quote(seller_id);
