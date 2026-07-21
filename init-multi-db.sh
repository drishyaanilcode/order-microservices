#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE USER inventory WITH PASSWORD 'inventory';
    CREATE DATABASE inventory OWNER inventory;
    CREATE USER notifications WITH PASSWORD 'notifications';
    CREATE DATABASE notifications OWNER notifications;
EOSQL
