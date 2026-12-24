# HSLL Hybrid Adaptive Sensing Architecture

## Decision

HSLL uses a hybrid edge/cloud model. A small, user-visible Android sensing client runs on the Pixel and other explicitly enrolled devices. It captures only enabled signals while permissions and purpose-bound consent remain valid. Signal processing is split: time-critical quality checks and feature extraction happen on-device; identity, longitudinal analysis, Soulprint context, orchestration, and storage run in the cloud.

The earlier strict cloud-only restriction is superseded for this project by the user's explicit hybrid decision. No stealth capture, permission bypass, hidden background surveillance, or unrestricted device control is allowed.

## System topology

```text
Pixel / enrolled devices
  ├─ CameraX pulse research (foreground, explicit session)
  ├─ Microphone context (opt-in, visible session)
  ├─ Motion / light / device-state sensors
  ├─ Health Connect read-only adapters (granular grants)
  └─ Local quality checks + feature extraction
           |
           | TLS + short-lived device-bound credential
           v
HSLL API Gateway
  ├─ Authentication / device registry
  ├─ Consent and purpose policy
  ├─ HSE signature, schema, replay and tenant validation
  ├─ Ingestion queue
  └─ Encrypted observation store
           |
           v
Soulprint services
  ├─ Provenance and source registry
  ├─ Personal baseline / temporal feature store
  ├─ Pattern and context analysis
  └─ Owner-controlled digital twin
           |
           v
Mira / approved AI connectors / Energy House UI
```

## Sensing engines

### Heartcore biometric engine
- Read Health Connect records only for granted data types and selected time windows.
- Camera PPG/rPPG is an experimental, foreground-only session using CameraX; require stable illumination, stillness, adequate skin-region tracking, and quality thresholds.
- Emit pulse estimates with method, sample window, quality score, uncertainty, and calibration state. Never label camera estimates as clinical-grade or diagnose arrhythmia.
- No continuous covert camera access. Stop immediately when the session ends or permission is revoked.

### Soulprint identity and personal-pattern engine
- Maintain user-controlled baselines from validated observations over time.
- Separate raw sensor features, provider-reported measurements, model inferences, and user-entered statements.
- Record model version, transformation lineage, confidence, and evidence references.
- Never infer identity, emotion, intent, or medical condition as fact from a single biometric/audio signal.

### BioEnvio environmental engine
- Use available ambient-light, barometer, motion, and location-independent environmental readings where device hardware supports them.
- Temperature and air-quality measurements require a suitable external sensor/provider; do not pretend a phone has a dedicated air-quality sensor.
- Optional location is a separate permission and consent purpose; default off.
- Acoustic environment features may be computed on-device from opt-in audio sessions; raw audio retention is off by default.

### Digital Energy engine
- Use only public Android APIs and explicitly granted data sources for app usage, connectivity state, battery, charging, and device activity.
- Respect Android package visibility, usage-access, notification, and background-execution rules. Each is separately disclosed and optional.
- Do not inspect other apps' private storage, messages, credentials, or protected content.

### AI Perception engine
- Fuse only observations with active consent and sufficient provenance.
- Return contextual summaries with evidence links and uncertainty; do not turn correlations into causal claims.
- AI connectors receive minimum necessary context, with per-connector destination consent and audit records.

## Device software modules

- `sensor-app`: Jetpack Compose onboarding, source dashboard, active-session indicator, consent center, diagnostics.
- `sensor-domain`: source capability, observation, consent, quality, provenance, and error-state models; pure Kotlin.
- `sensor-camera`: CameraX image analysis and experimental PPG estimator; foreground-only, no video persistence by default.
- `sensor-audio`: opt-in AudioRecord capture session, on-device feature extraction, explicit recording indicator, immediate stop control; raw recording disabled by default.
- `sensor-motion`: SensorManager adapters for supported accelerometer, gyroscope, light, and pressure sensors.
- `sensor-healthconnect`: read-only Health Connect adapter with per-type permissions and revocation checks.
- `sensor-digitalstate`: supported Android APIs for battery, network, and user-enabled usage signals.
- `sensor-consent`: purpose-specific grant state, expiry, revocation, and audit event generation.
- `sensor-crypto`: Android Keystore-backed device key, payload signing, encryption envelope, credential rotation.
- `sensor-sync`: WorkManager for deferrable uploads; foreground service only when Android policy and a clearly visible active user session require it.
- `cloud-api`: OpenAPI contract, authentication, ingestion, consent, device registry, export/delete endpoints.
- `hse-core`: authorization, signature validation, tenant binding, replay defense, audit and key management.
- `soulprint-core`: observation store, provenance graph, temporal features, baseline and inference services.
- `mira-experience`: cloud-hosted UI and controlled AI connector orchestration.

