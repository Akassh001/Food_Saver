
# FoodSaver Assumptions, Contradictions, and Risks

## 1. Handling rule

The PRD is the source of truth. This register records contradictions, unclear requirements, and risky technical assumptions without deciding them. Items marked **Blocker** require an explicit product/architecture decision before the affected phase. ???Provisional constraint??? means only a safe boundary for planning, not a resolved requirement.

## 2. Contradictions and specification gaps

| ID | Severity | PRD statements in tension | Impact / decision required | Provisional constraint |
|---|---|---|---|---|
| C-01 | Blocker | Worker registration requires name, phone, password, photo, and Hotel selection, but login is email/password; `users.email` is unique and non-null; email verification is required. | Define Worker email capture/verification and the actual login identifier. | Do not invent synthetic emails or switch to phone auth without a PRD decision. |
| C-02 | Blocker | A rejected Worker can search for a different Hotel, while `users.status` and `worker_hotel_links.status` both contain rejected/pending concepts; cardinality/uniqueness is absent. | Decide whether account status or link status gates access, whether multiple/sequential links are allowed, and how approval activates the Worker. | Treat Hotel approval as relationship-specific; final account behavior remains undecided. |
| C-03 | Blocker | Must Have lifecycle says ???deliver -> confirm???; Worker Delivered sets `status = delivered`; NGO confirmation also sets `status = delivered`; schema has no delivered-awaiting-confirmation/confirmed state or confirmation timestamp. | Define authoritative completion, allowed actor/order, status(es), timestamps, notification point, history point, and GPS deletion point. | Do not add a state or collapse confirmation silently. |
| C-04 | Blocker | Worker can accept/decline, and tracking begins ???on accept,??? but no Worker-accepted status/field/timestamp exists; assignment immediately sets `assigned`. | Define how acceptance is persisted and audited and when NGO/Hotel may see Worker details/location. | Do not infer acceptance from first GPS row. |
| C-05 | High | WRK-03 makes decline Must Have, while WRK-11 decline/revert/reassign is Should Have and Phase 2 says decline-with-reason. | Decide the MVP effect of Decline, whether reason is excluded, and how reassignment becomes possible. | UI cannot expose a destructive Decline with undefined state behavior. |
| C-06 | Blocker | ???Live GPS tracking??? is central, but the named `watchPositionAsync()` flow is foreground-oriented and the PRD does not state screen-off/background behavior; users are assumed to have tracking during delivery. | Decide whether tracking must continue with app backgrounded/screen locked; define Android foreground-service/background permission UX and build implications. | Do not claim continuous live tracking beyond verified app states. |
| C-07 | High | Location updates are described as upserts every 30 seconds, but data flow says a ???new location row??? drives Realtime; the table has no unique key on Worker/donation. | Decide single latest row versus location history and add the necessary uniqueness/event semantics. | Privacy requirement favors one latest row, but this is not a final schema decision. |
| C-08 | Blocker | NGO-01 requires auto-filled, adjustable request GPS; `ngo_requests` has no latitude/longitude/location fields. | Decide whether request coordinates belong on each request or mutate/reference the NGO profile. | Do not discard the adjusted location or overwrite NGO profile silently. |
| C-09 | High | Hotel permissions say NGO search is filtered by distance and food type; Phase 2 makes food-type filtering Should Have. | Decide whether food-type filtering is MVP Must Have or Phase 2. | MVP plan includes distance only unless the priority is formally changed. |
| C-10 | High | Executive summary calls the app cross-platform; constraints and Out of Scope make MVP Android-only/no iOS deployment. | Clarify whether cross-platform means codebase potential or supported product. | Test/release only Android MVP; avoid claiming iOS support. |
| C-11 | High | Product narrative mentions food discarded by households; Household/individual donor support is repeatedly excluded. | Clarify external messaging so it does not imply household accounts. | No household donor flows or entities. |
| C-12 | Blocker | RLS says users can access only their own data, while each workflow requires controlled cross-role access to profiles, donations, contacts, and locations. | Approve an explicit relationship/state-based field-level access matrix. | RLS must deny by default and grant only workflow-required projections. |
| C-13 | High | NGOs are called verified; manual verification is assumed; no verifier role/process/state is defined and the admin panel is out of scope/deferred inconsistently to Phase 2/3. | Define who verifies, where verification status is stored, and whether unverified NGOs can register/discover/accept. | Do not add a web admin panel or pretend registration equals verification. |
| C-14 | High | PRD says ???all 7 tables,??? which is correct, but authentication identities also exist in Supabase Auth and registration spans Auth plus profile/organisation/link/storage writes. | Define rollback/recovery for partial registration and identity/profile reconciliation. | No usable role account should exist with missing required profile/link data. |
| C-15 | High | NGO request posting is Must Have, but Hotel donation creation targets an NGO directly and has no `ngo_request_id`; request fulfillment/discovery linkage is unspecified. | Define whether requests are informational, discoverable, matched to donations, and how/when `fulfilled` is set. | Do not infer automatic matching or fulfillment. |
| C-16 | High | ???Any step??? may be cancelled, but the table names only NGO decline or Hotel cancel and gives no actor/timing/timestamp/reason rules. | Approve a cancellation transition matrix, terminal behavior, notifications, assignment/location cleanup, and audit fields. | Never allow cancellation through a generic unrestricted status update. |
| C-17 | Medium | Worker personal history is a role permission, but section 11 Must Have specifies donation history only for Hotel and NGO. | Decide Worker history MVP priority and fields. | Do not let Worker history delay explicit Must Have Hotel/NGO history without a priority decision. |
| C-18 | High | Security requires email verification, but functional requirements do not define verification screens, resend, expiry, or whether unverified users can use the app. | Define full verification gate and recovery UX for each role. | Unverified-account access cannot be guessed. |
| C-19 | Medium | Out of Scope says admin dashboard deferred to Phase 2; MoSCoW lists web admin panel under Could Have Phase 3; user instruction explicitly prohibits a web admin panel. | Align roadmap language. | No web admin panel in this implementation foundation. |
| C-20 | Medium | Ratings are Non-Goal/Out of Scope for this version but appear as Could Have Phase 3. | Clarify whether ???out of scope??? means MVP or entire planned product. | No ratings in the requested implementation plan. |

