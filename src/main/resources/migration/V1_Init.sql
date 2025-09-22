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
    CONSTRAINT fk_models_manufacturer
        FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(manufacturer_id) ON DELETE CASCADE,
    UNIQUE (model_name, manufacturer_id)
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
    CONSTRAINT fk_cars_model
        FOREIGN KEY (model_id) REFERENCES models(model_id) ON DELETE CASCADE,
    CONSTRAINT fk_cars_manufacturer
        FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(manufacturer_id) ON DELETE CASCADE
);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id BIGSERIAL PRIMARY KEY,
    role VARCHAR(20), -- Discriminator: 'ADMIN', 'USER'
    username VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
);