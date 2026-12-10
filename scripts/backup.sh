#!/usr/bin/env bash
# Saves the whole database to backups/hms-DATE.sql (Docker setup). Run from the project folder.
set -e
mkdir -p backups
FILE="backups/hms-$(date +%Y-%m-%d-%H%M).sql"
docker compose exec -T mysql mysqldump -uroot -prootpass --single-transaction --routines hms > "$FILE"
echo "Backup saved: $FILE"
