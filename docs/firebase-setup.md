# Firebase Setup

FoodSaver uses Firebase Cloud Messaging for Android push notifications.

1. Create a Firebase project.
2. Register Android package `com.foodsaver.app` and debug package `com.foodsaver.app.debug` if needed.
3. Add the app signing SHA fingerprints.
4. Download `google-services.json` into `android/app/google-services.json`.
5. Keep Firebase Admin/server credentials out of Android.
6. Store backend FCM sender credentials as Supabase Edge Function secrets.
7. Use the `device_tokens` table as the recipient token source.

The Android client registers token refreshes. Actual sending must be done by trusted backend code.