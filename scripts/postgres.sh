#!/usr/bin/env bash
# PostgreSQL local aislado: no modifica servicios ni bases de otras aplicaciones.
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -f .env ]]; then set -a; source .env; set +a; fi
NEXUS_PGDATA="${NEXUS_PGDATA:-$PWD/backend/data/postgres}"
POSTGRES_PORT="${POSTGRES_PORT:-5433}"
DB_USER="${DB_USER:-nexus}"
DB_NAME="${DB_NAME:-nexus}"
for name in "$DB_USER" "$DB_NAME"; do [[ "$name" =~ ^[a-zA-Z_][a-zA-Z0-9_]*$ ]] || { echo 'Usuario/base: solo letras, números y guion bajo'; exit 1; }; done
[[ "$POSTGRES_PORT" =~ ^[0-9]+$ ]] || exit 1
for bin in initdb pg_ctl psql createdb; do command -v "$bin" >/dev/null || { echo "Falta $bin. Instala PostgreSQL o utiliza docker compose up -d postgres."; exit 1; }; done
case "${1:-start}" in
 start)
  if [[ ! -f "$NEXUS_PGDATA/PG_VERSION" ]]; then
   mkdir -p "$NEXUS_PGDATA"; chmod 700 "$NEXUS_PGDATA"
   password_file=$(mktemp)
   trap 'rm -f "$password_file"' EXIT
   chmod 600 "$password_file"; printf '%s\n' "${DB_PASSWORD:-nexus_local_demo}" > "$password_file"
   initdb -D "$NEXUS_PGDATA" -U "$DB_USER" --pwfile="$password_file" --auth-local=trust --auth-host=scram-sha-256 --encoding=UTF8 --locale=C
  fi
  if ! pg_ctl -D "$NEXUS_PGDATA" status >/dev/null 2>&1; then
   pg_ctl -D "$NEXUS_PGDATA" -l "$NEXUS_PGDATA/server.log" -o "-h 127.0.0.1 -p $POSTGRES_PORT -k $NEXUS_PGDATA" start
  fi
  for database in "$DB_NAME" nexus_test; do
   exists=$(psql -h "$NEXUS_PGDATA" -p "$POSTGRES_PORT" -U "$DB_USER" -d postgres -Atc "SELECT 1 FROM pg_database WHERE datname='$database'")
   if [[ "$exists" != 1 ]]; then createdb -h "$NEXUS_PGDATA" -p "$POSTGRES_PORT" -U "$DB_USER" "$database"; fi
  done
  echo "PostgreSQL disponible en 127.0.0.1:$POSTGRES_PORT (datos: $NEXUS_PGDATA)"
  ;;
 stop) pg_ctl -D "$NEXUS_PGDATA" stop -m fast ;;
 status) pg_ctl -D "$NEXUS_PGDATA" status ;;
 *) echo 'Uso: ./scripts/postgres.sh start|stop|status'; exit 1 ;;
esac
