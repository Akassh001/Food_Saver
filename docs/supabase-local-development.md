# Supabase local development

## Prerequisites

Install Docker Desktop and Supabase CLI. From the repository root:

```powershell
supabase start
supabase db reset
supabase status
```

`db reset` applies migrations then `supabase/seed.sql`. Seed identities contain no password and cannot sign in. Create disposable login users through local Studio/Auth for access tests, then create matching `public.users` rows with the intended role/status using the local administrative SQL console.

Set Android local values from `supabase status`:

```properties
SUPABASE_URL=http://10.0.2.2:54321
SUPABASE_ANON_KEY=LOCAL_ANON_KEY
```

Use `10.0.2.2` from the Android emulator; a physical device needs a reachable LAN host and local firewall rule.

## Integration verification

Use three or more disposable Auth users and execute the matrix in `docs/rls-policies.md` with each user's JWT/SDK session. Verify both allowed and denied cases. Reset afterward.

Useful checks:

```powershell
supabase db lint
supabase db reset
```

Also inspect `pg_policies`, `pg_indexes`, `pg_proc`, publication tables, and Storage bucket settings. Unit tests do not require Supabase; RLS claims require this integration run.
