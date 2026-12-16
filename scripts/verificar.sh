#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -x /usr/libexec/java_home ]]; then
  export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
  export PATH="$JAVA_HOME/bin:$PATH"
fi
if [[ -f .env ]]; then set -a; source .env; set +a; fi
export TEST_DB_URL="${TEST_DB_URL:-jdbc:postgresql://127.0.0.1:${POSTGRES_PORT:-5433}/nexus_test}"
export TEST_DB_USER="${TEST_DB_USER:-${DB_USER:-nexus}}"
export TEST_DB_PASSWORD="${TEST_DB_PASSWORD:-${DB_PASSWORD:-nexus_local_demo}}"
mvn -f backend/pom.xml verify
npm --prefix frontend run build
