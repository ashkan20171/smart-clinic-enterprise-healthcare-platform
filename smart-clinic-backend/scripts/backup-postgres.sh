#!/usr/bin/env bash
set -Eeuo pipefail
: "${DATABASE_URL:?Set DATABASE_URL (jdbc:postgresql://host:port/database)}"
: "${DATABASE_USERNAME:?Set DATABASE_USERNAME}"
: "${DATABASE_PASSWORD:?Set DATABASE_PASSWORD}"
BACKUP_DIR="${BACKUP_DIR:-./backups}"
mkdir -p "$BACKUP_DIR"
# Parse only the standard JDBC PostgreSQL URL; credentials are supplied through PGPASSWORD.
URL="${DATABASE_URL#jdbc:postgresql://}"
HOSTPORT="${URL%%/*}"
DBNAME="${URL#*/}"; DBNAME="${DBNAME%%\?*}"
HOST="${HOSTPORT%%:*}"; PORT="${HOSTPORT##*:}"
[[ "$PORT" == "$HOST" ]] && PORT=5432
STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
export PGPASSWORD="$DATABASE_PASSWORD"
pg_dump --host "$HOST" --port "$PORT" --username "$DATABASE_USERNAME" --format custom --no-owner --file "$BACKUP_DIR/smartclinic-$STAMP.dump" "$DBNAME"
unset PGPASSWORD
sha256sum "$BACKUP_DIR/smartclinic-$STAMP.dump" > "$BACKUP_DIR/smartclinic-$STAMP.dump.sha256"
echo "Backup created: $BACKUP_DIR/smartclinic-$STAMP.dump"
