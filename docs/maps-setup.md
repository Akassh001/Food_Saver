# Maps Setup

FoodSaver uses Google Maps Compose.

1. Enable Maps SDK for Android in Google Cloud.
2. Create an Android-restricted API key for the FoodSaver package and signing fingerprints.
3. Add `MAPS_API_KEY=` to `android/local.properties`.
4. Rebuild the app.
5. Verify NGO discovery, pickup, delivery, and live tracking maps.

If no key is configured, real map screens must be treated as configuration-blocked during acceptance testing.