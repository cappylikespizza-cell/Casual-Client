#!/usr/bin/env bash
set -euo pipefail
chmod +x ./gradlew
./gradlew build --no-daemon
echo ""
echo "Built jars:"
ls -lh build/libs/*.jar
