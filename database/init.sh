#!/usr/bin/env bash
set -euo pipefail

SQLCMD="/opt/mssql-tools18/bin/sqlcmd"
HOST="${DB_HOST:-sqlserver}"
USER="${DB_USERNAME:-sa}"
PASS="${MSSQL_SA_PASSWORD:?MSSQL_SA_PASSWORD is required}"

echo "Waiting for SQL Server at ${HOST}:1433..."
for i in $(seq 1 60); do
  if "$SQLCMD" -C -S "$HOST" -U "$USER" -P "$PASS" -Q "SELECT 1" >/dev/null 2>&1; then
    echo "SQL Server is ready."
    break
  fi
  if [ "$i" -eq 60 ]; then
    echo "Timed out waiting for SQL Server."
    exit 1
  fi
  sleep 2
done

for f in /scripts/01_admin_service.sql /scripts/02_customer_service.sql /scripts/03_order_service.sql /scripts/04_payment_service.sql; do
  echo "Running $f..."
  "$SQLCMD" -C -S "$HOST" -U "$USER" -P "$PASS" -b -i "$f"
done

echo "All Nova Store databases initialized successfully."
