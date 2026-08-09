# FoodSaver MVP Acceptance Criteria

## 1. Use of this checklist

This checklist converts every requirement explicitly marked **Must Have** in PRD sections 5 and 11 into observable acceptance tests. Each item must pass on a supported Android device against production-equivalent Supabase/FCM configuration. Requirements affected by unresolved PRD contradictions remain testable only after the cited decision is approved; the checklist does not silently choose an answer.

For data-isolation cases, test with at least two Hotels, two Workers, and two NGOs belonging to different relationships. Unless a case says otherwise, an unauthorized direct API attempt must fail as well as the UI action being absent.

## 2. Authentication and registration

### AUTH-01 - Role selection

- [ ] A signed-out user must choose exactly one of Hotel Owner, Worker, or NGO before a registration form is shown.
- [ ] The selected role opens the matching form and cannot be changed by altering client-submitted profile data after authorization is established.

### AUTH-02 - Hotel Owner registration

- [ ] The form captures owner name, email, password, phone, hotel name, address, GPS pin, description, food type, capacity, and hotel photo.
- [ ] Valid submission creates the authenticated user and linked Hotel profile with all captured values and uploaded photo.
- [ ] Missing/invalid required input blocks submission with a field-specific message and creates no usable partial Hotel account.

### AUTH-03 - Worker registration

- [ ] The form captures worker name, phone, password, profile photo, a searched/selected Hotel, and submits a join request.
- [ ] Valid submission creates the Worker identity/profile and a pending link to the selected Hotel.
- [ ] The login identifier/email behavior passes the approved resolution of `C-01`; no placeholder or fabricated email is used silently.

### AUTH-04 - Pending Worker account

- [ ] A newly registered Worker has pending status and cannot enter delivery screens or perform delivery operations.
- [ ] Approval by the selected Hotel activates only that authorized link/account behavior.

### AUTH-05 - NGO registration

- [ ] The form captures name, email, password, phone, address, GPS pin, description, food type needed, people served, operating hours, and NGO photo.
- [ ] Valid submission creates the authenticated user and linked NGO profile with all captured values and uploaded photo.
- [ ] Invalid input creates no usable partial NGO account.

### AUTH-06 - Email/password login

- [ ] A valid verified/eligible user can log in with email and password through Supabase Auth and reaches only the correct role/status graph.
- [ ] Invalid credentials show a safe error and reveal neither whether an email exists nor any vendor/stack detail.
- [ ] Worker login passes the approved `C-01` identity decision.

### AUTH-07 - Session persistence

- [ ] After a successful login, terminating and reopening the app restores a still-valid session without another login.
- [ ] An expired/revoked session returns the user to the signed-out flow and clears sensitive state/subscriptions.

### AUTH-08 - Logout

- [ ] Logout ends the Supabase session, clears role-sensitive local state and active subscriptions/watchers, and returns to role selection.
- [ ] Android back navigation cannot reopen an authenticated screen after logout.

## 3. Hotel Owner - donation module

### HOT-01 - Nearby NGO search

- [ ] With location available, search uses the Hotel coordinates and defaults to a 10 km radius.
- [ ] A seeded NGO inside the radius is returned and one outside is not; distance is calculated by the PostGIS-backed query.
- [ ] Location denial/unavailability produces an actionable state without exposing unrelated NGOs through an unscoped query.

### HOT-02 - Map and sorted list

- [ ] Every returned NGO appears both as an OpenStreetMap pin and in a scrollable list.
- [ ] The list is ordered nearest to farthest using the returned distance, with deterministic tie behavior.

### HOT-03 - NGO profile

- [ ] Opening a result shows NGO photo, name, description, food type needed, people served, operating hours, and phone.
- [ ] Tapping the phone action invokes the Android dialer with that number; it does not start in-app VoIP.

### HOT-04 - Donation creation

- [ ] A Hotel Owner can submit food description and quantity for the selected NGO.
- [ ] Exactly one `donations` row is created for the authenticated owner's Hotel and selected NGO with status `pending`.
- [ ] Duplicate taps/retries do not create unintended duplicate donations.

### HOT-05 - New-offer notification

- [ ] Creation of a pending donation produces one logical FCM notification for the target NGO within the configured backend workflow.
- [ ] No other NGO receives the offer, and no client can supply an arbitrary recipient token.

### HOT-06 - NGO decision notification

- [ ] NGO acceptance sends the donating Hotel Owner one logical acceptance notification.
- [ ] NGO decline sends the donating Hotel Owner one logical decline/cancellation notification.
- [ ] Replayed or conflicting decisions do not create contradictory notifications.

