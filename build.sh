#!/usr/bin/env bash
# Compila la APK release de PrecioCuba.
# Requisitos: JDK 17 y Android SDK (platform 35 + build-tools 35.0.0).
# Para firma release define PCK_STORE_FILE, PCK_STORE_PASSWORD, PCK_KEY_ALIAS y
# PCK_KEY_PASSWORD en ~/.gradle/gradle.properties (ver README.md).
set -euo pipefail
cd "$(dirname "$0")"

if [ -x ./gradlew ]; then
    ./gradlew assembleRelease
elif command -v gradle >/dev/null 2>&1; then
    gradle assembleRelease
else
    echo "No se encontro Gradle. Usa ./gradlew (incluido) o instala Gradle 8.9+." >&2
    exit 1
fi

APK="app/build/outputs/apk/release/app-release.apk"
if [ -f "$APK" ]; then
    echo "APK generada: $APK"
else
    echo "No se encontro el APK en $APK. Revisa la salida de Gradle." >&2
    exit 1
fi
