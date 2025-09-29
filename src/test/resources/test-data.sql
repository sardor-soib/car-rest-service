
SET SCHEMA TO car_rest_service;

-- Clear tables to ensure a clean state for each test class
DELETE FROM cars;
DELETE FROM models;
DELETE FROM manufacturers;

-- Insert test data
INSERT INTO manufacturers (id, name, country) VALUES (1, 'Toyota', 'Japan'), (2, 'Honda', 'Japan'), (3, 'BMW', 'Germany'), (4, 'Audi', 'Germany');
INSERT INTO models (id, name, model_year, manufacturer_id) VALUES (1, 'Corolla', '2020', 1), (2, 'Civic', '2021', 2), (3, 'X5', '2019', 3), (4, 'A4', '2022', 4);
INSERT INTO cars (id, serial, car_year, color, mileage, type, model_id, manufacturer_id) VALUES (1, 'ABC123', 2020, 'Red', 50000, 'SEDAN', 1, 1);
INSERT INTO cars (id, serial, car_year, color, mileage, type, model_id, manufacturer_id) VALUES (2, 'XYZ789', 2021, 'Blue', 30000, 'HATCHBACK', 2, 2);
INSERT INTO cars (id, serial, car_year, color, mileage, type, model_id, manufacturer_id) VALUES (3, 'BMW123', 2019, 'Black', 40000, 'SUV', 3, 3);
INSERT INTO cars (id, serial, car_year, color, mileage, type, model_id, manufacturer_id) VALUES (4, 'AUDI456', 2022, 'White', 20000, 'SEDAN', 4, 4);


 ALTER TABLE manufacturers ALTER COLUMN id RESTART WITH 5;
 ALTER TABLE models ALTER COLUMN id RESTART WITH 5;
 ALTER TABLE cars ALTER COLUMN id RESTART WITH 5;


