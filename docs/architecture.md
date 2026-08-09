# FoodSaver Architecture

## 1. Architectural intent

FoodSaver is a native Android application written in Kotlin. It uses Jetpack Compose and Material 3 for UI, Navigation Compose for routing, ViewModel plus StateFlow for presentation state, Hilt for dependency injection, and coroutines/Flow for asynchronous work.

The client uses the Supabase Kotlin SDK for Auth, PostgREST database access, Realtime, and Storage. Firebase Cloud Messaging provides push notifications. Google Maps Compose is the approved map boundary, Google Play Services Location provides device location, DataStore stores small preferences, Room is introduced only for an approved cache, and Coil loads images.

No React Native, Expo, JavaScript, TypeScript, HTML, browser API, browser routing, or web layout belongs in the Android application.

```mermaid
flowchart TD
  C["Jetpack Compose screens"] --> VM["ViewModel / StateFlow"]
  VM --> UC["Use cases"]
  UC --> R["Repository interfaces"]
  R --> DR["Repository implementations"]
  DR --> RS["Remote data sources"]
  DR --> LS["Local data sources"]
  RS --> SK["Supabase Kotlin SDK"]
  LS --> DS["DataStore"]
  LS --> RM["Room when approved"]
  UC --> A["Location / FCM / image / map adapters"]
  H["Hilt"] --> VM
  H --> UC
  H --> DR
  H --> A
```

## 2. Dependency rules

1. Composables render immutable state and emit user events.
2. ViewModels convert use-case results and Flows into screen UI state.
3. Use cases contain one business operation and depend on domain repository interfaces.
4. Data-layer repositories coordinate remote and local data sources and map DTOs to domain models.
5. Supabase table names, RPC names, storage buckets, and SDK types stay inside remote data sources.
6. Android, Firebase, maps, image, and location APIs stay behind platform adapters.
7. Domain code has no Android, Compose, Supabase, Firebase, Room, or DataStore dependency.
8. Lower layers never navigate or render UI.
9. Hilt modules bind interfaces and third-party clients; constructors remain the default injection mechanism.
10. Supabase RLS and trusted server functions enforce authorization. Client role checks are presentation controls only.

## 3. Package structure

```text
com.foodsaver.app/
  core/
    common/
    datastore/
    database/
    di/
    location/
    navigation/
    network/
    notifications/
    ui/
  data/
    datasource/
      local/
      remote/
    repository/
  domain/
    model/
    repository/
    usecase/
  feature/
    auth/
    hotel/
    worker/
    ngo/
    donations/
    staff/
    tracking/
    notifications/
    history/
    profile/
    foundation/
```

Feature packages may depend on domain and core UI/navigation contracts. Features do not import other feature implementations. Shared domain rules are not copied into role packages.

## 4. Layer definitions

### 4.1 Screens and presentation

Each route-level screen is a composable designed for Android portrait orientation. Screens collect lifecycle-aware StateFlow values, render loading/content/empty/offline/error states, and send events to a ViewModel.

Use Compose primitives such as Scaffold, Column, Row, LazyColumn, Button, TextField, and Dialog. All controls have accessible semantics and a minimum 44 x 44 dp touch area. Forms account for system bars, IME insets, focus movement, scrolling, and keyboard actions.

No composable calls Supabase, Room, Firebase, or location APIs directly.

### 4.2 Reusable UI components

Reusable Material 3 components live under core/ui and remain role-neutral: buttons, fields, status badges, cards, permission explanations, feedback states, image fields, and map containers.

Use MaterialTheme tokens rather than arbitrary colors and dimensions. Coil renders remote/local images. Image selection uses Activity Result APIs such as PickVisualMedia and TakePicture with content URIs; raw filesystem paths are not shared.

### 4.3 ViewModels and presentation state

One ViewModel owns each screen or cohesive navigation flow. Public state is exposed as StateFlow of an immutable UI-state data class. Events call explicit methods; mutable flows remain private.

ViewModels launch work in viewModelScope, never hold Activity/View references, and translate domain errors to presentation messages. One-off navigation or snackbar effects use a deliberate event mechanism and are not hidden inside persistent state.

### 4.4 Use cases

Use cases implement application operations such as session bootstrap, registration, worker approval, nearby NGO discovery, donation transitions, assignment, tracking, notification registration, and history retrieval.

A use case validates workflow invariants, coordinates repositories/adapters, and returns domain results. It does not know about Compose, navigation controllers, Android contexts, or Supabase SDK types.

### 4.5 Repositories

Domain repository interfaces describe intent rather than table CRUD. Data implementations coordinate remote/local sources, map DTOs, define cache policy, and translate vendor failures into domain errors.

Multi-row registration, assignment, lifecycle transitions, notification outbox writes, and cleanup must use transactional server RPCs/functions where partial client calls could corrupt state.

### 4.6 Supabase access