### HOT-07 - Assign approved Worker

- [ ] For an accepted donation, the Hotel Owner sees only currently approved Workers linked to that Hotel.
- [ ] Selecting one atomically sets the donation Worker/status/timestamp according to the approved lifecycle.
- [ ] Pending, rejected, removed, unrelated, or client-forged Worker IDs cannot be assigned.

### HOT-08 - Assignment notification

- [ ] Successful assignment sends the assigned Worker one logical FCM notification immediately through the trusted backend.
- [ ] Other Workers and the previously assigned Worker after valid reassignment do not retain unauthorized assignment access.

### HOT-09 - Hotel live Worker map

- [ ] During an eligible active delivery, the donating Hotel Owner sees the assigned Worker's latest authorized location on a map.
- [ ] Updates move the marker through Realtime without manual refresh and meet the agreed latency measurement.
- [ ] Unrelated Hotel Owners cannot subscribe to or query the location.

## 4. Hotel Owner - staff management

### STF-01 - Staff sections

- [ ] The Staff screen displays distinct Approved Workers and Pending Requests sections for the authenticated owner's Hotel.
- [ ] Rejected and unrelated links do not appear in either section.

### STF-02 - Approve join request

- [ ] The Hotel Owner can approve a pending request for their Hotel and the link becomes `approved` with `reviewed_at` set.
- [ ] A different Hotel Owner, the Worker, or a replayed request cannot approve it.

### STF-03 - Reject join request

- [ ] The Hotel Owner can reject a pending request for their Hotel and the link becomes `rejected` with `reviewed_at` set.
- [ ] The Worker's next-hotel behavior follows the approved `C-02` decision.

### STF-04 - Approval/rejection notification

- [ ] Approval sends the affected Worker one logical FCM notification and the Worker can enter the approved flow after status refresh.
- [ ] Rejection sends the affected Worker one logical FCM notification and does not grant delivery access.

## 5. Delivery Worker - delivery module

### WRK-01 - Assignment notification

- [ ] A Worker receives an FCM notification when and only when a donation is successfully assigned to that Worker.
- [ ] Tapping it opens the assignment only after session, status, and authorization validation.

### WRK-02 - Assignment card

- [ ] The assigned delivery card shows food description, quantity, Hotel pickup address, NGO name, and distance.
- [ ] An unassigned or no-longer-authorized Worker cannot retrieve the card directly.

### WRK-03 - Accept or decline

- [ ] The assigned Worker can choose Accept or Decline once, and concurrent/repeated actions cannot create conflicting results.
- [ ] State and reassignment behavior pass the approved `C-04` decision and the PRD priority decision for decline (`C-05`).

### WRK-04 - Location permission prompt

- [ ] On Worker acceptance, Android location permission is checked/requested before any tracking write.
- [ ] Denial/revocation shows the approved recovery behavior and no coordinates are collected.

### WRK-05 - Location watch and cadence

- [ ] After authorized acceptance and permission grant, the app starts `Location.watchPositionAsync()` through the location service.
- [ ] The latest Worker/donation coordinates are upserted to `worker_locations` at approximately 30-second intervals under the defined test tolerance.
- [ ] Only the assigned approved Worker can write, and the screen-off/background result matches the approved `C-06` decision.

### WRK-06 - NGO map and route

- [ ] The active Worker sees the assigned NGO pinned on the map and a route for the current delivery.
- [ ] Route-source/behavior follows the approved `I-06` decision; no unapproved paid integration is introduced.

### WRK-07 - NGO tap-to-call

- [ ] The active Worker sees the assigned NGO contact number.
- [ ] Tapping it opens the Android dialer using `tel:` and the number is unavailable outside the permitted delivery window.

### WRK-08 - Picked Up

- [ ] Only the assigned Worker can tap Picked Up from the legal prior state.
- [ ] One atomic operation sets status to `in_transit` and records `picked_up_at`; illegal/replayed transitions fail without corrupting timestamps.

### WRK-09 - Delivered

- [ ] Only the assigned Worker can tap Delivered from the legal prior state.
- [ ] The operation applies the approved `C-03` final-state model, records the appropriate timestamp, and immediately stops the local location watcher.
- [ ] GPS deletion/retention behavior matches the approved confirmation point and privacy rule.

### WRK-10 - Status-change notifications

- [ ] Picked Up produces one logical notification each for the target NGO and donating Hotel Owner.
- [ ] Delivered produces the recipient notifications required by the approved final-state model and the PRD lifecycle table.
- [ ] Unauthorized, failed, duplicate, or replayed transitions send no contradictory duplicate event.

