# Soulprint — HSLL Cloud Integration Research

This repository preserves Soulprint identity, provenance, consent, and Mira experience research for authorized HSLL/HSE integration.

## Binding deployment decision

**Hybrid, device-specific, local-first intelligence with secure HSLL cloud coordination.** Mira may include an optional, separately signed Pixel companion around documented Android APIs, subject to per-device capability discovery, explicit runtime permissions, purpose-bound grants, visible collection controls, and physical-device validation. Local processing is preferred where supported; only approved, minimized outputs sync to HSLL cloud.

Cloud-only provider integrations remain valid. No private Android APIs, permission bypass, covert capture, or remote rewriting of protected Google components is permitted. Camera and microphone are separate, default-off, user-started capabilities. Missing or unsupported sources must be reported as unavailable; never fabricate or imply a live feed.

See [HSLL Hybrid Local-First Architecture Decision](architecture/HSLL-HYBRID-LOCAL-FIRST-DECISION.md).

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume a narrowly scoped, privacy-preserving age-eligibility proof from Soulprint; it must not require access to a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.

The canonical boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Repository contents

- Kotlin/Android sources include research and optional companion foundations; no production device release is claimed until signing, CI, permission, physical-device, security, and owner-approval gates pass.
- Mira UI and agent experience code may be hosted in cloud infrastructure after security review.
- PPG and local media experiments use synthetic/source-level tests only; passing those tests does not establish live Pixel sensor access.
- Provider integrations require real OAuth client configuration, owner authorization, provider-supported scopes, and verified provenance before any personal data is retrieved.

## Engineering and privacy invariants

1. Never claim a source is connected unless an authenticated provider response has been verified.
2. Every observation carries source, observed time, retrieval time, units, evidence class, freshness, and provenance.
3. Measured, reported, inferred, simulated, and unknown values remain distinct.
4. Consent is explicit, granular, purpose-bound, expiring, and revocable.
5. Sensitive payloads are encrypted under HSE-managed key custody before production persistence.
6. Tenant identity comes from authenticated credentials, never request bodies.
7. Secrets and private keys are never committed to the repository.
8. Project 7 receives only the minimum age-eligibility result explicitly authorized by the person and applicable protocol—not raw identity records or the personal twin.

## Current status

This repository is research and integration source, not a deployed service. No live Pixel sensor feed, Google Health authorization, production provider adapter, remote agent transport, or production Mira runtime is claimed here.

CI and source-level tests do not establish a live Pixel feed or production device release. Any installable companion artifact requires a separately approved signed release.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).
