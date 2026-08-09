# Step 7 Integration Plan

## Audit summary

| Area | Status before Step 7 | Evidence / required work |
|---|---|---|
| Supabase client | Functional foundation | One Hilt-created client supports Auth, PostgREST, Realtime and Storage. Missing credentials are represented as configuration failure. |
| Configuration | Partial | `SUPABASE_URL`, `SUPABASE_ANON_KEY` and `DEMO_MODE` exist. Debug/release mode defaults need separation; no credentials are currently configured locally. |
| Database schema | Strong foundation | Initial migration creates users, hotels, NGOs, worker links, requests, donations, locations, PostGIS indexes, storage buckets and realtime publication. |
| RLS | Strong foundation with gaps | Participant-scoped donations/locations and owner-scoped writes exist. Step 7 requires receipt confirmation and worker assignment-response policies/RPCs. |
| Authentication | Partial | Session observation/restore/logout exist. Email/password login, signup and password recovery are missing from the repository contract and UI wiring. |
| Registration | Demo-only UI / partial repositories | Role profile insert repositories exist, but no atomic Auth + role profile completion mechanism is wired. |
| Role resolution | Functional foundation | Session provider reads the backend `users` row and routes by backend role/status. Worker approval is observable by Realtime. |
| Nearby NGO discovery | Backend functional | `nearby_ngos` PostGIS RPC and Kotlin mapping exist. Current Step 6 screens still read the demo state. |
| Worker approval | Backend functional, UI demo-bound | Secure `review_worker_hotel_link` RPC updates link and user status atomically. Production screen state is not wired. |
| NGO requests | CRUD foundation | Create/list/update/fulfil repositories exist. Production screen state is not wired. |
| Donations | Partial real workflow | Real create/list/detail/realtime and secure transition RPC exist. Worker acceptance/decline and NGO receipt confirmation are not modelled. UI is demo-bound. |
| Realtime | Partial | Repository flows use Supabase Realtime for a detail, worker link and location. Role-scoped collection/list flows and reconnection-aware refresh are missing. |
| Storage | Partial | Private buckets, owner policies, limits and upload/replace/signed URL exist. Android resizing/progress and production registration wiring are missing. |
| Network awareness | Implemented in Step 7 | A process-safe connectivity monitor drives a global offline banner; backend mutations are rejected while offline. |
| Dashboard/history | Demo-only UI | Pagination exists for donations, but role-specific queries, filters and backend metrics are missing. |
| Demo Mode | Functional | In-memory shared repositories and debug role switcher work. It must remain isolated from real data. |

## Step 7 implementation decisions

1. Keep Demo and Real implementations behind the existing repository interfaces; add an explicit `DataSourceMode` configuration value.
2. Debug builds may opt into Demo Mode; release builds default to Real Mode.
3. Add a migration for transactional profile creation from validated Auth metadata, worker assignment response, NGO receipt confirmation, public registration-hotel discovery and stricter transition validation. Role dashboards derive count-only metrics from participant-scoped donation data; scalable aggregate RPCs remain a follow-up before large production datasets.
4. Keep `donations.status = delivered` as the worker delivery state. NGO acknowledgement is represented separately by `receipt_confirmed_at` and `receipt_confirmed_by`.
5. Add `assignment_status` to distinguish assignment offered from worker accepted. Decline returns the donation to `accepted` and clears the worker so the hotel can reassign it.
6. Keep free-text quantity. Dashboard metrics must count records/partners only and must not total portions.
7. Extra Step 6 form fields remain frontend draft-only until a dedicated schema migration defines their semantics.
8. Realtime remains repository-owned; composables must not create channels.

## Requires Supabase dashboard configuration

- Apply every migration in order.
- Provide the project URL and anon key locally; never use the service-role key in Android.
- For client-driven atomic registration through Auth metadata, configure the documented email-confirmation flow. If email confirmation is enabled, users must confirm before login; the database trigger still creates profiles atomically.
- Confirm Realtime replication is enabled for the migrated tables.
- Configure Auth redirect URLs for password recovery.
- Create three test accounts and real hotel/NGO relationships as described in `real-backend-testing.md`.
- Add `google-services.json` only when real FCM testing is required.

## Current verification blocker

`android/local.properties` contains no Supabase URL or anon key. Code, migrations and offline tests can be verified locally, but a truthful multi-device real-backend acceptance result requires a configured Supabase project and three authenticated clients.
