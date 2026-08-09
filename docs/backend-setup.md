# Backend setup

## Managed Supabase project

1. Create a Supabase project for each environment.
2. In SQL Editor or CI, apply every file in `supabase/migrations` in filename order.
3. Confirm PostGIS is enabled and the `public` schema is exposed through the Data API.
4. Enable email/password Auth. Do not copy a service-role key into Android.
5. Confirm Realtime replication contains only `worker_hotel_links`, `donations`, `worker_locations`, and `ngo_requests`.
6. Confirm the three private Storage buckets exist.
7. Copy `android/local.properties.example` to `android/local.properties`, preserve `sdk.dir`, and add the project URL and anon/publishable key.
8. Register the Android app with Firebase and add the uncommitted `android/app/google-services.json` when notification work begins.

The Android app reads configuration only through `SupabaseConfig`. Empty values render a recoverable configuration error. UI code never reads BuildConfig.

## Applying migrations

With a linked CLI project:

```powershell
supabase login
supabase link --project-ref YOUR_PROJECT_REF
supabase db push
```

Review the generated diff before pushing to a shared environment. Run Security Advisor after every policy change.

## Manual checks

- Auth email templates, redirect URLs, email verification, and rate limits.
- PostGIS availability and geographic index usage.
- Realtime table publication.
- Storage MIME/size limits and signed URL behavior.
- Firebase project, SHA fingerprints, and device delivery.
- The unresolved product decisions in `docs/assumptions-and-risks.md`.
