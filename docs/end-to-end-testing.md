# End-to-End Testing

Use three Android devices or emulators against one Supabase project with `DEMO_MODE=false`.

1. Hotel owner registers and creates a hotel.
2. NGO registers and creates a food request.
3. Worker registers and requests to join the hotel.
4. Hotel approves the worker.
5. Hotel discovers the NGO and creates a donation.
6. NGO receives and accepts the offer.
7. Hotel assigns the approved worker.
8. Worker receives and accepts the assignment.
9. Worker marks picked up.
10. Hotel and NGO observe `in_transit` state and live worker location.
11. Worker marks delivered.
12. NGO confirms receipt.
13. Hotel, NGO and worker histories/dashboard counts update.

Record exact account IDs, donation ID, timestamps, observed realtime behavior, push notification behavior, and any failed RLS/permission checks.