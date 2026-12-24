# Soulprint — HSLL Cloud Integration Research

This repository preserves Soulprint identity, provenance, consent, and Mira experience research for authorized HSLL/HSE integration.

## Binding deployment decision

**HYBRID, DEVICE-SPECIFIC ARCHITECTURE.** HSLL's owner-controlled cloud coordinates authorized services; a separately enrolled device-side layer may process supported Pixel capabilities locally. Device access requires documented Android APIs, per-device capability discovery, explicit runtime permission, purpose-bound and revocable consent, provenance, and security review. The integration layer does not rewrite Google's proprietary Pixel AI or bypass platform controls.

Cloud-only provider APIs and user-selected exports remain valid ingestion paths. Data available only inside a local Android database or sensor boundary is unavailable unless a separately authorized supported device integration is enabled. Never claim a source is connected without authenticated, validated evidence. Camera and microphone are separate, default-off capabilities with visible indicators and an immediate stop control.

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume a narrowly scoped, privacy-preserving age-eligibility proof from Soulprint; it must not require access to a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.

The canonical boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Repository contents

- Kotlin/Android sources are retained as research and contract-test material until their individual device permissions, capability checks, tests, and release gates are reviewed. They are not automatically a production deployment target.
- Mira UI and agent experience code may be hosted in cloud infrastructure after security review.
- PPG and local media experiments use synthetic/source-level tests only; passing those tests does not establish live Pixel sensor access.
- Provider integrations require real OAuth client configuration, owner authorization, provider-supported scopes, and verified provenance before any personal data is retrieved.

## Engineering and privacy invariants

1. Never claim a source is connected unless an authenticated provider or device response has been verified.
2. Every observation carries source, observed time, retrieval time, units, evidence class, freshness, and provenance.
3. Measured, reported, inferred, simulated, and unknown values remain distinct.
4. Consent is explicit, granular, purpose-bound, expiring, and revocable.
5. Sensitive payloads are encrypted under HSE-managed key custody before production persistence.
6. Tenant identity comes from authenticated credentials, never request bodies.
7. Secrets and private keys are never committed to the repository.
8. Project 7 receives only the minimum age-eligibility result explicitly authorized by the person and applicable protocol—not raw identity records or the personal twin.

## Current status

This repository is research and integration source, not a deployed service. No live Pixel sensor feed, Google Health authorization, production provider adapter, remote agent transport, or production Mira runtime is claimed here.

The CI workflow runs source-level tests only. It does not by itself certify physical-device behavior or authorize an installable release.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).
