# Soulprint — Android Client Foundation

An Android-first, privacy-first foundation for the **Soulprint personal identity infrastructure** and its authorized HSLL/HSE integrations.

> **Project boundary:** This repository's Android identity, principal, rights, provenance, observation, consent, and personal-data sovereignty work belongs to **Project Soulprint**. It is not the core implementation of Project 7's global age guarantee and platform separation initiative.

> **Status:** foundation scaffold. No live Pixel sensor ingestion, Health Connect authorization, remote agent transport, avatar runtime, or production security certification is implemented by this repository yet.

## Project responsibilities

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume a narrowly scoped, privacy-preserving age-eligibility proof from Soulprint; it must not require access to a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.

The canonical boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Soulprint Android foundation

- Model biological, environmental, digital, and energy observations with explicit provenance and honest connection states.
- Keep collection consent explicit, granular, revocable, and separate from data display.
- Model human and AI principals without fabricating provider identity bindings.
- Evaluate artifact rights and admission fail-closed at the policy boundary.
- Keep development offline-first with Kotlin and Jetpack Compose.
- Establish documented boundaries for future HSLL/HSE authenticated agent messaging.

## Engineering principles

1. Never fabricate sensor readings or infer that a source is connected when it is not.
2. Every observation carries source, capture time, units, quality, and provenance.
3. Missing, disconnected, denied, stale, and failed are distinct states.
4. Health data stays on-device by default; no upload without a separately reviewed and authorized design.
5. Secrets and private keys are never committed to the repository.
6. Cryptographic primitives are delegated to maintained platform libraries; no custom cryptography.
7. Demo data is visibly marked as synthetic.
8. Project 7 receives only the minimum age-eligibility result explicitly authorized by the person and the applicable protocol—not raw identity records or the personal twin.

## Build status

The current milestone establishes contracts, tests, and an Android shell. Hardware and Health Connect integration remain gated on runtime permissions and explicit user authorization.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).

## Binding HSLL deployment decision — strict cloud-only

The later HSLL master directive supersedes the Android-first research direction above: **HSLL deployment is cloud-only; no Pixel APK, app installation, local daemon, background sensor service, or local camera/microphone capture is part of the selected deployment.** This repository is retained as source research and contract-test material. Its Android source is not an authorized production data path.

A Pixel camera, microphone, Health Connect, or sensor feed is unavailable to HSLL unless an existing provider exposes it through a supported cloud API or a user-selected cloud export with explicit authorization. Do not infer a live connection from this repository's code or CI. CI validates source tests only and does not package an installable APK.
