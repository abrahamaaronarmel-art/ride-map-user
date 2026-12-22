# RideMap — MVIT Campus Bus Tracker (Native Android)

Native Android app built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Google Maps SDK for Android (`maps-compose`)**.

## Features & Screens
1. **Map** — Live Google Map centered on Manakula Vinayagar Institute of Technology (MVIT), Kalitheerthalkuppam, Puducherry (`11.9226, 79.6269`), custom light map styling (`res/raw/map_style_ridemap.json`), dashed route polyline, custom bus marker chips (`Bus 03`, `Bus 12`, `Bus 07`), search bar, recenter & zoom controls, and floating **Priority Bus** card with Pin and Set Alert actions.
2. **Routes** — Searchable & filterable (`All`, `Moving`, `Idle`, `Campus`) list of MVIT buses with registration badges, bus thumbnails, live status dots, and Priority highlight.
3. **Board** — Official MVIT route notice boards (`1yr BUS ROUTES` and `BUS ROUTES`) with departure timings and quick Call/Message actions for the Bus Incharge (`Ramesh K.`).
4. **Services** — Student **Bus Pass**, **Reported** issues (with submission), and **Notifications** alerts.
5. **Profile** — Student profile card (`User`, `Institute: MVIT`, `Register Number: 2024-MVIT-084`), **Map Settings**, **How to Use**, **Privacy Policy**, and **Logout**.

## Adding Your Google Maps API Key
Open `local.properties` in the project root and replace `YOUR_GOOGLE_MAPS_API_KEY` with your real **Maps SDK for Android** key from Google Cloud Console:

```properties
MAPS_API_KEY=AIzaSy...your_key_here
```

Then rebuild the APK:
```powershell
.\gradlew.bat assembleDebug
```

## Output APK Location
`app\build\outputs\apk\debug\app-debug.apk`
