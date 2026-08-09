# Real Backend Testing

## Purpose and current verification state

This runbook validates the Step 7 acceptance path against one real Supabase project and three Android clients. It does not treat compilation or Demo Mode as proof that the real workflow works.

Current local status: `android/local.properties` has an empty `SUPABASE_URL` and `SUPABASE_ANON_KEY`, so the real multi-device scenario cannot be executed in this workspace yet. A Real Mode build shows a safe configuration screen instead of crashing.

## Required configuration

1. Create or select a Supabase project.
2. Apply `supabase/migrations/202608060001_backend_foundation.sql`, then `supabase/migrations/202608080001_real_workflow.sql` in order.
3. In `android/local.properties`, set only:

   ```properties
   SUPABASE_URL=https://PROJECT_REF.supabase.co
   SUPABASE_ANON_KEY=YOUR_ANON_KEY
   DEMO_MODE=false
   MAPS_API_KEY=YOUR_ANDROID_MAPS_KEY
   ```

4. Never place the service-role key, database password, or Firebase service credentials in the Android project.
5. Configure the Supabase Auth password-reset redirect URL. Decide whether test accounts require email confirmation; if enabled, confirm each email before login.
6. Confirm Realtime replication contains `users`, `worker_hotel_links`, `donations`, and `worker_locations` after migrations.
7. For FCM testing, add the Android app in Firebase and place the project-specific `google-services.json` in `android/app/`. This file remains local/secret-managed.
8. Install the same Real Mode debug APK on three devices/emulators. Use distinct accounts and keep all clients online.

## Accounts

- Device A: Hotel Owner account and its generated `hotels` row.
- Device B: NGO account and its generated `ngos` row.
- Device C: Worker account with a pending `worker_hotel_links` row targeting Device A's real hotel ID.

Worker registration must select the hotel from the backend-loaded hotel dropdown. A typed hotel name is not accepted as an ID.

## Registration checks

For each role, sign up once and inspect the database:

| Role | Rows created atomically | Expected status |
|---|---|---|
| Hotel Owner | `auth.users`, `public.users`, `public.hotels` | user `active` |
| NGO | `auth.users`, `public.users`, `public.ngos` | user `active` |
| Worker | `auth.users`, `public.users`, `public.worker_hotel_links` | user/link `pending` |

Retrying with the same email must show an account-conflict error and must not create duplicate public rows. If the trigger rejects invalid metadata, the Auth insert transaction must fail with no orphan public profile.

## Main three-device scenario

| Step | Actor/action | Expected database state | Expected realtime result |
|---:|---|---|---|
| 1 | Hotel creates donation for NGO | `donations.status=pending`; timestamps other than `created_at` null | NGO offer list gains the row |
| 2 | NGO accepts | `status=accepted`, `accepted_at` set | Hotel details/list show Accepted |
| 3 | Hotel assigns approved worker | `status=assigned`, `worker_id` set, `assignment_status=pending`, `assigned_at` set | Worker dashboard gains assignment |
| 4 | Worker accepts | `assignment_status=accepted`, `assignment_accepted_at` set | Hotel sees accepted assignment data |
| 5 | Worker marks picked up | `status=in_transit`, `picked_up_at` set | Hotel and NGO show In Transit |
| 6 | Worker publishes location while delivery is active | one upserted `worker_locations` row for worker/donation | Hotel and NGO tracking observers update |
| 7 | Worker marks delivered | `status=delivered`, `delivered_at` set; active location row removed/stopped | Hotel and NGO show Delivered |
| 8 | NGO confirms receipt | status stays `delivered`; `receipt_confirmed_at/by` set | All clients show completed/confirmed state |
| 9 | Open history on all devices | same donation appears in each participant history | newest-first role result |

Also test NGO Decline: a pending donation becomes `cancelled`. Test Worker Decline: the donation returns to `accepted`, worker and assignment timestamps are cleared, and the hotel can assign another approved worker.

## Security checks

Run these with normal anon-key authenticated clients, never the SQL editor or service role:

- Hotel A cannot select/update Hotel B's private profile or donation details outside RLS visibility.
- NGO A cannot update NGO B.
- A worker cannot execute `review_worker_hotel_link`.
- A hotel cannot assign a worker unless the worker is active and has an approved link to that hotel.
- A worker cannot see another worker's assignments or locations.
- An unrelated user cannot read a donation or worker location.
- `pending -> delivered`, pickup before assignment acceptance, duplicate receipt confirmation, and actions by the wrong role all fail.
- Client updates cannot change `users.role` or `users.status`.

Record the HTTP/PostgREST result and confirm the UI displays a safe message without raw SQL, JWTs, or stack traces.

## Offline and recovery checks

1. Open a populated dashboard, disable connectivity, and confirm the global Offline banner appears.
2. Attempt a lifecycle mutation; it must not show success or advance state.
3. Restore connectivity and confirm subscriptions resume. If a row changed while offline, leave and re-enter the role graph if the SDK does not automatically refresh, and record the behavior as a defect.
4. Force-stop/relaunch each client and verify session restoration and backend role/status routing.

## Common failures

- Configuration screen: URL or anon key is blank, or the build was not rebuilt after editing `local.properties`.
- Profile incomplete: Auth account predates the profile trigger or invalid registration metadata prevented role rows.
- Worker remains pending: link was not reviewed, the `users` realtime event is unavailable, or the link targets another hotel.
- Donation not visible: migrations/realtime publication not applied, RLS participant relationship is wrong, or the client is in Demo Mode.
- Permission denied on lifecycle action: stale status, wrong role, wrong worker, or assignment not accepted.
- Map unavailable: `MAPS_API_KEY` missing or Android package/SHA restriction is incorrect.
- Push unavailable: `google-services.json` absent or FCM token registration is not configured. Realtime workflow testing can continue without push.

## Evidence to retain

For a release sign-off, retain timestamps/screenshots from all three devices, donation row snapshots after each transition, RLS negative-test results, Gradle/test/lint reports, and the exact APK SHA-256. Do not retain tokens or credentials.