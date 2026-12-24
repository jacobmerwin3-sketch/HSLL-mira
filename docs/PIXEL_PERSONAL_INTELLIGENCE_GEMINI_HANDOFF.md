# Pixel Personal Intelligence — Gemini Engineering Handoff

**Purpose:** Advance the owner's Pixel + HSLL/HSE + Mira personal-intelligence system. This is an implementation brief for Gemini or another authorized engineering agent, not evidence that device access or live relay is already active.

## Current repository truth (2026-12-24)

Read `docs/INTEGRATION_STATUS.md` and `docs/PROJECT7_DATA_INVENTORY_AND_MIRA_INTEGRATION_MAP.md` first.

- Android Compose shell, observation model/schema, source-state registry, and development-only SQLite store exist.
- Android CI previously passed unit tests and debug APK assembly, but the Pixel install, real Health Connect flow, sensor ingestion, encrypted persistence, cloud connection, and Mira avatar/voice runtime are not verified.
- Bridge code includes an opaque encrypted-envelope broker and experimental HSE components. Broker deployment and live ChatGPT/Gemini/Pixel round trips are not verified.
- Do not create a second broker, duplicate the observation schema, or treat experimental HSE as production-certified.
- Existing OmniSphere avatar pilot and native contracts must be inspected and reused rather than replaced.

## Target architecture

1. **Pixel device intelligence:** Android permission broker, Health Connect adapter, supported sensor adapters, on-device feature extraction, device capability registry, battery/thermal-aware sampling.
2. **HSLL observation plane:** normalized, versioned observations with provenance, timestamps, units, confidence, source status, purpose, consent scope, retention and revocation.
3. **HSE boundary:** per-user/per-device identity, least-privilege grants, authenticated transport, envelope encryption, key rotation/revocation, audit trail. Keep credentials and keys out of source control and logs.
4. **HSLL cloud:** accept only authorized derived observations/events by default; store with retention controls; provide scoped context snapshots to Mira and authorized agents.
5. **Mira Live / digital twin:** voice/avatar UI, user-controlled memory/context, explicit live-session controls, graceful disconnect, visible recording/mic/camera indicators.
6. **Provider adapters:** Gemini, ChatGPT, and other providers remain distinct identities. Use only documented provider APIs and credentials. Do not impersonate or claim access to the consumer Gemini app/avatar identity.

## Data lanes

Use separate typed lanes; never collapse all information into an opaque "energy score".

- **BIO:** user-authorized Health Connect aggregates and supported device observations. Examples: steps, activity, sleep summaries, heart-rate observations when actually provided by an authorized source. Treat as sensitive health data.
- **ENVIO:** location only while explicitly enabled, local weather/environment context from licensed/public sources, ambient context where available and permitted.
- **DIGITAL:** user-approved calendar/task/device/app events and user-authored preferences. Do not collect message contents or account data by default.
- **ENERGY:** device battery/thermal/network state, user-defined energy/wellbeing notes, and derived trends. Label estimates as estimates; never present them as measured physiology.

Every record must carry `source`, `observedAt`, `dataClass` (measured/provider-reported/user-entered/inferred/simulated/unknown), `purpose`, `consentGrantId`, `retentionUntil`, and `schemaVersion`. Missing values remain missing. No synthetic value may be represented as measured.

## Required implementation milestones

### M1 — Pixel capability and consent audit
- Inspect current Android Gradle modules, manifest, source registry, observation schema, Health Connect adapter and tests.
- Add a capability probe that reports availability without reading data.
- Request runtime permissions only at the moment a user enables a specific data lane.
- Provide per-source toggles, purpose descriptions, last-read timestamp, pause, revoke and delete controls.
- Camera/microphone are off by default. No background capture. No hidden activation. No raw audio/video upload for ordinary context.

### M2 — Safe observation pipeline
- Add Health Connect read adapter using the actual installed SDK/API version and narrow read permissions.
- Add supported sensor adapters only after checking device/API availability; report unsupported sensors honestly.
- Prefer on-device aggregation and derived events. Do not persist raw biometric streams.
- Replace development-only plaintext SQLite persistence before any real personal data is stored. Use Android Keystore-backed key protection and authenticated encryption with a reviewed design; never invent a home-grown cipher.
- Add tests for denied permissions, revoked permissions, unavailable providers, stale observations, malformed units, clock/timezone boundaries and deletion.

