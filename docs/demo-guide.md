# FoodSaver Demo Guide

## Enable demo mode

Demo mode is enabled by default when `DEMO_MODE` is absent. To make it explicit, copy `android/local.properties.example` to `android/local.properties` and set:

```properties
DEMO_MODE=true
```

No Supabase URL, Firebase file, or Maps key is required for demo mode. Never add production secrets to source control.

## Build and install

Open `android/` in Android Studio, use the bundled JDK 17, sync Gradle, and run the `app` debug configuration. From a terminal:

```powershell
cd android
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Demo entry options

On Login, use the small Hotel, Worker, or NGO demo shortcuts. Passwords are not shown or required. Normal-looking email/password validation remains available for presentation.

The development-only role switcher is under Profile > Settings. It supports Hotel Owner, Approved Worker, Pending Worker, Rejected Worker, and NGO. It is compiled only into debug builds.

## Guaranteed demonstration sequence

1. Use the Hotel shortcut and open the Hotel dashboard.
2. Open Find NGOs, select Helping Hands Chennai, and choose Offer Food Donation.
3. Enter `Vegetable biryani` and `25 food packets`, complete the safety checks, and submit.
4. Open the new Pending donation.
5. Go to Profile > Settings and switch to NGO.
6. Open Donations, select the new offer, and accept it.
7. Switch to Hotel Owner in Settings, open Donations, select the accepted donation, and assign Karthik Raj.
8. Switch to Approved Worker, open Deliveries and the assignment, then accept it.
9. Open Pickup Map and mark the food picked up.
10. On Active Delivery, observe deterministic simulated route progress and mark it delivered. Complete the handover confirmation.
11. Switch to NGO, open the delivered item on the dashboard, and confirm receipt.
12. View NGO History, then switch to Hotel Owner to show the completed donation and updated dashboard metrics.

Additional paths: Hotel Staff can review Naveen Kumar's pending request; NGO Requests can publish a new request; Notifications supports item navigation and Mark All as Read.

## Reset demo data

Open Profile > Settings and select Reset Demo Data. This restores the original Chennai organisations, donations, worker approvals, requests, notifications, and metrics.

## Simulated features

- Authentication and role sessions
- Supabase database/realtime updates via in-memory repository implementations
- Map surface, markers, route, distance, and controlled worker movement
- Push-notification inbox contents
- Image selection result display
- Contact calls open the Android dialer but do not place calls

All role views use one singleton observable state, so changes remain consistent during normal navigation and role switching. Data resets when the process is killed unless Reset is used sooner.

## Real-service-ready features

Production Supabase repositories, the Kotlin SDK client, FCM service, Google Maps Compose dependency, Android location source, DataStore, Room dependencies, Coil, Hilt, and repository interfaces remain intact. Set `DEMO_MODE=false` only after valid service configuration and backend policies are available.

## Known limitations

- The demo map is intentionally simulated when a Maps key is unavailable.
- Push messages are represented in the local inbox; delivery from FCM requires `google-services.json` and Firebase setup.
- Demo changes are in memory and do not survive a process restart.
- Camera/gallery selection uses Android's photo picker; selected images are not uploaded in demo mode.
- No real support message, dispute, payment, rating, or admin feature is created.

## Troubleshooting

- Configuration error on launch: confirm `DEMO_MODE=true`, then rebuild so BuildConfig is regenerated.
- Stale data: use Settings > Reset Demo Data.
- Maps shows the illustrated surface: expected without `MAPS_API_KEY`.
- Firebase warning during Gradle sync: expected without `google-services.json`; the plugin is applied only when that file exists.
- Build uses the wrong Java version: select Android Studio's bundled JBR/JDK 17.
- No device found: start an Android emulator or enable USB debugging, then run `adb devices`.
