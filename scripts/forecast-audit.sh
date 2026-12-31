#!/usr/bin/env bash
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"
output=$(mktemp -d /tmp/solstice-forecast-audit.XXXXXXXX)
run="audit-$(python3 -c 'import uuid; print(uuid.uuid4().hex)')"
app=io.github.information89.solstice.rebuild
class=io.github.information89.solstice.ForecastLayoutTest
instrumentation="$app.test/io.github.information89.solstice.SampleRunner"

echo "Forecast audit output: $output"
adb get-state | grep -qx device
if [[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]; then
    echo "Connect a physical Android device." >&2
    exit 1
fi

./gradlew --offline :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e class "$class" -e forecastAuditRun "$run" "$instrumentation" |
    tee "$output/test-results.txt"
grep -Eq '^OK \([1-9][0-9]* tests?\)' "$output/test-results.txt"

for name in preview-same-time preview-distant forecast-compact-rtl forecast-compact-rtl-summary \
    forecast-day forecast-sunset forecast-night; do
    for extension in png json; do
        file="$name.$extension"
        adb exec-out run-as "$app" cat "cache/forecast-audit-$run/$file" > "$output/$file"
    done
done

for file in $(adb exec-out run-as "$app" ls -1 "cache/forecast-audit-$run" | tr -d '\r' | grep '^sky-'); do
    adb exec-out run-as "$app" cat "cache/forecast-audit-$run/$file" > "$output/$file"
done

python3 scripts/forecast-audit-report.py "$output" "$run" "$(git rev-parse HEAD)"
echo "Open $output/index.html"
