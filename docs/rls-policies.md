# Row Level Security policies

RLS is enabled on all seven application tables. The Android anon key is identification/configuration, not authorization.

| Resource | Read | Write |
|---|---|---|
| users | Own private row only | Own safe fields only; role/status cannot be changed |
| hotels | Authenticated workflow-safe details | Owner creates/updates own row |
| NGOs | Authenticated discovery/workflow details | NGO user creates/updates own row |
| worker links | Worker or linked hotel owner | Worker creates pending request; owner review uses RPC |
| NGO requests | Owner, plus authenticated users for open discovery | NGO owner creates/updates/fulfils |
| donations | Hotel owner, recipient NGO, assigned worker | Hotel creates pending; transitions use RPC |
| worker locations | Active donation participants only | Assigned worker upserts/deletes current row |

Direct updates to worker approval and donation lifecycle columns are revoked. Database triggers additionally protect user role/status.

## Storage

All buckets are private and limited to JPEG, PNG, or WebP files up to 5 MiB.

- `profile-images/{userId}/profile.jpg`: owner access; share with signed URLs only.
- `hotel-images/{hotelId}/cover.jpg`: owner writes; authenticated reads for workflow display.
- `ngo-images/{ngoId}/cover.jpg`: owner writes; authenticated reads for discovery/workflow display.

## Verification matrix

Do not claim these passed until run against local Supabase:

1. Hotel owner reads/edits own hotel but cannot edit another.
2. Worker creates own pending request but cannot approve it.
3. Correct hotel owner reviews their pending request.
4. NGO edits only its own profile/request.
5. Unrelated user cannot read a donation.
6. Assigned worker can read donation and upsert active location.
7. Unassigned worker cannot read donation/location.
8. Hotel and NGO participants can read active location.
9. Valid transition succeeds; skipped/unauthorized transition fails.
10. Role/status and FCM token remain inaccessible across users.
