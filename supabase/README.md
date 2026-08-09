# Local Supabase

Install the Supabase CLI, then run `supabase start` and `supabase db reset` from the repository root. The reset applies migrations and `seed.sql`. Seed identities intentionally cannot sign in; create test login users through Studio/Auth and attach matching profiles when performing role-based integration tests.

Never use production credentials or a service-role key in Android configuration. See `docs/supabase-local-development.md` for verification steps.
