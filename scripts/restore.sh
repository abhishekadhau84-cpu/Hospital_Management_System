#!/usr/bin/env bash
# Restores a backup file into the database. This REPLACES current data.  Usage: scripts/restore.sh backups/hms-2026-12-09-1000.sql
set -e
[ -z "$1" ] && { echo "Usage: scripts/restore.sh <backup-file.sql>"; exit 1; }
read -r -p "This will overwrite the current data. Type YES to continue: " ok
[ "$ok" = "YES" ] || { echo "Cancelled."; exit 1; }
docker compose exec -T mysql mysql -uroot -prootpass -e "DROP DATABASE IF EXISTS hms; CREATE DATABASE hms CHARACTER SET utf8mb4;"
docker compose exec -T mysql mysql -uroot -prootpass hms < "$1"
echo "Restored from $1"
