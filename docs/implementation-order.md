# FoodSaver Implementation Order

## 1. Sequencing principles

- Resolve state, identity, RLS, and privacy decisions before dependent UI.
- Build vertical slices in small increments that can be verified on an Android device/emulator.
- Establish server-enforced authorization before exposing cross-role data.
- Keep every phase independently demonstrable and traceable to PRD requirement IDs.
- Do not start Phase 2/3 PRD features during the MVP sequence.

## 2. Phases

### Phase 0 - Decision and contract gate

**Scope**

- Review all blocking contradictions in `assumptions-and-risks.md`.
- Decide worker email/login and verification flow.
- Decide worker acceptance and final NGO confirmation semantics.
- Decide cancellation matrix and active-delivery definition.
- Decide foreground/background tracking and permission-denial behavior.
- Decide how adjustable NGO-request coordinates are stored.
- Define role/relationship access matrix and photo/token privacy.
- Freeze measurable definitions for product targets.

**Verification gate**

- Approved decision records exist for every blocking item.
- Lifecycle diagram, schema, RLS matrix, and acceptance criteria agree.
- No code depends on an unresolved state or identity assumption.

### Phase 1 - Project and quality foundation

**Scope**

- Establish the native Kotlin/Gradle project with Jetpack Compose, Material 3, and Android API 26+ support.
- Define Clean Architecture packages and dependency rules from `architecture.md`.
- Configure Navigation Compose, ViewModel/StateFlow, Hilt, local configuration, error taxonomy, logging redaction, and Gradle test commands.
- Define debug/release build types suitable for Android device and FCM testing.

**Verification gate**

- Clean install, type-check, lint, unit-test, and Android build succeed.
- Public role selection and placeholder role graphs render without unauthorized cross-navigation.
- No secrets are committed or bundled beyond intended public client configuration.

### Phase 2 - Database, migrations, and security baseline

**Scope**

- Add versioned migrations for PostGIS and the seven PRD entities.
- Add resolved constraints, indexes, timestamps, storage buckets, RPC contracts, transition functions, and cleanup operations.
- Implement RLS for each role and relationship.
- Add `nearby_ngos` RPC contract and server-side lifecycle/assignment authorization.

**Verification gate**

- Migrations apply cleanly from an empty database and can be repeated in CI/test environments.
- Automated RLS tests prove allowed access and deny cross-role/cross-organisation access.
- Illegal donation transitions and unapproved worker assignments fail atomically.
- No user can read another user's FCM token.

### Phase 3 - Authentication and session routing

**Scope**

- Implement role selection, email/password login, session persistence, splash validation, logout, and role/status navigation gates.
- Implement resolved email verification behavior.
- Create thin auth service/repository boundaries and typed errors.

**Verification gate**

- AUTH-01 and AUTH-06 through AUTH-08 pass on Android.
- Active users reach only their role graph; pending/rejected workers remain restricted.
- Restart preserves a valid session; logout removes access and stale subscriptions/state.

### Phase 4 - Role registration and media upload

**Scope**

- Implement Hotel, Worker, and NGO forms with validation, GPS pin capture, image selection/upload, and safe profile creation.
- Implement worker hotel search/selection and pending join request.
- Handle partial registration/upload failures according to the resolved transaction strategy.

**Verification gate**

- AUTH-02 through AUTH-05 pass, including photo upload and account status.
- Required data maps to the correct entities and invalid input cannot create partial usable accounts.
- Registration meets accessibility checks and is measured against the three-minute target.

### Phase 5 - Worker approval workflow

**Scope**

- Build Staff screen sections for pending and approved workers.
- Implement approve/reject operations and restricted worker status refresh.
- Integrate approval/rejection notification events after the notification foundation is available; until then verify a durable server event/outbox contract if selected.

**Verification gate**

- STF-01 through STF-04 pass for two separate hotels and workers.
- Only the owning Hotel Owner can review a link.
- Approved workers become assignable; rejected workers follow the resolved retry flow.

### Phase 6 - NGO requests and NGO discovery

**Scope**

- Implement NGO food-request creation with resolved coordinate persistence.
- Implement PostGIS nearby NGO search with default 10 km radius.
- Implement distance-sorted list, OpenStreetMap pins, NGO profile details, and tap-to-call.

**Verification gate**

- NGO-01 and HOT-01 through HOT-03 pass with known coordinates and boundary-distance fixtures.
- Map/list results identify the same NGOs in the same distance order.
- Offline, map-tile failure, location denial, empty, and error states are usable.
- Food-type filtering is included only if its priority contradiction is explicitly resolved as MVP.

### Phase 7 - Donation offer and NGO decision

**Scope**

