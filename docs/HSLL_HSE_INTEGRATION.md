# Native HSLL + HSE Integration Boundary

## Native components (existing source)

The canonical implementation target is `jacobmerwin3-sketch/HSLL-mira-bridge`:
- `service/agent_network.py`: authenticated opaque-envelope relay.
- `service/hse_core.py`: experimental HSE-7 authenticated encryption and context-bound derivation.
- `service/hse_authorization.py`: experimental signed scoped consent grants and hash-linked Living Legend records.
- `service/hse_broker_adapter.py`: HSE capsule packaging for the broker.
- `docs/HSLL-AGENT-COMMUNICATION-NETWORK.md` and `specs/HSE-7-TECHNICAL-SPECIFICATION.md`: current protocol and production gaps.

Do not fork or reimplement these Python components in this Android repository. Android integration must use a reviewed interoperable client implementation or a narrow authenticated service API.

## Android integration contract

The Android app owns device permissions and local observation capture. The bridge must never be able to silently request Pixel permissions. The app must:
1. Collect only after Android grants the required permission and the user enables that source.
2. Validate each observation against the versioned observation contract.
3. Keep personal observations in app-private local storage by default.
4. Require a distinct, explicit sharing grant before any observation is sent off-device.
5. Minimize payloads and use pairwise opaque identity references.
6. Encrypt client-side using a reviewed HSE-compatible implementation before broker submission.
7. Never send raw biometric streams, root keys, private keys, or personal identity fields as broker metadata.

## Current Android storage gate

The current SQLite store is development-only and must not persist real personal health data. It exists to validate the observation repository path. Before live personal data persistence, add encryption-at-rest with Android Keystore-backed key management, backup exclusion, migration and deletion tests, and security review.

## Broker deployment gate

The existing broker is not deployed. Before connection, provision separate credentials for each workload using a managed secret store; deploy behind TLS/private ingress; replace development SQLite with managed persistence; add rate limits, monitoring, expiry cleanup, key rotation, revocation distribution, and independent security review. Never embed agent bearer tokens in the Android APK.

## No false status

The UI must distinguish source readiness from connection. A source is not CONNECTED merely because the API endpoint is configured. Only a successful authenticated read can set CONNECTED. The bridge source remains DISCONNECTED until deployment and runtime verification.
