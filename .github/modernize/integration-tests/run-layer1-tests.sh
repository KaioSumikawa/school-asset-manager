#!/usr/bin/env bash
set -u

if command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
  echo "Docker is available."
else
  echo "Docker is unavailable; continuing with the configured H2 test fallback."
fi

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPOSITORY_ROOT="$(cd -- "$SCRIPT_DIR/../../.." && pwd)"
cd "$REPOSITORY_ROOT"

./mvnw verify -Dgroups=Layer1
test_exit_code=$?

if [ "$test_exit_code" -eq 0 ]; then
  echo "Layer 1 integration tests PASSED"
else
  echo "Layer 1 integration tests FAILED"
fi

exit "$test_exit_code"
