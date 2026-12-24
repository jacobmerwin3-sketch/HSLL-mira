# ADR-0001: Continuous, Permissioned Device Data Collection

- Status: Proposed for review
- Date: 2026-12-24
- Supersedes: the repository's prior strict cloud-only deployment decision

## Decision

HSLL's target architecture is continuous, always-on collection of all available data points that the owner has explicitly authorized and that the device, operating system, provider, and applicable law permit. Pixel device-side intelligence is a distinct first-class layer. It may process data locally where supported and securely coordinate with HSLL cloud services through HSE.

This decision authorizes engineering work toward a permissioned device-side bridge. It does not assert that a bridge, provider connection, or live feed currently exists.

## Collection and control boundaries

1. Use documented Android/Pixel APIs, supported provider APIs, and explicit user-selected exports only.
2. Request granular runtime permissions and explain each data category, purpose, retention period, and destination before collection.
3. Respect Android permission revocation, background-execution limits, sensor indicators, foreground-service requirements, provider scopes, and device restrictions. Collection pauses or degrades honestly when the OS or provider disallows it.
4. Camera and microphone collection must be separately opt-in, purpose-specific, visibly indicated where required, and never covert. No hidden recording, permission bypass, private API, accessibility abuse, or collection from another person's device without their authorization.
5. Provide per-source pause, disconnect, revoke, export, and deletion controls. Revocation must stop future collection and invalidate downstream access grants.
6. Prefer on-device processing and derived features when they meet the purpose; transmit the minimum necessary data. Raw media is not the default.
7. Encrypt data in transit and at rest using production HSE key management before persistence or exchange. Do not treat test crypto, SQLite prototypes, or mock providers as production security.
8. Every observation must retain source, observed time, retrieval time, units, evidence class, quality/freshness, provenance, and consent reference.
9. Keep measured, reported, inferred, simulated, and unknown values distinct. Missing or stale data must never be represented as zero or as live.
10. Apply tenant isolation, least privilege, purpose limitation, retention limits, audit, replay protection, and secure deletion across the cloud path.

## Architecture

- **Pixel/device intelligence:** supported, permissioned collection and local processing; source-health and permission state reporting.
- **HSLL cloud:** ingestion, synchronization, orchestration, owner-controlled twin state, and Mira context.
- **HSE:** authenticated device/provider identity, encryption, authorization, key custody, revocation, audit, and policy enforcement.
- **Digital twin / Mira:** consume only validated observations and explicitly labelled derived data.

## Data-source status model

Each source must expose a truthful state such as CONNECTED, DISCONNECTED, PERMISSION_DENIED, UNAVAILABLE, ERROR, STALE, or NOT_CONFIGURED. A source is CONNECTED only after a real authenticated read succeeds and provenance is validated.

## Rollout gates

1. Inventory supported Pixel/Android data categories and their API/background constraints.
2. Implement permission and consent registry, source-state reporting, and revocation tests.
3. Build a minimal device bridge for one low-risk, user-selected data category.
4. Add HSE production key management, device identity, signed requests, replay defense, and tenant isolation.
5. Validate battery, thermal, network, storage, retention, and failure behavior on a real supported Pixel.
6. Expand data categories incrementally after security, privacy, and reliability review.
7. Enable camera/audio only as separate, visibly indicated, purpose-bound features after a dedicated threat/privacy review.

## Non-goals

- Unrestricted collection of every sensor regardless of permissions or platform constraints.
- Covert audio/video recording, permission bypass, exploiting private APIs, or accessing app-private data without supported authorization.
- Claiming live device data, production encryption, or deployment before implementation and real-device verification.
- Sending all raw data to the cloud by default.

## Acceptance criteria

- A source inventory maps each data point to its documented API, permission, collection mode, background constraints, and retention policy.
- Users can inspect and revoke each source independently.
- Automated tests cover denied/revoked permissions, stale data, provider outages, duplicate/replayed events, tenant isolation, and deletion.
- A real-device test demonstrates the permitted collection path and truthful source status.
- HSE production cryptography and key custody are independently reviewed before personal data is persisted.