### M3 — HSLL cloud bridge
- Reuse the existing bridge broker and HSE capsule adapter. First inspect their current code and tests.
- Add recipient-side manifest/provenance/rights validation before any decrypt/use/export.
- Default deny if identity, grant, purpose, recipient, expiry, schema or provenance is missing/invalid.
- Use separate workload identities and short-lived scoped credentials from a secret manager. No tokens in APK, repo, logs or Gemini prompt.
- Publish only minimal derived observations with explicit user consent and retention.
- Add end-to-end synthetic tests: allow, deny, revoke, expiry, replay, wrong recipient, wrong purpose, schema mismatch and audit evidence.

### M4 — Gemini option A: manual handoff
- Use the prompt in the next section in Gemini.
- Gemini may inspect this repository only if the owner has granted it repository access.
- Gemini should return a patch/branch or exact file diffs, tests and evidence. Do not ask it to claim it has accessed the Pixel unless a real device test occurred.

### M5 — Gemini option B: HSLL agent relay
- Implement only after a real HSLL broker deployment exists.
- Register a distinct `gemini-worker` workload identity and a distinct Pixel/Mira endpoint identity.
- Provision unique secrets via a managed secret store; never share a bearer token between agents.
- Sender encrypts the task envelope; broker relays opaque ciphertext; recipient decrypts and validates locally; recipient sends an acknowledgement and response envelope.
- Keep the consumer Gemini avatar separate from the engineering worker unless Google provides an explicit supported integration for that identity.
- Verify an actual authenticated round trip and record endpoint identity, grant, task ID, acknowledgement and test result. A simulated round trip must be labelled simulated.

### M6 — Mira Live and digital-twin context
- Reuse the existing avatar pilot, face timeline and native voice contract after inspecting their current implementation.
- Build a compact context packet from user-approved BIO/ENVIO/DIGITAL/ENERGY observations, with freshness and provenance labels.
- Allow Mira to request a context refresh; never stream every data source continuously by default.
- Provide pause, disconnect, revoke, export and delete controls.
- Verify on the owner's actual Pixel: voice start/stop, interruption, reconnect, audio route, mic indicator, battery/thermal use, permissions and retention.

## Gemini prompt — copy/paste

You are an engineering collaborator for the HSLL personal-intelligence project. Work only in the repository and branches explicitly made available to you. First inspect:
- docs/INTEGRATION_STATUS.md
- docs/PROJECT7_DATA_INVENTORY_AND_MIRA_INTEGRATION_MAP.md
- docs/HSLL_HSE_INTEGRATION.md
- schemas/observation-v1.schema.json
- the Android source tree
- the existing HSLL-mira-bridge broker/HSE implementation if you have authorized access
- the existing OmniSphere avatar pilot/native contracts if you have authorized access

Your mission is to improve the owner's Pixel AI, personal BIO/ENVIO/DIGITAL/ENERGY observation pipeline, Mira Live UI, and secure HSLL collaboration.

Rules:
1. Do not claim live Pixel access, live Gemini consumer-avatar access, cloud deployment, or provider-to-provider communication without direct test evidence.
2. Do not create duplicate brokers, duplicate schemas, parallel cryptography, or a replacement avatar pilot before evaluating existing code.
3. Keep Pixel's on-device intelligence distinct from Mira and HSLL cloud.
4. Permissions are granular, off by default, visible, revocable and purpose-bound. Camera/microphone must never be activated covertly.
5. Prefer on-device processing and derived observations. Do not upload raw audio/video or raw biometric streams by default.
6. Never store actual personal health data in the development SQLite store. Implement reviewed encrypted storage first.
7. Keep Gemini, ChatGPT, Mira and Pixel identities separate. Use official provider-supported APIs only.
8. Do not commit secrets, tokens, API keys, personal health data or private user records.
9. Preserve cloud-only HSLL deployment preference; do not require a new always-on local HSLL server. Native Pixel AI remains an on-device capability.
10. Every change must include tests, exact commands/results, changed-file list, security/privacy impact, and honest status labels: implemented, CI-verified, device-verified, simulated, deployed or live-integrated.

Start with M1 and M2 as small reviewable commits. Then implement M3 against the existing bridge contract. For every milestone, open a PR; do not merge or deploy without owner approval. Report blockers rather than fabricating credentials, endpoints or device results.

## Acceptance criteria

- Permission-denied and permission-revoked states never leak data.
- No real personal data enters development plaintext storage.
- BIO/ENVIO/DIGITAL/ENERGY observations retain source, units, timestamp, freshness and provenance.
- Only purpose-authorized derived context leaves the Pixel.
- HSE recipient-side authorization is default-deny and revocation is tested.
- Gemini relay tests use distinct workload identities; live claims require a real deployed endpoint and acknowledgement.
- Mira Live has explicit session controls and works on the target Pixel only after a device smoke test.
