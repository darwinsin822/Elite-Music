#!/usr/bin/env bash
# Assemble the installable ARM64 build and verify the label in every packaged locale.
set -euo pipefail
cd "$(dirname "$0")/.."
tools="${ANDROID_HOME:-$HOME/Android/Sdk}/build-tools/37.0.0"
apk=app/build/outputs/apk/arm64Foss/debug/app-arm64-foss-debug.apk
target="${ELITE_DOWNLOADS:-$(xdg-user-dir DOWNLOAD)}/Elite.apk"

# Repack from scratch to avoid gaps left by incremental APK updates. Reuse compiled code.
bash scripts/elite-optiram.sh -PeliteDelivery=true :app:compileArm64FossDebugKotlin :app:packageArm64FossDebug --rerun :app:assembleArm64FossDebug "$@"
grep -q '^BUILD SUCCESSFUL' build/elite-optiram.log || { echo 'Incomplete build; keeping previous APK' >&2; exit 1; }
"$tools/apksigner" verify --verbose "$apk"
"$tools/aapt" dump badging "$apk" | awk -F"'" '
    /^package:/ { compatible = ($2 == "com.darwinsin.elitemusic.debug") }
    /^application-debuggable/ { bad=1 }
    /^application-label/ { count++; if ($2 != "Elite") { print $0; bad=1 } }
    /^launchable-activity:/ { if ($4 != "Elite") { print $0; bad=1 } }
    /^native-code:/ { if (NF == 3 && $2 == "arm64-v8a") arm64=1 }
    END {
        if (!compatible || !count || bad || !arm64) exit 1
        print "Elite · " count " labels verified · arm64-v8a"
    }'
# The selectable launcher icons are aliases, omitted by aapt dump badging.
"$tools/aapt" dump xmltree "$apk" AndroidManifest.xml | awk '
    $1 == "E:" { tag = $2; if (tag == "activity-alias") aliases++ }
    $1 == "A:" && $2 ~ /^android:label\(.*=@0x/ {
        if (tag == "application") label = $2
        if (tag == "activity-alias" && $2 == label) matches++
    }
    END {
        if (!aliases || matches != aliases) {
            print "Missing launcher aliases or inconsistent app names" > "/dev/stderr"
            exit 1
        }
        print "Elite · " matches " launcher aliases verified"
    }'
if [[ -f "$target" ]]; then
    signer() { "$tools/apksigner" verify --print-certs "$1" | awk '/certificate SHA-256 digest:/ {print $NF}'; }
    previous=$(signer "$target")
    [[ -n "$previous" && "$previous" == "$(signer "$apk")" ]] || { echo 'APK signing certificate changed' >&2; exit 1; }
fi
tmp=$(mktemp "${target}.XXXXXX")
trap 'rm -f "$tmp"' EXIT
install -m 0644 "$apk" "$tmp"
mv -f "$tmp" "$target"
sha256sum "$target"
