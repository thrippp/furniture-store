#!/bin/sh
# Создание схемы furniture и загрузка данных. Параметры подключения — переменные
# окружения libpq (PGHOST, PGPORT, PGUSER, PGDATABASE, PGPASSWORD).
set -e
cd "$(dirname "$0")"
psql -v ON_ERROR_STOP=1 -q -f schema.sql
psql -v ON_ERROR_STOP=1 -q -f data.sql
psql -c "SELECT count(*) AS tables FROM information_schema.tables WHERE table_schema = 'furniture' AND table_type = 'BASE TABLE';"