## 3. Unclear product and data decisions

| ID | Severity | Unclear requirement | Decision required |
|---|---|---|---|
| U-01 | High | Hotel ownership cardinality is not specified. | Can one owner manage one or multiple Hotels, and can a Hotel have multiple owners? |
| U-02 | High | Required fields and formats conflict with nullable schema cells (phones, descriptions, photos, food details, timestamps). | Approve definitive required/optional rules and database nullability. |
| U-03 | High | Food quantity/capacity are free text; units, maximums, servings, and comparison logic are absent. | Define capture/display units and validation without adding analytics. |
| U-04 | Medium | Food type uses `veg/non-veg/both`, while NGO request food type has no constraint and ???filter by food type??? semantics are unclear. | Define canonical values and compatibility/matching rules. |
| U-05 | Medium | Default radius is 10 km but ???configurable radius??? appears in value proposition; allowed range/control is absent. | Define whether users may change radius in MVP and its min/max. |
| U-06 | High | ???Route??? is required, but only map tiles are integrated; no routing engine/API or external-navigation handoff is specified. | Choose straight-line display, external maps handoff, or an approved free routing provider and usage limits. |
| U-07 | Medium | Distance on Worker assignment card is not defined as Hotel-to-NGO, Worker-to-NGO, road route, or straight-line distance. | Define origin, method, units, and refresh behavior. |
| U-08 | High | Active delivery window for contact/location visibility is not defined. | Define starting/ending states and post-delivery access retention. |
| U-09 | High | GPS deletion says ???after confirmation,??? but cleanup mechanism, audit proof, and failure retry are absent. | Define synchronous/asynchronous cleanup, retention tolerance, and evidence. |
| U-10 | High | Offline mode says cached data plus error, while users are assumed online; cache contents, duration, encryption, stale labeling, and offline mutations are absent. | Define read cache scope, freshness, storage security, and prohibited offline writes. |
| U-11 | Medium | Hotel cancel UI is referenced only in lifecycle text. | Define eligible screens, confirmation UX, reason, and statuses from which cancellation is allowed. |
| U-12 | Medium | History fields, ordering, filtering, pagination, and inclusion of cancelled/pending records are unspecified. | Define minimum Hotel/NGO/Worker history contract. |
| U-13 | Medium | Operating hours are free text, yet later validation/filtering is planned. | Define MVP display format and timezone; do not implement filtering unless reprioritized. |
| U-14 | Medium | Phone visibility/tap-to-call lacks consent, formatting, and invalid-number behavior. | Define normalized phone format and relationship/state visibility. |
| U-15 | High | Account recovery, password reset, change-email, deletion, and FCM token cleanup are not specified. | Decide which auth lifecycle operations are required for MVP/security operations. |
| U-16 | Medium | Donation timestamps lack defaults/timezone and cancellation/confirmation timestamps. | Approve UTC/timezone-aware storage and the complete audit timestamp set after lifecycle decision. |
| U-17 | High | Photo constraints and ???no personal metadata exposed??? have no size/type/metadata-removal rules. | Define file limits, compression, EXIF handling, filenames/paths, and retention. |
| U-18 | High | Single `users.fcm_token` implies one device, but multi-device login, token rotation, reinstall, shared device, and logout behavior are unspecified. | Decide one-token overwrite versus device-token entity and lifecycle. |
| U-19 | Medium | ???Relevant party??? for cancellation and recipients for Worker-delivered versus NGO-confirmed events are ambiguous. | Approve a complete event-recipient matrix. |
| U-20 | Medium | Manual NGO verification and Hotel authenticity have no operational owner or evidence standard. | Define the non-web operational procedure and authorization to update verification state. |

