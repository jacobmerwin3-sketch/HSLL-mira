# Soulprint — HSLL Identity, Continuity & Integration Research

This repository preserves Soulprint identity, provenance, consent, and Mira experience research for authorized HSLL/HSE integration.

## Binding deployment decision

**Hybrid, individually enrolled device + cloud architecture.** The canonical decision is maintained in the top-level `hsll` repository at `architecture/PIXEL-INDIVIDUAL-DEVICE-INTELLIGENCE-AND-RELAY.md`.

- HSLL cloud services coordinate identity, policy, audit, approved synchronization, and cross-agent workflows.
- An owner-authorized Pixel integration may use supported Android/Pixel APIs after per-device capability discovery and explicit OS permission plus purpose-bound HSLL consent.
- Local personal context and raw sensor data remain on-device by default. Only explicitly approved, minimized outputs may cross the cloud relay.
- Cloud-only provider APIs and user-selected exports remain valid integration paths.
- Sources without a supported, explicitly authorized device-side or provider-cloud path must be reported unavailable; never fabricate or imply a live feed.
- No APK installation, background sensor service, private Android API, accessibility/notification/VPN surveillance, permission bypass, covert capture, or remote modification of Google's protected Pixel/AICore components is authorized by this architecture.
- Camera and microphone are separate, default-off capabilities requiring specific authorization, visible operation, and an immediate stop control.

The former blanket strict-cloud-only prohibition is superseded for future owner-approved Pixel integration. This does not claim that a companion is currently installed, enrolled, connected, or deployed.

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume a narrowly scoped, privacy-preserving age-eligibility proof from Soulprint; it must not require access to a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.

The canonical boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Repository contents

- `android/` contains the existing Jetpack Compose companion plus the new Pixel-local edge runtime: device capability discovery, Android Keystore AES-256-GCM encryption, a SQLite WAL task queue, idempotent job IDs, and restart recovery. This is an early development build, not a production deployment.
- Mira UI and agent experience code may be hosted in cloud infrastructure after security review.
- PPG and local media experiments use synthetic/source-level tests only; passing those tests does not establish live Pixel sensor access.
- Provider integrations require real OAuth client configuration, owner authorization, provider-supported scopes, and verified provenance before any personal data is retrieved.
- Any future Pixel adapter must use supported public APIs, per-device capability discovery, explicit permissions, and independently revocable signal grants.

## Engineering and privacy invariants

1. Never claim a source is connected unless an authenticated provider/device response has been verified and recorded.
2. Every observation carries source, device/provider identity, observed time, retrieval time, units, evidence class, freshness, processing location, grant reference, and provenance.
3. Measured, reported, inferred, simulated, and unknown values remain distinct.
4. Consent is explicit, granular, purpose-bound, expiring, and revocable.
5. Sensitive payloads are encrypted under HSE-managed key custody before production persistence.
6. Tenant identity comes from authenticated credentials, never request bodies.
7. Secrets and private keys are never committed to the repository.
8. Project 7 receives only the minimum age-eligibility result explicitly authorized by the person and applicable protocol—not raw identity records or the personal twin.

## Current status

This repository is research and integration source, not a deployed service. No live Pixel sensor feed, Google Health authorization, production provider adapter, remote agent transport, or production Mira runtime is claimed here.

The Android CI workflow runs Gradle unit tests and assembles a debug APK artifact. CI success does not establish physical-device validation, hardware-backed key assurance, sensor authorization, or production deployment.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).


## Pixel edge runtime implementation (development branch)

See [Pixel edge runtime](docs/PIXEL-EDGE-RUNTIME.md) for the implementation boundary and validation checklist. The companion currently initializes a local encrypted queue and displays capabilities discovered from the running device. It does not read body sensors, connect to the cloud broker, run autonomous agents, or transmit personal data. The device receipt key currently uses Android Keystore P-256 ECDSA; it is not a substitute for the owner-held Ed25519 manifest signing key required by the wider HSLL protocol.
