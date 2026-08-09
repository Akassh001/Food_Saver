# FoodSaver

FoodSaver is an Android-first native application for coordinating surplus-food donations between Hotel Owners, Delivery Workers, and NGOs.

This repository contains the native Android FoodSaver application, reusable design system, typed role navigation, offline Demo Mode, and the Supabase-backed multi-role workflow. Real Mode requires local Supabase configuration and the checked-in migrations; no secrets are committed.

## Technology

- Kotlin, Kotlin Coroutines, Flow, and StateFlow
- Jetpack Compose and Material 3
- Navigation Compose
- MVVM with Clean Architecture boundaries
- Hilt dependency injection
- Supabase Kotlin SDK: Auth, PostgREST, Realtime, and Storage
- Firebase Cloud Messaging
- Google Maps Compose and Google Play Services Location
- DataStore preferences and Room cache dependencies
- Coil image loading and Kotlin Serialization
- JUnit and Compose UI testing

There is no React Native, Expo, JavaScript, TypeScript, NativeWind, React Navigation, HTML, or browser runtime.

The superseded JavaScript project is preserved under `_legacy-react-native/` for recovery only. It is ignored by Git and is not included in Gradle, Android Studio, compilation, tests, or the APK.

## Open in Android Studio

Open the [android](./android) directory as the Android Studio project.

Requirements:

- Android Studio 2026.1.1 or another version compatible with Android Gradle Plugin 8.13
- Android SDK Platform 36
- JDK 17 or newer; Android Studio's bundled JBR is supported

Copy android/local.properties.example to android/local.properties and preserve the existing sdk.dir value. Add only local development configuration:

```properties
SUPABASE_URL=
SUPABASE_ANON_KEY=
MAPS_API_KEY=
```

The Supabase anon/publishable key is public client configuration protected by RLS. Never put a service-role key in the app. Empty Supabase values show a configuration screen instead of crashing.

Backend migrations, local setup, and RLS verification are documented in [docs/backend-setup.md](./docs/backend-setup.md), [docs/supabase-local-development.md](./docs/supabase-local-development.md), and [docs/rls-policies.md](./docs/rls-policies.md).

## Firebase

To enable FCM:

1. Register Android package com.foodsaver.app in Firebase.
2. Download google-services.json.
3. Place it at android/app/google-services.json.
4. Sync Gradle and build again.

The Google Services plugin is applied only when that file exists. FCM auto-initialization remains disabled until the future notification consent flow enables it.

## Build and verification

From the repository root:

```powershell
cd android
.\gradlew.bat compileDebugKotlin
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

The debug APK is generated at android/app/build/outputs/apk/debug/app-debug.apk.

## Source structure

```text
android/app/src/main/java/com/foodsaver/app/
  core/       Android integrations, navigation, DI, shared UI
  data/       Repository implementations and data sources
  domain/     Models, repository interfaces, use cases
  feature/    Isolated role and workflow presentation packages
```

Room must not become a general offline mirror. Add its first database/entity only after cache ownership, expiry, invalidation, and privacy are decided.

## Demo build

See [docs/demo-guide.md](docs/demo-guide.md). Debug Demo Mode defaults to enabled and can be set explicitly with `DEMO_MODE=true` in `android/local.properties`; release builds default to Real Mode. See [docs/real-backend-testing.md](docs/real-backend-testing.md) for the three-device acceptance runbook.

