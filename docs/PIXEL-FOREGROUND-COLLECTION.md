# Pixel foreground collection service

## Implemented in this branch

- A visible Android foreground service can own the existing Pixel telemetry collector after the owner starts it from the app.
- The service uses the Android health foreground-service type on Android 14+ and a persistent low-importance notification with an explicit Stop action.
- The UI and service share one process-wide collector, avoiding duplicate sensor registrations.
- The service is not started at boot and does not start collection without an owner action and the Android permission prerequisite.
- Collection stops when the owner presses Stop or the service is destroyed.
- Readings remain in process memory. This slice does not persist personal readings, transmit them to HSLL cloud, or claim production HSE transport.

## Platform constraints

"Always on" means a user-started foreground service while Android permits it, not an OS bypass or a guarantee that every sensor streams continuously. Android may restrict individual sensor access, background health reads, sampling rates, or service execution based on API level, permissions, device policy, battery state, and vendor behavior. The app must report denied, unavailable, stale, or disconnected sources truthfully.

Health Connect remains a records provider, not a continuous sensor stream. The current adapter reads recent heart-rate records only after a separate user action and permission grant. Camera and microphone are not collected by this service.

## Next gates

1. Run Android CI and fix compile/test failures.
2. Install on the owner-authorized Pixel 10 Pro and verify start, notification Stop, app-background continuity, process restart, permission revocation, battery and thermal behavior.
3. Expand source inventory and per-source consent/status controls.
4. Implement encrypted observation queueing only after HSE key lifecycle, authenticated identity, deletion, and revocation behavior are reviewed.
5. Connect the queue to an authenticated HSLL ingestion endpoint; no endpoint or live cloud transport is claimed yet.
