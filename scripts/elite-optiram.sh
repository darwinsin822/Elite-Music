#!/usr/bin/env bash
# Keep Gradle, Kotlin and their children inside one bounded user service.
set -euo pipefail
cd "$(dirname "$0")/.."
optiram="$(command -v optiram)"
"$optiram" status
mkdir -p build
if (($# == 0)); then
    set -- :app:compileArm64FossDebugKotlin
fi
systemd-run --user --wait --collect --unit=elite-music-build \
    --working-directory="$PWD" \
    --setenv="ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk}" \
    --setenv="JAVA_HOME=${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}" \
    -p MemoryMax=5300M -p MemorySwapMax=1536M -p CPUQuota=160% -p Nice=10 \
    -p "StandardOutput=truncate:$PWD/build/elite-optiram.log" -p StandardError=inherit \
    "$optiram" run ./gradlew "$@" --max-workers=1 --no-parallel --no-daemon \
    --no-configuration-cache --console=plain \
    '-Dorg.gradle.jvmargs=-Xmx4800m -XX:+UseG1GC -XX:+UseStringDeduplication -XX:ActiveProcessorCount=2 -Djava.awt.headless=true' \
    -Pkotlin.compiler.execution.strategy=in-process