## Observation envelope

Every event has: `event_id`, `schema_version`, `tenant_id` (derived from token, not trusted from body), `device_id`, `source_id`, `metric`, `value` or `feature_ref`, `unit`, `observed_at`, `captured_at`, `uploaded_at`, `evidence_class`, `quality`, `uncertainty`, `model_version`, `consent_grant_id`, `purpose`, `retention_class`, `provenance`, and `signature`.

Evidence classes: `measured`, `provider_reported`, `user_reported`, `inferred`, `simulated`, `unknown`. Simulated data is confined to test environments and never displayed as live.

## API surface

- `POST /v1/devices/enroll` — register a device using one-time enrollment challenge.
- `POST /v1/consents/grants` — create a scoped grant for source, metric set, purpose, destination, expiry, and retention.
- `GET /v1/consents/grants` — list active grants and their state.
- `DELETE /v1/consents/grants/{grantId}` — revoke immediately; invalidate tokens and queue deletion/containment jobs.
- `POST /v1/observations:batch` — submit signed, idempotent observation envelopes.
- `GET /v1/sources/status` — return connected, denied, unavailable, stale, revoked, or error with last verified time.
- `GET /v1/soulprint/summary` — return authorized derived insights with provenance.
- `POST /v1/export-requests` — initiate owner-authorized data export.
- `DELETE /v1/data/{scope}` — owner-authorized deletion request with completion receipt.
- `POST /v1/ai-context-requests` — create a narrow, expiring context package for a named connector.

All endpoints require TLS, authenticated identity, tenant-scoped authorization, schema validation, rate limits, and audit events. Batch ingestion supports idempotency keys and bounded payload sizes. API errors never silently coerce missing measurements to zero.

## Status semantics

Use `DISCONNECTED`, `PERMISSION_DENIED`, `UNAVAILABLE`, `UNAVAILABLE_ON_DEVICE`, `UNAVAILABLE_ON_MODEL`, `STALE`, `ERROR`, `REVOKED`, `ACTIVE_SESSION`, and `CONNECTED`. A connected source means a real authenticated source response was verified, not merely that a toggle is on.

## Reliability and quality

- Camera pulse: quality gates for motion, exposure, clipping, region tracking, frame cadence, and signal-to-noise; reject low-quality windows.
- Audio: user-selected duration, visible recording state, local VAD/feature extraction where feasible, no always-on wake capture.
- Sensors: capability discovery at runtime; handle absent hardware and sampling-rate limits.
- Sync: bounded retries with exponential backoff, idempotent ingestion, offline queue encryption, expiry and user-controlled purge.
- Cloud: dead-letter queue, schema-version compatibility, tenant isolation tests, backup/restore drills, and observability without raw sensitive payloads.

## Acceptance criteria

1. No sensor runs before the relevant permission and consent are granted.
2. Camera and microphone sessions are visible, foreground, time-bounded, and stoppable immediately.
3. Revocation stops new collection and blocks upload; queued data follows the selected deletion/retention policy.
4. All observations retain source, timestamps, units, evidence class, quality, consent, and provenance.
5. Cross-tenant access tests fail closed.
6. Replay, tampering, expired-grant, and revoked-device tests fail closed.
7. Low-quality camera pulse is marked unavailable, never fabricated.
8. Audio raw-data retention is off by default and separately enabled only through explicit choice.
9. User can inspect, export, and delete data.
10. Release builds pass automated tests and a real-device test matrix.
