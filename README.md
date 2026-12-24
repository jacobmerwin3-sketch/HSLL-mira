# Soulprint — HSLL Pixel and Cloud Integration

This repository preserves Soulprint identity, provenance, consent, and Mira experience research for authorized HSLL/HSE integration.

## Binding deployment decision

**HYBRID, DEVICE-SPECIFIC ARCHITECTURE.** HSLL has an owner-controlled cloud intelligence/security plane and a separately enrolled Pixel device-side intelligence layer. The Pixel adapter uses only supported Android/Pixel APIs, per-source permissions, visible user controls, and locally processed data where available. The device's capabilities are discovered per device; no generic sensor inventory is assumed.

The cloud remains a coordination and storage service, not a remote controller for Google's proprietary Pixel AI. Only minimized, explicitly authorized observations or derived features may cross the HSE-protected relay. The previous strict cloud-only rule is superseded for future authorized Pixel integration. A source is not considered connected until a real authenticated read succeeds and its provenance is validated.

No APK installation, Pixel pairing, sensor collection, camera/microphone session, Health Connect grant, provider OAuth grant, or live feed is claimed by this architecture decision. Camera and microphone remain separate, off-by-default capabilities requiring a distinct purpose-bound grant, visible session controls, and a dedicated privacy/security review. No covert capture, permission bypass, private Android API, or access to protected Pixel AI internals is permitted.

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume only a narrowly scoped, privacy-preserving age-eligibility proof explicitly authorized by the person; it must not receive a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability across device and cloud layers.
- **HSE:** authenticated identity, authorization, encryption/key custody, replay defense, revocation, and audit for authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.
- **Mira:** an owner-controlled interaction/agent surface with task-scoped access; it is not a root authority and cannot mint its own grants.

The canonical project boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Repository contents

- Kotlin/Android sources and build workflows for Pixel-side integration experiments.
- Health Connect read adapters and foreground sensor experiments on separate branches; each must pass CI and physical-device validation before release.
- PPG/local media experiments are optional, user-started research only; estimates remain explicitly labelled as estimates and are not medical measurements.
- Provider integrations require real OAuth client configuration, owner authorization, provider-supported scopes, and verified provenance before personal data is retrieved.

## Engineering and privacy invariants

1. Never claim a source is connected unless an authenticated read has been verified.
2. Every observation carries source, observed time, retrieval time, units/schema, evidence class, freshness, quality, provenance, and a consent reference.
3. Measured, reported, inferred, simulated, estimated, and unknown values remain distinct.
4. Consent is explicit, granular, purpose-bound, expiring, and revocable per source and destination.
5. Sensitive payloads are encrypted under production HSE-managed key custody before cloud persistence or exchange; prototypes are not production security.
6. Tenant identity comes from authenticated credentials, never request bodies.
7. Secrets and private keys are never committed to the repository or embedded in build artifacts.
8. Project 7 receives only the minimum age-eligibility result authorized by the person—not raw identity records or the personal twin.
9. Local collection pauses when permissions are denied/revoked or Android restricts background execution; missing data is never replaced with fabricated values.
10. Camera and microphone are not part of general health/device grants and remain disabled unless a separate, visible, purpose-specific session is explicitly authorized.

## Current status

This repository contains research and integration source, not a deployed production service. The permissioned-device architecture proposal has passing source-level CI, and a separate foreground-service build has a passing Android CI run. Neither result proves installation or operation on the owner's Pixel 10 Pro. No live Pixel sensor feed, Google Health authorization, production provider adapter, production HSE key custody, remote agent transport, or production Mira runtime is claimed here.

A CI-built debug APK is not a production release and does not install itself. Physical-device checks for permissions, source discovery, start/stop, background limits, revocation, battery/thermal impact, and data provenance remain required.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).
