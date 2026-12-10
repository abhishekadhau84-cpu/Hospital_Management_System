#!/usr/bin/env bash
# Deletes ALL data and rebuilds the database from schema.sql and seed.sql (sample data). Docker setup.
set -e
read -r -p "This deletes every patient and account. Type YES to continue: " ok
[ "$ok" = "YES" ] || { echo "Cancelled."; exit 1; }
docker compose down -v
docker compose up -d --build
echo "Database rebuilt with sample data."
