#!/usr/bin/env bash
# Opens a MySQL prompt inside the database container (Docker setup).
docker compose exec mysql mysql -uroot -prootpass hms
