#!/usr/bin/env bash
set -Eeuo pipefail
: "${DATABASE_URL:?Set DATABASE_URL}"
: "${DATABASE_USERNAME:?Set DATABASE_USERNAME}"
: "${DATABASE_PASSWORD:?Set DATABASE_PASSWORD}"
BACKUP_FILE="${1:?Usage: restore-postgres.sh path/to/backup.dump}"
[[ -f "$BACKUP_FILE" ]] || { echo "Backup file not found" >&2; exit 1; }
echo "WARNING: this operation can overwrite database objects in the target database."
read -r -p "Type RESTORE to continue: " CONFIRM
[[ "$CONFIRM" == "RESTORE" ]] || { echo "Restore cancelled"; exit 1; }
URL="${DATABASE_URL#jdbc:postgresql://}"; HOSTPORT="${URL%%/*}"; DBNAME="${URL#*/}"; DBNAME="${DBNAME%%\?*}"
HOST="${HOSTPORT%%:*}"; PORT="${HOSTPORT##*:}"; [[ "$PORT" == "$HOST" ]] && PORT=5432
export PGPASSWORD="$DATABASE_PASSWORD"
pg_restore --clean --if-exists --no-owner --host "$HOST" --port "$PORT" --username "$DATABASE_USERNAME" --dbname "$DBNAME" "$BACKUP_FILE"
unset PGPASSWORD
echo "Restore completed. Verify application health and data integrity before reopening traffic."
