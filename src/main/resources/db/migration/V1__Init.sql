-- Create schema
CREATE SCHEMA IF NOT EXISTS car_rest_service;

-- Use schema-qualified table names
SET search_path TO car_rest_service;

-- Manufacturers table
CREATE TABLE IF NOT EXISTS manufacturers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    country VARCHAR(50) NOT NULL
);

-- Models table
CREATE TABLE IF NOT EXISTS models (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    model_year INT NOT NULL,
    manufacturer_id BIGINT NOT NULL,
    CONSTRAINT fk_models_to_manufacturers
        FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(id) ON DELETE CASCADE,
    UNIQUE (name, manufacturer_id)
);

-- Cars table
CREATE TABLE IF NOT EXISTS cars (
    id BIGSERIAL PRIMARY KEY,
    serial VARCHAR(20) NOT NULL UNIQUE,
    color VARCHAR(30) NOT NULL,
    mileage INT NOT NULL,
    type VARCHAR(20) NOT NULL, -- Discriminator
    car_year INT NOT NULL,
    model_id BIGINT NOT NULL,
    manufacturer_id BIGINT NOT NULL,
    CONSTRAINT fk_cars_to_models
        FOREIGN KEY (model_id) REFERENCES models(id) ON DELETE CASCADE,
    CONSTRAINT fk_cars_to_manufacturers
        FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(id) ON DELETE CASCADE
);