## 6. NGO - request and tracking module

### NGO-01 - Food request posting

- [ ] An NGO can enter food type, quantity, and description; GPS is auto-filled and can be adjusted before submission.
- [ ] Submission persists one request with the exact effective location using the schema solution approved for `C-08`.
- [ ] Another NGO cannot edit or retrieve non-public request data outside the approved discovery model.

### NGO-02 - Donation-offer notification

- [ ] The target NGO receives one logical FCM notification when a Hotel submits an offer to it.
- [ ] Notification tap routing validates the current session and donation authorization.

### NGO-03 - Offer card

- [ ] The target NGO can view Hotel name, food details, and quantity for a pending offer.
- [ ] Other NGOs cannot query or view the offer.

### NGO-04 - One-tap accept/decline

- [ ] One tap accepts a still-pending offer and sets status/timestamp atomically.
- [ ] One tap declines a still-pending offer and applies the PRD cancellation path atomically.
- [ ] A second/conflicting action receives an understandable conflict and leaves one authoritative outcome.

### NGO-05 - Live Worker map

- [ ] Once the approved lifecycle makes an assigned Worker's live location available, the target NGO sees the latest marker via Supabase Realtime.
- [ ] Updates meet the agreed latency measurement; reconnect first restores the latest row without duplicate listeners.
- [ ] Other NGOs and users outside the donating Hotel/target NGO relationship cannot read or subscribe.

### NGO-06 - Worker contact

- [ ] During the permitted active-delivery window, the NGO sees the assigned Worker's name and phone.
- [ ] Tapping the phone opens the Android dialer; contact access ends according to the approved privacy/lifecycle rule.

### NGO-07 - Confirm receipt

- [ ] The target NGO can confirm receipt only after the approved prerequisite state.
- [ ] Confirmation atomically applies the approved `C-03` final state/timestamp and cannot be repeated by another actor.
- [ ] Confirmation triggers the required GPS deletion and notifications without erasing the donation history.

### NGO-08 - Received history

- [ ] The NGO can view all and only donations addressed to it that belong in history under the approved lifecycle rules.
- [ ] History is consistently ordered and displays enough food, Hotel, status, and timestamp data to identify each donation.
- [ ] Empty and bounded/paginated large-history states are usable.

## 7. Cross-cutting Must Have summary

These checks cover Must Have statements in PRD section 11 that are not fully represented by a single Must Have ID above.

### MVP-01 - Complete lifecycle including confirmation

- [ ] A three-role end-to-end test completes post -> accept -> assign -> Worker accept -> pick up -> deliver -> NGO confirm using the approved state model.
- [ ] Every stored state, actor relationship, timestamp, notification, tracking action, and terminal cleanup is consistent after completion.
- [ ] NGO decline and Hotel cancellation follow the approved cancellation matrix without an illegal intermediate state.

### MVP-02 - Hotel donation history

- [ ] A Hotel Owner can view all and only donations made by their Hotel, including consistent terminal/cancelled states and timestamps.
- [ ] The list has deterministic ordering, usable empty state, and bounded/paginated behavior for growth.

### MVP-03 - Row Level Security on all seven tables

- [ ] RLS is enabled on `users`, `hotels`, `worker_hotel_links`, `ngos`, `ngo_requests`, `donations`, and `worker_locations`.
- [ ] Automated allow/deny tests cover every role, relationship, sensitive field, and lifecycle operation.
- [ ] Direct Supabase API calls cannot bypass role, approval, assignment, contact, token, or location restrictions.

### MVP-04 - Notification coverage at lifecycle steps

- [ ] The approved event/recipient matrix includes new offer, NGO accept, NGO decline, Worker assignment, staff approval/rejection, pickup, delivery/confirmation, and cancellation.
- [ ] Each valid event creates at most one logical notification per intended recipient/device; unrelated users receive none.

### MVP-05 - Live GPS privacy and cleanup

- [ ] During the active delivery, Realtime location is available only to the assigned Worker, donating Hotel Owner, and target NGO.
- [ ] Tracking stops and stored coordinates are deleted at the approved terminal confirmation point.
- [ ] Logout, cancellation, reassignment invalidation, permission revocation, and unrecoverable authorization failure cannot leave an active watcher or exposed row.

## 8. MVP completion rule

MVP acceptance requires every applicable box above to be checked with retained test evidence, every referenced blocking decision to be closed, and no prohibited out-of-scope feature to be present. A third-party target that cannot be guaranteed must have an approved measurement/operational acceptance method rather than being marked passed by assertion.
