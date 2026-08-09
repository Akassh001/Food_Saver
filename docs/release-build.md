# Release Build

Release builds default to Real Mode because `DEMO_MODE=false` is hardcoded for the release build type.

Before release:

1. Configure Supabase URL and anon key.
2. Configure `google-services.json`.
3. Configure a restricted Maps API key.
4. Configure release signing outside the repository.
5. Confirm no service-role keys, database passwords, Firebase server credentials or private keys are committed.
6. Run `gradlew clean assembleRelease test lint`.
7. Install the signed artifact on an Android device and run the three-user workflow.

The checked build can produce an unsigned release APK only; distribution requires signing.