A single lazy Supabase Kotlin client provider installs Auth, Postgrest, Realtime, and Storage using the OkHttp Ktor engine. It reads the URL and anon/publishable key from generated BuildConfig values sourced from uncommitted local.properties.

The public client key is not authorization. Service-role keys and FCM server credentials never enter the APK. RLS, constraints, RPCs, PostGIS, and server-side recipient resolution remain authoritative.

### 4.7 Authentication

Supabase Auth owns credential/session tokens. DataStore may store non-secret onboarding and session-related preferences but never service keys or copied JWTs. Startup obtains the persisted Supabase session, loads the users profile, validates role/status, and selects the authorized navigation graph.

Logout clears the Supabase session, sensitive in-memory state, active Realtime channels, tracking, and the device-token association according to the approved token model.

### 4.8 Realtime

Realtime adapters expose cold Flow streams scoped to one authorized donation. Collection begins only for an active destination and stops when the lifecycle owner stops, the route exits, logout occurs, or the donation becomes terminal.

Reconnect first fetches the authoritative row, then resumes incremental events. Incoming identifiers and timestamps are validated before presentation state changes.

### 4.9 Location

The location adapter uses Google Play Services Location behind an interface. Runtime permission is requested in context and denial/revocation remains usable.

Tracking starts only after worker acceptance, permission grant, and server validation. Background location and foreground-service permissions remain disabled until the unresolved PRD requirement is approved. The watcher stops for terminal state, cancellation, invalid assignment, logout, or authorization failure.

### 4.10 Notifications

FoodSaverMessagingService is the Android FCM entry point. Token registration, rotation, retirement, and message routing delegate to protected application operations once implemented. Tokens are never logged.

Android 13+ notification permission is requested only after an in-app explanation. FCM auto-initialization stays disabled until consent and Firebase configuration are available. Notification destinations are re-authorized after session bootstrap.

### 4.11 Maps

Map UI uses Google Maps Compose through a feature-neutral adapter. API keys come from uncommitted local.properties and must be Android-application restricted in Google Cloud.

If an OpenStreetMap-compatible solution is approved later, it must replace the adapter without leaking provider types into domain or ViewModel layers.

### 4.12 Local persistence

DataStore stores small preferences such as onboarding completion and user-selected settings. Room is used only after a cache has a defined owner, schema, expiry, invalidation policy, and privacy classification.

Supabase remains the source of truth for shared donation state, staff membership, and live location. No cache may authorize an operation or claim a server transition succeeded.

### 4.13 Navigation

Navigation Compose owns a single-activity route graph. Public, Hotel Owner, Delivery Worker, and NGO graphs are selected by session role/status. Role destinations use bottom navigation where appropriate; detail flows use nested composable routes.

Routes are Kotlin-serialization types and carry identifiers rather than mutable database records. Logout or role invalidation clears the protected back stack. Notification/deep-link routes resolve only after authorization.

### 4.14 Validation

Presentation validation provides immediate field feedback. Use cases enforce cross-field and workflow invariants. Server/database constraints and RLS enforce integrity and security.

Quantity units, photo limits, operating-hours format, worker identity, NGO verification, and lifecycle ambiguities remain explicit decisions rather than guessed validation rules.

### 4.15 Error handling

Vendor exceptions are mapped at data-source boundaries into validation, authentication, authorization, conflict, not-found, offline/timeout, permission, integration, capacity, and unexpected domain failures.

User messages remain actionable. Logs exclude passwords, access/refresh tokens, FCM tokens, exact GPS coordinates, photo payloads, and unnecessary personal data.

## 5. Donation transition guard

Until the unresolved lifecycle decisions are approved, the minimum PRD transition guard remains:

| From | To | Actor |
|---|---|---|
| none | pending | Hotel Owner for own hotel and selected NGO |
| pending | accepted | Receiving NGO |
| pending | cancelled | Receiving NGO decline or donating Hotel Owner cancel |
| accepted | assigned | Donating Hotel Owner using an approved linked worker |
| assigned | in_transit | Assigned Worker after acceptance |
| in_transit | delivered | Assigned Worker; NGO confirmation semantics unresolved |
| nonterminal | cancelled | PRD permits cancellation but actor/timing rules remain unresolved |

Every transition is checked atomically on the server against authenticated actor, relationship, and current state.

## 6. Quality gates

- Gradle sync and assembleDebug succeed with JDK 17+.
- Kotlin compilation, Android lint, unit tests, and available Compose tests pass.
- Architecture tests or review prevent presentation/data dependency inversion.
- RLS tests cover positive and negative role/relationship access.
- Android device tests cover permission denial, process recreation, offline behavior, Realtime reconnect, notification routing, and location cleanup.
- No secret scan finds server credentials, tokens, or unrestricted map keys.

## 7. Decisions still required

Do not infer worker email identity, NGO verification ownership, final receipt confirmation, worker decline state, cancellation permissions, background tracking, NGO-request coordinates, multi-device token policy, cache semantics, or public-photo privacy. They remain recorded in assumptions-and-risks.md.
