# FoodSaver Technical Plan

## 1. Purpose and source

This document translates FoodSaver PRD v1.0 (August 2026) into an implementation foundation. The PRD remains authoritative. Open contradictions and missing decisions are recorded in [assumptions-and-risks.md](./assumptions-and-risks.md); they are not resolved here.

## 2. Product scope

FoodSaver is an Android-first mobile coordination platform for urban surplus-food redistribution. It connects hotels that donate food, hotel-approved delivery workers who transport it, and NGOs that receive it. The MVP provides role-based email/password access, profile registration with photos and GPS coordinates, NGO discovery, NGO food requests, worker approval and assignment, donation state management, lifecycle push notifications, live worker location sharing, tap-to-call coordination, and donation history.

The client is a native Android application written in Kotlin with Jetpack Compose, Material 3, Navigation Compose, ViewModel/StateFlow, Hilt, coroutines, and Flow. Supabase provides PostgreSQL, Auth, Realtime, Storage, and Edge Functions through the Supabase Kotlin SDK. PostGIS supports proximity queries; Firebase Cloud Messaging provides push notifications; Google Maps Compose provides maps; Google Play Services Location provides device location; Android Activity Result APIs provide image selection.

### Product targets

- Donation completion rate: at least 85%.
- Hotel post to NGO acceptance: under 15 minutes.
- NGO acceptance to worker assignment: under 10 minutes.
- Live GPS accuracy: at most 10 metres.
- Push delivery: at least 95% within 60 seconds.
- Cold start to interactive: under 3 seconds on a mid-range Android device.

## 3. User roles and authorization intent

### Hotel Owner

Registers and manages one hotel profile; discovers nearby NGOs; sends donations; reviews worker join requests; assigns approved workers; observes active delivery status and location; and reviews hotel donation history.

### Delivery Worker

Registers against a selected hotel; remains pending until approved; receives, accepts, or declines assignments; views destination/contact details; shares location during an accepted active delivery; records pickup and delivery; and views personal delivery history.

### NGO

Registers an NGO profile; posts food requests; receives, accepts, or declines donation offers; views assigned worker contact and live location; confirms receipt; and reviews received-donation history.

Authorization must derive from the authenticated user and server-enforced relationships, not from client navigation alone. Exact cross-role access rules require the policy decisions listed in the risk register.

## 4. Functional requirements

### Authentication and registration

- Role selection before registration: Hotel Owner, Worker, or NGO.
- Hotel registration captures owner identity/contact, password, hotel profile, GPS pin, food type, capacity, and photo.
- Worker registration captures identity/contact, password, photo, hotel selection, and a join request; access remains pending until approval.
- NGO registration captures identity/contact, password, profile, GPS pin, food needs, people served, operating hours, and photo.
- Supabase Auth email/password login, persisted sessions, and logout back to role selection.
- Email verification is named by the security section, but its required UX and worker email source are unresolved.

### Hotel donation and NGO discovery

- Discover NGOs using a PostGIS-backed `nearby_ngos` query with a default 10 km radius.
- Present results as OpenStreetMap pins and a distance-sorted list.
- Show NGO photo, description, food need, people served, operating hours, and tap-to-call number.
- Create a donation for a selected NGO with food description and quantity in `pending` status.
- Notify the NGO of a new offer and the hotel of NGO acceptance or decline.
- Assign only an approved worker; notify the worker immediately.
- Show the assigned worker on a live map.
- Realtime donation badge updates are Should Have, not MVP Must Have.

### Staff management

- Separate approved workers from pending join requests.
- Approve or reject pending links and notify the worker.
- Removing an approved worker is Should Have.

### Worker delivery

- Show assigned delivery details: food, quantity, pickup address, NGO name, distance, route, and NGO tap-to-call number.
- Allow accept or decline; decline/reassignment behavior is Should Have and underspecified for MVP.
- On acceptance, request Android location permission and begin 30-second location upserts.
- Set `in_transit` when Picked Up is tapped.
- Set `delivered` and stop tracking when Delivered is tapped.
- Notify NGO and hotel at each worker-driven status change.
- Provide personal delivery history as stated in the role permissions, although it is absent from the Must Have prioritisation list.

### NGO requests and donation handling

- Post a food request with type, quantity, description, and auto-filled but adjustable GPS location.
- Receive and inspect hotel donation offers.
- Accept or decline an offer in one action.
- Observe the assigned worker's live location and tap-to-call contact during delivery.
- Confirm receipt and complete the donation.
- View full received-donation history.

### Notifications

FCM notifications are required for: new hotel offer, NGO accept/decline, worker assignment, worker approval/rejection, pickup, delivery, cancellation, and the lifecycle events stated by the PRD. Sending belongs in a trusted backend path, not the mobile client. Retry, idempotency, token refresh, and delivery measurement need design decisions.

## 5. Donation status lifecycle

The literal PRD state set is:

```text
pending -> accepted -> assigned -> in_transit -> delivered
    \---------- eligible cancellation path ----------> cancelled
```

| Status | Entry event | Authorized actor stated by PRD | Required notification |
|---|---|---|---|
| `pending` | Hotel submits donation | Hotel Owner | NGO |
| `accepted` | NGO accepts | NGO | Hotel Owner |
| `assigned` | Hotel assigns approved worker | Hotel Owner | Worker |
| `in_transit` | Worker taps Picked Up | Assigned Worker | NGO and Hotel Owner |
| `delivered` | Worker taps Delivered or NGO confirms receipt | Assigned Worker or NGO | Hotel Owner and Worker, per lifecycle table |
| `cancelled` | NGO declines or hotel cancels | NGO or Hotel Owner | Relevant party |

