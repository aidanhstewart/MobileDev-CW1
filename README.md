# Traffic Scotland Android App

GCU Mobile Platform Development coursework: a Java Android client for live Traffic Scotland DATEX II feeds (unplanned events and current roadworks).

## Features

- Live DATEX II download and `XmlPullParser` parsing into typed models
- Selectable list and detail views (impact, validity, times, location, delays)
- Search by road name and distance from device / Glasgow default
- Colour-coded roadworks delays and situation icons with in-app legend
- Custom `MapPlotView` plot of the filtered set (no Google Maps API key)
- Portrait and landscape layouts
- Background refresh via `ExecutorService` with timed auto-update
- Offline cache / sample fallback when the network is unavailable

## Requirements

| Item | Version |
| --- | --- |
| Android Studio | Recent stable |
| JDK | **17** (do not use Studio’s bundled JDK 25) |
| minSdk / targetSdk | 26 / 35 |
| Emulator or device | API 26+ |

## Setup

1. Clone this repository and open the project folder in Android Studio.
2. Copy `local.properties.example` → `local.properties` and set:

   ```properties
   sdk.dir=/path/to/Android/sdk
   TRAFFIC_CLIENT_ID=your_datex_client_id
   TRAFFIC_CLIENT_KEY=your_datex_client_key
   ```

3. Sync Gradle, then **Run** on an emulator or device.

`local.properties` is gitignored. Committed defaults keep placeholder values only.

## Architecture

Single-Activity MVVM:

```
ui/          Fragments, RecyclerView adapter, MapPlotView
viewmodel/   TrafficViewModel + LiveData
data/        Fetcher, XmlPullParser, Repository
model/       Situation, categories, delay levels
```

## Build APK (optional)

```bash
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

This repository is **source only** — no APK or secrets are committed.

## Attribution

Contains Traffic Scotland data. Situation icons are original vector artwork created for this coursework.
