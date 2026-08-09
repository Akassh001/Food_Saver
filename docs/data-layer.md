# Android data layer

The domain layer contains immutable models, inputs, typed errors/results, pagination, lifecycle rules, and repository interfaces. It has no Android or Supabase dependency.

The data layer contains serializable Supabase DTOs, explicit DTO/domain mappers, repository implementations, error mapping, filtered realtime flows, and storage path generation. Supabase query builders never escape the data layer.

## Repository behavior

- All one-shot operations run on the injected IO dispatcher.
- Exceptions map to user-safe `AppError`; raw backend messages are not presented.
- List calls validate page size (1?100), request one look-ahead row, and return `PageResult`.
- Realtime methods are cold flows. Collection creates a filtered subscription; cancellation removes the underlying channel through the SDK flow lifecycle.
- Donation/approval state changes use trusted RPCs, not arbitrary row updates.
- Image repositories accept bytes plus MIME type, never Android content URI strings, and return one-hour signed URLs.

## Session routing

`SupabaseAppSessionProvider` observes the SDK auth session, DataStore onboarding state, and the current private profile. It feeds the Step 4 `AppSessionState`:

- missing configuration ? safe configuration error
- signed out/expired ? onboarding or public flow
- signed in with no profile ? profile setup required
- signed in with profile ? role/status graph
- network/profile failure ? recoverable safe error

The debug session controller remains in the debug source set only and is not bound in production.

## Local data

DataStore stores onboarding and notification preferences only. Supabase SDK owns persisted session handling; JWTs are not copied to DataStore. Room remains deferred because no cache ownership, retention, invalidation, or privacy policy has been approved.
