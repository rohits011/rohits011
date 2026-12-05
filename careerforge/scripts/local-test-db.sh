#!/usr/bin/env bash
# Starts a throwaway local PostgreSQL for integration tests when Docker/Testcontainers is unavailable.
# Usage: source scripts/local-test-db.sh   (exports CF_TEST_DB_URL)
set -u
PGBIN=$(ls -d /usr/lib/postgresql/*/bin | sort -V | tail -1)
DATA=${CF_TEST_PGDATA:-/var/tmp/careerforge-pg}
PORT=${CF_TEST_PGPORT:-55432}
RUNAS=""; [ "$(id -u)" = "0" ] && RUNAS="runuser -u postgres --"
if [ ! -d "$DATA" ]; then
  mkdir -p "$DATA"; [ -n "$RUNAS" ] && chown postgres "$DATA"
  $RUNAS "$PGBIN/initdb" -D "$DATA" -U careerforge --auth=trust >/dev/null
fi
if ! $RUNAS "$PGBIN/pg_ctl" -D "$DATA" status >/dev/null 2>&1; then
  $RUNAS "$PGBIN/pg_ctl" -D "$DATA" -o "-p $PORT -k $DATA -c listen_addresses=127.0.0.1" -l "$DATA/log" -w start >/dev/null
fi
"$PGBIN/psql" -h 127.0.0.1 -p "$PORT" -U careerforge -d postgres -tc "select 1 from pg_database where datname='careerforge_test'" | grep -q 1 \
  || "$PGBIN/createdb" -h 127.0.0.1 -p "$PORT" -U careerforge careerforge_test
export CF_TEST_DB_URL="jdbc:postgresql://127.0.0.1:$PORT/careerforge_test?user=careerforge"
echo "CF_TEST_DB_URL=$CF_TEST_DB_URL"
