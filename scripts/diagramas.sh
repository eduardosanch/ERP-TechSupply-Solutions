#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${PLANTUML_JAR:?Indica la ruta al JAR de PlantUML mediante PLANTUML_JAR}"
find diagramas -name '*.puml' -print0 | xargs -0 java -Djava.awt.headless=true -jar "$PLANTUML_JAR" -tsvg -failfast2
