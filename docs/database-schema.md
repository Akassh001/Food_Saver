# Database Schema

FoodSaver schema is defined by versioned migrations in `supabase/migrations`.

Core tables:

- `users`: public profile, role, account status and audit timestamps.
- `hotels`: hotel owner profile, address, coordinates, food type and capacity.
- `ngos`: NGO profile, address, coordinates, needed food type and operating details.
- `worker_hotel_links`: worker join request and approval relationship.
- `ngo_requests`: NGO food need/request records.
- `donations`: donation lifecycle, worker assignment, assignment response and receipt confirmation.
- `worker_locations`: current active worker location per donation.
- `notifications`: persistent user notification inbox.
- `device_tokens`: restricted FCM recipient tokens.

Authoritative lifecycle changes are performed through database RPCs rather than direct client status updates.