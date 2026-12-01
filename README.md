# AirStack — Jetpack Compose + Glance Air Quality Widget

Native Android Material 3 Expressive app + adaptive home-screen widget for **Surajkund (Faridabad)** and **Delhi** tracking **PM2.5, PM10, and PM1.0** from non-government sources only (CPCB/DPCC/HSPCB/SAFAR excluded).

## Included
- **In-app Apple-style Smart Stack** (`AppleSmartStack.kt`): vertically swipeable `VerticalPager` with depth scaling, side pill indicators, Surajkund / Delhi / PM1.0 Optical Nodes / CAMS 6h Sparkline cards.
- **Multiple Views**: `Stack`, `Dashboard (4×3)`, `Watchlist`, `Shapes (Pebble & 12-Lobe Scallop)`, and `Sources`.
- **Light, Pixel Dark & AMOLED Themes**: Instant theme toggle with full Material 3 contrast tokens.
- **Adaptive Home-Screen Glance Widget** (`AirQualityGlanceWidget.kt`): Morphs across `2×2`, `4×1`, `4×2`, and `4×3` launcher bounds using `SizeMode.Responsive`, with tap-to-flip stack cards and WorkManager 30-min background sync.
- **Live Non-Gov Sources**: [AirGradient Open Optical Network](https://www.airgradient.com/map/) (live PM1.0/PM2.5/PM10) + [Open-Meteo Copernicus CAMS](https://open-meteo.com/en/docs/air-quality-api).

## Build
Open in Android Studio (AGP 8.7+, JDK 17) or run:
```bash
gradle assembleDebug
```
Install `app/build/outputs/apk/debug/app-debug.apk`, then tap **Pin Adaptive Widget to Home Screen** inside the app.