All transitions must be enforced atomically in the backend and timestamp columns set in the same transaction. The PRD does not define a separate worker-accepted or NGO-confirmed state, even though the prioritisation describes both deliver and confirm; this blocks a definitive final-state model and is logged as `C-03` in the risk register.

## 6. Non-functional requirements

### Performance and realtime

- Cold start under 3 seconds on a mid-range Android device.
- Navigation transitions under 300 ms.
- Active-delivery location updates every 30 seconds.
- Realtime live-location latency under 2 seconds.

### Reliability and capacity

- Target 95% of FCM notifications delivered within 60 seconds.
- PRD target of 99.9% Supabase uptime.
- MVP must stay within the stated free-tier ceilings: 500 MB database, 1 GB storage, and 50 MB Edge Function memory.

### Usability and accessibility

- Registration completable in under 3 minutes.
- Tap targets at least 44 x 44 dp and body text at least 14sp.
- Android 8.0/API 26 and above.
- English-only Android MVP.

### Offline behavior and privacy

- When offline, show cached data plus an error message; cache scope, freshness, and permitted offline actions are unresolved.
- Store worker coordinates only during an active delivery and delete them after confirmation.
- Store profile photos in Supabase Storage using public read URLs without exposing personal metadata.

## 7. Security requirements

- Supabase Auth with JWT-based sessions and email verification.
- Row Level Security enabled on all seven tables.
- Role and relationship checks for every read/write; client-side role routing is not authorization.
- A worker cannot perform delivery actions until the hotel owner has approved the worker-hotel link.
- Worker location is visible only to the assigned worker, the donating hotel's owner, and the receiving NGO for the active donation.
- FCM tokens remain server-side and are never returned to other users.
- All Supabase calls use HTTPS.
- Inputs are validated before inserts; database constraints and server-side authorization must also protect trust boundaries.
- Environment configuration is excluded from version control. A Supabase service-role key and FCM credentials must never ship in the client; the client may use only the intended public/anon configuration under RLS.
- GPS rows are removed after the terminal confirmation point once that point is defined.

## 8. Database entities

| Entity | Purpose | Key relationships and fields |
|---|---|---|
| `users` | Shared identity/profile and role | Auth-linked UUID; name, unique email, phone, role, photo URL, FCM token, account status, created timestamp |
| `hotels` | Donor organisation profile | Owner -> `users`; name, description, address, coordinates, photo, food type, capacity, phone |
| `worker_hotel_links` | Worker membership approval | Worker -> `users`; hotel -> `hotels`; pending/approved/rejected and review timestamps |
| `ngos` | Receiving organisation profile | User -> `users`; description, address, coordinates, photo, food type needed, people served, hours, phone |
| `ngo_requests` | NGO-posted food need | NGO -> `ngos`; food type, quantity, description, open/fulfilled status, created timestamp |
| `donations` | Donation aggregate and lifecycle | Hotel, NGO, nullable worker; food details, lifecycle status, created/accepted/assigned/picked-up/delivered timestamps |
| `worker_locations` | Current/live worker coordinates | Worker and donation references; coordinates and updated timestamp |

PostGIS and `nearby_ngos()` provide geographic distance search. Required schema corrections or additions are not assumed; gaps are listed in [assumptions-and-risks.md](./assumptions-and-risks.md).

## 9. External integrations

| Integration | Responsibility | Boundary |
|---|---|---|
| Supabase Auth | Registration, login, JWT session, verification | Auth adapter and authentication service |
| Supabase PostgreSQL/PostGIS | Seven entities, transactions, proximity search | Typed Supabase gateway plus repositories |
| Supabase Realtime | Donation/location subscriptions | Realtime subscription service with scoped channels and cleanup |
| Supabase Storage | Hotel, NGO, and worker photos | Media repository with validation and metadata handling |
| Supabase Edge Functions | Trusted notification orchestration | Server-only FCM credentials, event validation, idempotency |
| Firebase FCM | Android push delivery | Token registration, refresh, invalid-token cleanup, notification routing |
| OpenStreetMap | Map tiles | Map adapter; usage-policy and availability risks apply |
| Google Play Services Location | Runtime permissions and worker GPS sampling | Location data source with lifecycle/cleanup controls |
| Android Activity Result APIs and Coil | Camera/gallery selection and image loading | Presentation adapter before upload validation |
| Navigation Compose | Single-activity route graph and role bottom navigation | Kotlin-serialization route contracts |

PDF/certificate generation appears only as a later-phase concept and is not an MVP dependency.

## 10. Out of scope

The foundation must not introduce:

- Payments, tips, or monetary transactions.
- Household or individual donor accounts.
- Food quality ratings or feedback.
- AI food-demand prediction.
- Multilingual support; MVP is English-only.
- In-app voice/video calling or VoIP; only `tel:` tap-to-call.
- A web application or web admin panel.
- iOS App Store deployment for the MVP.
- Social sharing.
- Google OAuth, dark mode, analytics dashboards, donation certificates, notification inbox, profile editing, worker removal, operating-hours filtering/validation, food-type search filtering, or decline-with-reason unless promoted from their PRD Phase 2/3 priority.

## 11. Delivery governance

- Each requirement keeps its PRD ID in tickets, tests, commits, and release evidence.
- Database migrations and RLS policies are version-controlled and reviewed before dependent UI work.
- Every phase in [implementation-order.md](./implementation-order.md) ends with a runnable, testable gate.
- A decision record must close each blocking item in [assumptions-and-risks.md](./assumptions-and-risks.md) before the affected feature is implemented.
- MVP acceptance is governed by [acceptance-criteria.md](./acceptance-criteria.md).
