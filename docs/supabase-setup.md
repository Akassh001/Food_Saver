# Supabase Setup

Apply migrations in order from `supabase/migrations` to a Supabase project. Required local Android values live in `android/local.properties`: `SUPABASE_URL`, `SUPABASE_ANON_KEY`, and `DEMO_MODE=false`.

Required services: Auth email/password, Postgres with PostGIS, Realtime, and Storage. Required buckets are `profile-images`, `hotel-images`, and `ngo-images`.

After migration, verify that RLS is enabled on `users`, `hotels`, `ngos`, `worker_hotel_links`, `ngo_requests`, `donations`, `worker_locations`, `notifications`, and `device_tokens`.