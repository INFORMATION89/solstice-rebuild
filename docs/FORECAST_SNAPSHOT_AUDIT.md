# Forecast snapshot audit

Run from the repository root with a physical Android device connected and unlocked. Use the repository's Android build setup and cached Gradle dependencies, plus ADB and Python 3.

```sh
scripts/forecast-audit.sh
```

Set `ANDROID_SERIAL` if more than one device is connected. The script installs both debug APKs in place and runs only `ForecastLayoutTest`. The test uses fixture data and an in-memory place store. The script leaves the phone's settings and saved places intact.

Open the printed `index.html` path. The contact sheet embeds all seven PNGs and the structured measurements, so it can be moved or opened offline. The same output directory has `report.json`, each capture with its own JSON, and the instrumentation log. It is created under `/tmp` outside Git. A unique run ID limits collection to that run's files in the app cache.

Bounds and gaps describe the visible Compose nodes in the PNG crop. Touch bounds are listed separately. Compact cases use a test-local viewport and density. The sky contrast rows use exact rendered ink and nearby sky strips for a screening ratio. Read the method and limits on the contact sheet before interpreting the ratios.
