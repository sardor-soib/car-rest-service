#!/bin/bash
set -e

# Create database if it does not exist
psql -v ON_ERROR_STOP=1 --username "postgres" --dbname "car_rest_service" <<-EOSQL
    DO \$\$
    BEGIN
        IF NOT EXISTS (SELECT FROM pg_database WHERE datname = 'car_rest_service') THEN
            CREATE DATABASE car_rest_service;
        END IF;
    END
    \$\$;
EOSQL

# Create user and grant privileges
psql -v ON_ERROR_STOP=1 --username "postgres" --dbname "car_rest_service" <<-EOSQL
    CREATE USER postgres WITH ENCRYPTED PASSWORD '12345';
    GRANT ALL PRIVILEGES ON DATABASE car_rest_service TO postgres;
EOSQL