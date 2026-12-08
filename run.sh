#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [ -x "./mvnw" ]; then
    exec ./mvnw javafx:run
fi

if ! command -v mvn >/dev/null 2>&1; then
    echo "Maven introuvable. Installez Maven 3.9+ ou utilisez le wrapper ./mvnw." >&2
    exit 1
fi

exec mvn javafx:run