## 4. Technical and operational risks

| ID | Likelihood / impact | Risk | Mitigation or validation needed |
|---|---|---|---|
| T-01 | High / High | A 10 m GPS accuracy target cannot be guaranteed across Android devices, indoor areas, battery modes, or weak signals; a 30-second cadence also affects perceived movement. | Define percentile/device/environment measurement and display accuracy/staleness; test representative devices. |
| T-02 | High / High | Foreground-only location APIs may stop or throttle when the app is backgrounded, locked, killed, or battery-optimized. | Resolve C-06, validate native build behavior, and provide explicit operational UX. |
| T-03 | Medium / High | FCM does not provide a simple guaranteed device-delivery receipt matching ???95% delivered within 60 seconds???; Doze, permissions, OEMs, and network affect delivery. | Define measurable proxy/instrumentation and percentile/sample window; do not equate FCM API success with device receipt. |
| T-04 | Medium / High | Public read photo URLs conflict with privacy/control goals and may expose predictable or permanent personal/profile media. | Approve bucket/object policy, opaque paths, metadata stripping, and deletion/retention. |
| T-05 | High / High | ???Client-side validation??? alone is bypassable. | Enforce integrity and authorization with DB constraints, RLS, and transactional server functions as well as client validation. |
| T-06 | Medium / High | Storing all secrets in `.env` is misleading: the Supabase anon/public value is shipped to the client, while service-role/FCM secrets must never be shipped. | Classify configuration by trust boundary and scan release bundles/repository. |
| T-07 | Medium / High | Supabase Edge Functions do not inherently run on every database event without an explicit trigger/webhook/outbox design; retries can duplicate FCM notifications. | Select and test an idempotent event trigger/delivery design with observability. |
| T-08 | Medium / High | Public OpenStreetMap tile infrastructure has usage policies, no SLA, and may not support production load/offline caching assumptions. | Review current tile policy before release, set attribution, rate/caching behavior, and a degradation/runbook plan without assuming paid fallback. |
| T-09 | Medium / Medium | The PRD references OpenStreetMap while the approved native foundation currently selects Google Maps Compose; provider cost, API-key restrictions, attribution, and final approval remain unresolved. | Confirm the map provider before feature implementation and verify API 26+, attribution, pins, and failure states on a device. |
| T-10 | High / High | FCM cannot initialize without a Firebase Android application and `google-services.json`; those project credentials are not present in the repository. | Configure Firebase manually in Android Studio/Firebase Console and verify foreground/background delivery on a Google Play-enabled device. |
| T-11 | Medium / High | Stated Supabase free-tier capacity/SLA and quotas may change and may not include a 99.9% SLA. | Verify current plan terms before launch; add capacity monitoring and graceful failure. PRD target remains a target, not a vendor guarantee. |
| T-12 | Medium / High | One latest `worker_locations` row improves privacy but Realtime upserts/reconnects can deliver stale/out-of-order updates. | Use authoritative timestamps, unique row semantics, reconnect fetch, and stale-event rejection after C-07. |
| T-13 | Medium / High | Realtime RLS filters and cross-role joins are easy to misconfigure, exposing precise location. | Add adversarial RLS/subscription tests across unrelated Hotels/NGOs/Workers. |
| T-14 | Medium / High | Registration spans Auth, database, storage, and links without a global transaction; failures can orphan identities or files. | Define staged registration, compensation/retry, and reconciliation after C-14. |
| T-15 | Medium / High | Concurrent NGO decisions, assignment/reassignment, duplicate Worker taps, and retries can corrupt statuses or send duplicate notifications. | Use compare-and-transition server operations, transactions, idempotency, and conflict UX. |
| T-16 | Medium / Medium | Free-tier database/storage ceilings may be consumed by photos, logs/events, and location data faster than expected. | Set photo limits, avoid location history unless approved, monitor usage, and load-test retention assumptions. |
| T-17 | Medium / Medium | A cold start under 3 seconds and navigation under 300 ms depend on device definition, cache state, build type, network, and measurement method. | Define benchmark device/build/data/network, sample count, and percentile. |
| T-18 | Medium / Medium | A three-minute registration target conflicts with lengthy forms, photo upload, GPS selection, email verification, and variable network. | Usability-test the complete resolved flow; separate active input time from verification/network waiting only if approved. |
| T-19 | Medium / Medium | Cached profile/contact/location data may remain on shared/lost devices after logout or terminal delivery. | Minimize persisted sensitive data, define encryption/expiry, and clear it on logout/relationship loss. |
| T-20 | Medium / High | Zero budget and ???all tools free tier??? create vendor lock-in and service-suspension risk with no funded failover. | Define usage alerts, quotas, degradation behavior, data export/backup, and an operational escalation plan. |

