-- Create schema
CREATE SCHEMA IF NOT EXISTS car_rest_service;

-- Use schema-qualified table names
SET search_path TO car_rest_service;

-- Manufacturers table
CREATE TABLE IF NOT EXISTS manufacturers (
    manufacturer_id BIGSERIAL PRIMARY KEY,
    manufacturer_name VARCHAR(50) NOT NULL UNIQUE,
    country VARCHAR(50) NOT NULL
);

-- Models table
CREATE TABLE IF NOT EXISTS models (
    model_id BIGSERIAL PRIMARY KEY,
    model_name VARCHAR(50) NOT NULL,
    manufacturer_id BIGINT NOT NULL,
    CONSTRAINT fk_models_manufacturer
        FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(manufacturer_id) ON DELETE CASCADE,
    UNIQUE (model_name, manufacturer_id)
);

-- Cars table
CREATE TABLE IF NOT EXISTS cars (
    car_id BIGSERIAL PRIMARY KEY,
    license_plate VARCHAR(20) NOT NULL UNIQUE,
    color VARCHAR(30) NOT NULL,
    year INT NOT NULL,
    model_id BIGINT NOT NULL,
    CONSTRAINT fk_cars_model
        FOREIGN KEY (model_id) REFERENCES models(model_id) ON DELETE CASCADE
);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id BIGSERIAL PRIMARY KEY,
    role VARCHAR(20), -- Discriminator: 'ADMIN', 'TEACHER', 'STUDENT'
    username VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
);