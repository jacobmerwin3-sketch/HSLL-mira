# HSLL Security Model and Deployment Plan

## Threat model

Protect against stolen device credentials, malicious or compromised apps, unauthorized sensor capture, overbroad AI access, replay/tampering, cross-tenant access, accidental raw-media retention, cloud operator misuse, and provider outages.

## Device security

- Android runtime permissions plus a separate in-app consent grant for each source and purpose.
- Camera and microphone are foreground, user-visible, time-bounded sessions with an immediate stop control.
- Android privacy indicators remain enabled; no attempt to suppress them.
- Device keys generated and held in Android Keystore; private keys are non-exportable where supported.
- Short-lived device credentials; refresh only after re-authentication and active grant checks.
- Encrypted local upload queue; clear queued items on revocation according to user-selected policy.
- No secrets, API keys, refresh tokens, or private keys in source control or logs.

## Audio policy

- Audio sensing is off until explicitly enabled.
- Present a plain-language disclosure before each first use and a persistent visible indicator during capture.
- Offer separate choices for transient feature extraction, encrypted short-lived raw retention, and user-initiated recording; do not bundle these into one consent.
- Default mode: process locally and discard raw audio immediately after feature extraction.
- Raw audio retention requires a separate grant with a duration, purpose, destination, and deletion date.
- No always-on microphone, covert recording, remote activation by an AI agent, or recording of third parties without lawful consent.
- Provide pause/stop and revoke controls; stop capture immediately when permission, session, or grant ends.

## Camera and biometric policy

- Camera PPG/rPPG is experimental wellness estimation, not a medical device or diagnosis.
- Start only after a user-initiated foreground session; show camera indicator and capture status.
- Do not upload or persist raw frames by default. Compute candidate pulse features on-device and upload only quality-scored derived observations unless user explicitly enables a separate raw-data research mode.
- Discard windows failing motion, lighting, tracking, or signal-quality gates.
- Do not infer identity, emotion, deception, or health diagnosis from face imagery or pulse waveforms.

## Cloud security

- OIDC/OAuth authentication; verify issuer, audience, signature, expiry, nonce, and authorized scopes.
- Device-bound enrollment and rotating short-lived credentials.
- Tenant identity derived from verified authentication context, never a client-supplied tenant field.
- TLS in transit; envelope encryption at rest using KMS/HSM-managed keys and per-tenant data-encryption keys.
- HSE validates signature, schema, source registration, consent grant, purpose, destination, timestamps, replay window, and tenant binding before persistence.
- Strict service-to-service identity, least privilege, network segmentation, and private database access.
- Audit every sensitive read, export, transformation, AI context disclosure, grant change, and deletion.
- Redact sensitive payloads from logs; metrics use aggregate counts and non-identifying IDs.
- Backups encrypted; deletion workflow includes primary store, derived stores, queues, caches, and backup expiry policy.

## AI connector governance

- Each connector is a separate principal and receives a narrowly scoped, expiring context package.
- No connector can enumerate the full Soulprint store by default.
- User approves destination, purpose, fields, and expiry.
- Record exact context package ID, recipient, model/provider, timestamp, and authorization decision.
- No hidden agent-to-agent channel or implied access to Gemini internals.

## Deployment stages

### D0 — Local engineering
- Kotlin domain contracts, fake providers, synthetic fixtures clearly labeled as synthetic.
- Unit tests for consent, provenance, quality, source state, and serialization.
- No real personal data.

### D1 — Device prototype
- Debug build installed by the owner on a supported Pixel.
- Implement onboarding, camera session, audio opt-in session, sensor capability discovery, and Health Connect read-only adapter.
- Validate permissions, privacy indicators, pause/stop, revocation, thermal behavior, and battery impact.
- No production cloud credentials.

### D2 — Cloud development
- Provision isolated development environment, API gateway, identity provider, KMS, queue, encrypted database, audit sink, and secrets manager.
- Deploy API contract and ingestion validator.
- Run tenant isolation, signature, replay, expired-grant, revocation, deletion, and load tests using synthetic data.

### D3 — Controlled end-to-end pilot
- Owner-authorized test account and enrolled Pixel.
- Verify every source against real platform permission and hardware capability.
- Start with derived features only; raw media disabled.
- Validate timestamps, units, provenance, quality flags, upload retries, offline behavior, and deletion receipt.
- Do not claim continuous sensing; sessions and background collection must comply with Android policy and platform limits.

### D4 — Production readiness
- Privacy policy, data safety disclosures, Play policy review, security review, incident response, backup/restore drills, key rotation, penetration test, and operational monitoring.
- Health Connect permissions requested only for data types supporting approved user-facing wellness features.
- Release only after real-device acceptance tests and independent review.

## Release gates

- No hidden or unbounded sensor capture.
- No health/biometric data sharing without explicit informed consent and a clear purpose.
- No unsupported claim of clinical accuracy.
- No raw audio/video retained by default.
- All security tests pass; high-severity findings block release.
- User export, deletion, consent revocation, and device unlinking are verified.
- Cloud deployment, Pixel enrollment, and each sensor are reported as separate statuses.