## 5. PRD assumptions requiring validation

| ID | PRD assumption | Validation before reliance |
|---|---|---|
| A-01 | All users have Android 8.0+ smartphones. | Validate target users/device distribution and test API 26 plus representative newer OEMs. |
| A-02 | All users have internet during app usage. | Validate field connectivity; reconcile with required cached/offline behavior. |
| A-03 | NGOs are genuine and manually verified. | Define and exercise the manual process, evidence, owner, and data state. |
| A-04 | Workers are Hotel employees trusted by the owner. | Confirm approval plus RLS is sufficient; define removal/relationship expiry priority. |
| A-05 | Hotels have surplus food during operating hours. | Confirm no inventory/scheduling workflow is required in MVP. |
| A-06 | Workers will grant GPS permission. | Usability-test consent; define denial/revocation and delivery reassignment behavior. |
| A-07 | Firebase project and Android configuration are correct. | Add reproducible environment/setup validation and a signed Android build smoke test. |
| A-08 | Free tiers are sufficient and stable. | Verify current quotas/terms and model storage, database, Edge Function, bandwidth, and notification usage. |

## 6. Required decision order

Before schema and feature implementation, close in this order:

1. `C-01`, `C-02`, `C-18`: identity, Worker login, verification, and account/link state.
2. `C-03` through `C-07`, `C-16`: lifecycle, Worker response, confirmation, cancellation, tracking mode, and location-row semantics.
3. `C-08`, `C-09`, `C-15`: NGO request coordinates, discovery/filter priority, and request-donation relationship.
4. `C-12`, `C-13`, `U-08`, `U-17`, `U-18`, `U-20`: RLS, verification, contact/location/photo/token privacy.
5. Remaining data, offline, routing, history, metric, and operational decisions.

The approved answers must update architecture, schema, implementation gates, and acceptance criteria together. Until then, this register is intentionally unresolved.
