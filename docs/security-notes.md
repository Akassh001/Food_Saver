# Security notes

- Android contains only the Supabase project URL and public anon/publishable key.
- Service-role keys, database passwords, Firebase server credentials, signing keys, and real `google-services.json` remain uncommitted.
- Authorization is enforced by RLS, constraints, grants, and narrowly scoped RPCs. Role-based navigation is not security.
- User role/account status, worker approval, donation status, and lifecycle timestamps are server-managed.
- FCM tokens are visible only on the owning private user row and must never be logged.
- Precise location exists only as one latest row for an assigned active donation and is removed at terminal completion/cancellation.
- Realtime publication and queries are table- and relationship-scoped; no whole-table unfiltered subscriptions are used.
- Logs must exclude tokens, passwords, FCM tokens, private profiles, and precise coordinates.
- Images use private buckets and signed URLs; only validated MIME types and files up to 5 MiB are accepted.
- Android DataStore never contains JWTs. The Supabase SDK session store is the single token owner; its storage behavior must be re-reviewed when the SDK version changes.
- Registration remains a multi-system operation (Auth/database/storage/link). Step 6 must define compensation/retry before implementing UI.
- The final recipient-confirmation semantics, worker-decline/reassignment behavior, account verification process, and location deletion trigger remain explicit PRD decisions in the risk register.
