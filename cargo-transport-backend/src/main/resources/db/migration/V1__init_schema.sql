CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ
);

CREATE TABLE drivers (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    experience_years INTEGER NOT NULL CHECK (experience_years >= 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    driver_id BIGINT REFERENCES drivers(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ
);

CREATE TABLE client_routes (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL REFERENCES clients(id),
    route_name VARCHAR(500) NOT NULL,
    distance NUMERIC(12,2) NOT NULL CHECK (distance >= 0),
    base_payment NUMERIC(14,2) NOT NULL CHECK (base_payment >= 0),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ
);

CREATE TABLE transportations (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL REFERENCES clients(id),
    route_id BIGINT NOT NULL REFERENCES client_routes(id),
    departure_date DATE NOT NULL,
    arrival_date DATE NOT NULL,
    premium NUMERIC(14,2) NOT NULL CHECK (premium >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT chk_transportation_dates CHECK (arrival_date >= departure_date)
);

CREATE TABLE transportation_drivers (
    id BIGSERIAL PRIMARY KEY,
    transportation_id BIGINT NOT NULL REFERENCES transportations(id),
    driver_id BIGINT NOT NULL REFERENCES drivers(id),
    CONSTRAINT uq_transportation_driver UNIQUE (transportation_id, driver_id)
);

CREATE TABLE experience_coefficients (
    id BIGSERIAL PRIMARY KEY,
    min_experience INTEGER NOT NULL CHECK (min_experience >= 0),
    max_experience INTEGER NOT NULL CHECK (max_experience >= 0),
    coefficient NUMERIC(10,4) NOT NULL CHECK (coefficient >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT chk_experience_range CHECK (min_experience <= max_experience)
);

CREATE TABLE driver_payments (
    id BIGSERIAL PRIMARY KEY,
    transportation_id BIGINT NOT NULL REFERENCES transportations(id),
    driver_id BIGINT NOT NULL REFERENCES drivers(id),
    base_payment NUMERIC(14,2) NOT NULL CHECK (base_payment >= 0),
    experience_coefficient NUMERIC(10,4) NOT NULL CHECK (experience_coefficient >= 0),
    premium NUMERIC(14,2) NOT NULL CHECK (premium >= 0),
    auto_calculated_amount NUMERIC(14,2) NOT NULL,
    manual_corrected_amount NUMERIC(14,2),
    final_amount NUMERIC(14,2) NOT NULL,
    is_manual_correction BOOLEAN NOT NULL DEFAULT FALSE,
    calculated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    CONSTRAINT uq_driver_payment UNIQUE (transportation_id, driver_id)
);

CREATE INDEX idx_clients_deleted ON clients(is_deleted);
CREATE INDEX idx_client_routes_client_status ON client_routes(client_id, status);
CREATE INDEX idx_transportations_dates ON transportations(departure_date, arrival_date);
CREATE INDEX idx_transportations_client ON transportations(client_id);
CREATE INDEX idx_transportation_drivers_driver ON transportation_drivers(driver_id);
CREATE INDEX idx_driver_payments_driver ON driver_payments(driver_id);
CREATE INDEX idx_driver_payments_transportation ON driver_payments(transportation_id);
