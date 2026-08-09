# FoodSaver Manual Setup Checklist

## Supabase

1. Create or open the FoodSaver Supabase project.
2. Copy the project URL into `android/local.properties` as `SUPABASE_URL=`.
3. Copy the anon public key into `android/local.properties` as `SUPABASE_ANON_KEY=`.
4. Set `DEMO_MODE=false` for real backend testing.
5. Apply all SQL files in `supabase/migrations` in filename order.
6. Confirm PostGIS is enabled.
7. Confirm storage buckets exist: `profile-images`, `hotel-images`, `ngo-images`.
8. Confirm Realtime publication includes `worker_hotel_links`, `donations`, `worker_locations`, `ngo_requests`, and `notifications`.
9. Create three test accounts: hotel owner, NGO and worker.
10. Run the RLS checks from `docs/rls-policies.md` and document any failure before demo use.

## Firebase Cloud Messaging

1. Create a Firebase project for FoodSaver.
2. Add Android app package `com.foodsaver.app` and debug package `com.foodsaver.app.debug` if testing debug builds.
3. Add SHA-1/SHA-256 fingerprints for each debug/release signing key used.
4. Download `google-services.json`.
5. Place it at `android/app/google-services.json`.
6. Enable Cloud Messaging for the Firebase project.
7. Store Firebase server credentials only in a trusted backend environment, such as Supabase Edge Function secrets.
8. Implement or deploy the push sender Edge Function that reads `device_tokens` and sends event notifications.
9. Do not commit `google-services.json` if it contains project-specific secrets your team treats as private.

## Google Maps

1. Enable Maps SDK for Android in Google Cloud.
2. Restrict the key to Android apps and the FoodSaver package/signing fingerprints.
3. Add `MAPS_API_KEY=` to `android/local.properties`.
4. Rebuild and verify NGO discovery and live tracking map screens.

## Android Local Properties

Create `android/local.properties` from `android/local.properties.example` and include:

```properties
sdk.dir=C:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
SUPABASE_URL=
SUPABASE_ANON_KEY=
MAPS_API_KEY=
DEMO_MODE=false
```

## Release Signing

1. Create a release keystore outside the repository.
2. Add signing properties through local Gradle properties or Android Studio signing config.
3. Build a signed release APK/AAB from Android Studio.
4. Install and test the signed artifact before distribution.

## Required Acceptance Run

Use three devices or emulators:

1. Hotel owner registers and creates hotel.
2. NGO registers and creates request.
3. Worker registers and requests the hotel.
4. Hotel approves worker.
5. Hotel sends donation to NGO.
6. NGO accepts.
7. Hotel assigns worker.
8. Worker accepts, picks up and delivers.
9. Hotel and NGO observe live location while in transit.
10. NGO confirms receipt.
11. All histories and dashboards update.