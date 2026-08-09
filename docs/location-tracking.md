# Location Tracking

Foreground/app-active tracking is implemented through Android location services and `WorkerLocationTracker`.

Tracking starts only after a worker marks a donation as picked up and the backend accepts the transition to `in_transit`. The app uploads current worker location rows through `worker_locations` and removes the active location after delivery.

Background tracking is not complete. To support delivery tracking while the app is backgrounded, implement a Foreground Service with a persistent notification, background permission handling where applicable, and Android 8+/12+ service restrictions.