#!/bin/bash
set -e
echo "== VibeToon Windows Build (full port, one prompt) =="
echo "Branch: arena/c8a12f61 (0.5.0) -> Windows 11"
echo ""

# Option 1: Kotlin Compose Desktop (native .exe via jpackage)
if command -v java &>/dev/null; then
  echo "[1/2] Building Kotlin desktop .exe (Compose)..."
  ./gradlew :app-desktop:packageExe --info
  echo " -> build/compose/binaries/main-release/exe/VibeToon-0.5.0.exe"
else
  echo "[1/2] JDK not found — skipping Gradle build (install JDK 17 and re-run)"
fi

# Option 2: Electron (works without JDK, 100% JS fallback)
echo "[2/2] Building Electron .exe..."
npm ci
npm run build
npx electron-builder --win --x64
echo " -> release/VibeToon Setup 0.5.0.exe"
echo "Done."