- Create a donation offer for a selected NGO in `pending`.
- Build NGO offer list/detail and atomic accept/decline.
- Set actor/timestamps and protect against duplicate taps/concurrent decisions.

**Verification gate**

- HOT-04, NGO-03, and NGO-04 pass.
- Only the target NGO can decide a pending offer.
- A concurrent second decision receives a conflict and creates no invalid state.
- Pending, accepted, and cancelled data are correct and role-scoped.

### Phase 8 - Worker assignment and response

**Scope**

- List approved workers and assign one to an accepted donation atomically.
- Build worker assignment card with required pickup/destination details.
- Implement worker accept/decline according to the resolved MVP scope and state model.

**Verification gate**

- HOT-07, WRK-02, and WRK-03 pass.
- Only an approved worker linked to the donating hotel can be assigned.
- Only the assigned worker can act; reassignment cannot leak prior access.

### Phase 9 - Worker execution and location producer

**Scope**

- Implement Android location permission UX and resolved app-state tracking mode.
- Start location watch after worker acceptance and upsert at the 30-second cadence.
- Show NGO map/route and tap-to-call.
- Implement Picked Up and Delivered actions, tracking stop, and terminal data cleanup trigger.

**Verification gate**

- WRK-04 through WRK-09 pass under permission granted, denied, revoked, offline, screen-off, and resumed scenarios required by the resolved design.
- Only the assigned approved worker can write location or transition the donation.
- Location stops at every terminal/invalidating condition and no stale watcher survives logout.

### Phase 10 - Live tracking consumers and receipt confirmation

**Scope**

- Build Hotel and NGO live maps with authorized Realtime subscriptions.
- Show worker contact only during the permitted delivery window.
- Implement NGO receipt confirmation according to the resolved state model.
- Add reconnect/latest-position behavior and subscription cleanup.

**Verification gate**

- HOT-09 and NGO-05 through NGO-07 pass.
- A location update is visible to both authorized parties within the defined latency target and to no one else.
- Terminal confirmation deletes GPS data at the resolved point.
- Reconnect does not create duplicate listeners or regress to an older position.

### Phase 11 - Push notification vertical slice

**Scope**

- Configure Firebase Android integration and runtime notification permission behavior.
- Register/refresh/revoke tokens using the resolved device-token model.
- Implement trusted, idempotent Edge Function delivery for all Must Have events.
- Implement foreground display and authorized notification-tap routing.

**Verification gate**

- HOT-05, HOT-06, HOT-08, STF-04, WRK-01, WRK-10, NGO-02, and all Must Have lifecycle notification cases pass.
- Duplicate database events do not create duplicate logical notifications.
- Invalid tokens are retired; tokens never appear in peer-facing responses or logs.
- Delivery instrumentation supports the agreed notification metric definition.

### Phase 12 - Histories and accountability

**Scope**

- Implement Hotel and NGO histories required by the MVP prioritisation.
- Implement Worker personal history if confirmed as MVP from the role permissions.
- Define ordering, empty states, pagination/bounds, and role scoping.

**Verification gate**

- NGO-08 and MVP history acceptance criteria pass; Hotel history is complete and isolated by hotel.
- Cancelled and delivered records display consistently with the resolved lifecycle.
- Users cannot infer or retrieve unrelated organisation history.

### Phase 13 - Resilience, performance, accessibility, and security hardening

**Scope**

- Implement the resolved cache/offline policy and graceful degradation.
- Profile cold start, navigation, Realtime, location cadence/accuracy, and storage/database use.
- Complete accessibility, privacy, abuse, concurrency, RLS, logging, and secret scans.
- Test cleanup, token rotation, session expiry, and integration outages.

**Verification gate**

- Every non-functional criterion has repeatable evidence or a documented external limitation.
- All Must Have acceptance checks pass on supported Android versions.
- Security test suite has no critical/high findings; precise location and credentials are absent from logs.

### Phase 14 - MVP release candidate

**Scope**

- Produce a signed Android release candidate and execute full three-role end-to-end scenarios.
- Validate free-tier budgets and operational runbooks for Supabase, FCM, storage, and OpenStreetMap failures.
- Finalize traceability from PRD requirement to test evidence.

**Verification gate**

- Product owner accepts the Must Have checklist.
- Release has no unresolved blocking decision or critical defect.
- Android 8.0/API 26+ compatibility and installation are verified on representative devices.
- Out-of-scope features are absent.

## 3. Phase 2/3 isolation

Worker decline-with-reason, worker removal, operating-hours validation, food-type filtering, notification inbox, profile editing, certificates, ratings, dashboards, admin panel, OAuth, dark mode, payments, household donors, multilingual UI, VoIP, AI prediction, web, and iOS release do not enter this MVP order unless the PRD is formally revised.
