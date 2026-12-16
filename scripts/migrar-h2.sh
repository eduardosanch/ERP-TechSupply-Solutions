#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -f .env ]]; then set -a; source .env; set +a; fi
if [[ $# -ne 1 ]]; then echo 'Uso: ./scripts/migrar-h2.sh /ruta/absoluta/nexus.mv.db'; exit 1; fi
if [[ -x /usr/libexec/java_home ]]; then export JAVA_HOME="$(/usr/libexec/java_home -v 21)"; export PATH="$JAVA_HOME/bin:$PATH"; fi
# Usa las mismas variables DB_URL, DB_USER y DB_PASSWORD del backend.
mvn -q -f backend/pom.xml dependency:build-classpath -Dmdep.includeScope=test -Dmdep.outputFile=target/migration-classpath.txt
java -cp "$(cat backend/target/migration-classpath.txt)" tools/H2ToPostgres.java "$1" backend/src/main/resources/db/migration
