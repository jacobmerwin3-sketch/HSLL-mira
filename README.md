# Soulprint — HSLL Cloud Integration Research

This repository preserves Soulprint identity, provenance, consent, and Mira experience research for authorized HSLL/HSE integration.

## Binding deployment decision

**STRICT CLOUD-ONLY. No HSLL installation on Pixel.** The selected deployment does not use an APK, sideload, local daemon, background sensor process, local camera/microphone capture, accessibility service, notification listener, VPN, private Android API, or permission bypass.

HSLL may ingest only through supported provider cloud APIs or user-selected cloud exports with explicit, purpose-bound, revocable authorization. Data available only inside a local Android database or device sensor boundary is unavailable in this deployment. Missing sources must be reported as unavailable; never fabricate or imply a live feed.

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume a narrowly scoped, privacy-preserving age-eligibility proof from Soulprint; it must not require access to a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.

The canonical boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Repository contents

- Kotlin/Android sources are retained as research and contract-test material only. They are not a production deployment target.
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

The strict cloud-only CI workflow runs source-level unit tests only. It does not assemble or publish installable APKs.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).

## Binding HSLL deployment decision — strict cloud-only

The later HSLL master directive supersedes the Android-first research direction above: **HSLL deployment is cloud-only; no Pixel APK, app installation, local daemon, background sensor service, or local camera/microphone capture is part of the selected deployment.** This repository is retained as source research and contract-test material. Its Android source is not an authorized production data path.

A Pixel camera, microphone, Health Connect, or sensor feed is unavailable to HSLL unless an existing provider exposes it through a supported cloud API or a user-selected cloud export with explicit authorization. Do not infer a live connection from this repository's code or CI. CI validates source tests only and does not package an installable APK.
