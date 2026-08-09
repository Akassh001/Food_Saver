# FoodSaver Coding Standards

## 1. Kotlin

- Use Kotlin for application source; JavaScript and TypeScript are prohibited.
- Treat compiler warnings as defects. Avoid platform types, unchecked casts, and non-null assertions for user-reachable states.
- Prefer immutable data classes, sealed interfaces, exhaustive when expressions, and explicit visibility.
- Suspend functions perform one asynchronous operation; Flow represents streams and StateFlow represents observable state.
- Never use GlobalScope or unmanaged CoroutineScope. Propagate cancellation.

## 2. Naming and files

- Composables, classes, and interfaces use PascalCase; functions and properties use camelCase.
- Composable functions use descriptive nouns or UI intent and carry the Composable annotation.
- ViewModels end in ViewModel, immutable screen models in UiState, use cases in UseCase, repositories in Repository, and data sources in DataSource.
- Keep one primary public type per file and colocate focused tests in matching packages.
- Database identifiers remain snake_case at the data boundary.

## 3. Clean Architecture boundaries

- Composables render state and emit events; they do not query SDKs.
- ViewModels depend on use cases, not data implementations.
- Use cases depend on domain repository interfaces.
- Data repositories coordinate remote/local data sources and map external models.
- Domain modules contain no Android, Compose, Hilt, Firebase, Supabase, Room, or DataStore imports.
- Navigation, Context, Activity, and Android permissions do not cross into domain code.
- Feature implementations do not import one another or create circular dependencies.

## 4. Compose and Material 3

- Use Material 3 and MaterialTheme tokens.
- Every screen supports portrait phones and system font scaling.
- Interactive targets are at least 44 x 44 dp and expose meaningful semantics/content descriptions.
- Use LazyColumn/LazyRow for unbounded collections and stable keys for items.
- Forms handle IME insets, focus order, keyboard actions, scrolling, validation, and state restoration.
- Hoist state to the lowest responsible owner. Do not perform I/O during composition.
- Effects must have correct keys and deterministic cleanup.
- HTML, DOM APIs, browser routing, hover-only behavior, sidebars, and desktop layouts are prohibited.

## 5. ViewModel and state

- Expose immutable StateFlow; keep MutableStateFlow private.
- Collect flows in Compose with lifecycle-aware APIs.
- Model loading, content, empty, offline, permission-denied, and error states explicitly.
- Do not place Activity, View, NavController, SupabaseClient, or mutable DTOs in UiState.
- Security-sensitive mutations remain pending until the server confirms success.
- SavedStateHandle stores small route/restoration values, not secrets or large payloads.

## 6. Coroutines and Flow

- Inject dispatchers where deterministic tests require them.
- Keep blocking I/O off Main.
- Use structured concurrency and bounded retry with cancellation.
- Realtime/location flows use callbackFlow or supported SDK Flow APIs with awaitClose cleanup.
- Do not swallow CancellationException.
- Prevent stale responses from overwriting newer state by cancellation, version, timestamp, or request identity.

## 7. Dependency injection

- Use constructor injection whenever possible.
- Hilt modules provide third-party/framework types or bind interfaces.
- Scope only objects with a clear lifecycle; avoid application-wide mutable state.
- A Hilt graph must compile in production and test variants.

## 8. Data, Supabase, Room, and DataStore

- Supabase Kotlin SDK access stays in remote data sources.
- Raw table, RPC, channel, and bucket names do not appear in ViewModels or composables.
- Map external DTOs to domain models at repository boundaries.
- Enforce authorization with RLS/RPCs; client role checks are presentation only.
- Use Room only for an approved cache with schema migration, expiry, invalidation, and privacy rules.
- Use DataStore for small preferences. Do not store service keys or duplicate auth tokens.
- Define stable ordering, bounded results, and pagination for growing histories.

## 9. Security

- Never commit Supabase service-role keys, FCM server credentials, signing keys, passwords, JWTs, or unrestricted map keys.
- BuildConfig may contain only public client configuration; release key restrictions and RLS remain mandatory.
- Never log tokens, exact GPS coordinates, photo bytes, or unnecessary personal data.
- Keep cleartext traffic disabled.
- Request camera, location, and notification permissions in context and support denial/revocation.
- Background location is prohibited until the related decision and disclosure are approved.

## 10. Images, maps, location, and notifications

- Select images with Android Activity Result contracts and content URIs; load images with Coil.
- Validate image media type, size, metadata policy, and upload outcome before persisting references.
- Use Google Maps Compose behind an adapter and restrict its API key by package and signing certificate.
- Use Google Play Services Location behind an adapter and stop updates on every terminal path.
- Receive FCM through FirebaseMessagingService; never log tokens.
- Derive notification recipients on a trusted backend and make event delivery idempotent.

## 11. Error handling and logging

- Translate vendor exceptions into the shared domain error taxonomy at boundaries.
- User messages explain the safe next action and never expose SQL, stack traces, or vendor payloads.
- Retry only transient idempotent work with bounded backoff.
- Attach correlation identifiers to multi-step workflows without personal data.

## 12. Testing

- Unit-test ViewModels, use cases, validation, mappers, transition rules, recipient resolution, and error mapping.
- Use coroutine test dispatchers and test Flow emissions deterministically.
- Compose UI tests cover state rendering, accessibility semantics, touch behavior, forms, permissions, and navigation.
- Repository/integration tests cover Supabase contracts, Realtime mapping, Room migrations, DataStore behavior, and failures.
- RLS tests include allowed and denied matrices for every role and relationship.
- Defect fixes include regression tests at the lowest reliable layer.

## 13. Quality gates

Before merge, run:

```powershell
cd android
.\gradlew.bat compileDebugKotlin
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleDebug
```

Formatting, secret scanning, dependency review, and Android Studio Gradle sync must also pass. Comments explain architectural intent or external constraints rather than restating syntax.
