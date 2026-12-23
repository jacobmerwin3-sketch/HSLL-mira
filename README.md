# Soulprint — Android Client Foundation

An Android-first, privacy-first foundation for the **Soulprint personal identity infrastructure** and its authorized HSLL/HSE integrations.

> **Project boundary:** This repository's Android identity, principal, rights, provenance, observation, consent, and personal-data sovereignty work belongs to **Project Soulprint**. It is not the core implementation of Project 7's global age guarantee and platform separation initiative.

> **Status:** The Android 17 / API 37 compile-SDK upgrade is proposed on the `feat/heartcore-health-connect-android17` branch but is not currently build-verified: the CI runner's SDK repository did not provide the requested API 37 package. A safe fallback PR pins CI and `compileSdk` to stable Android 16 / API 36 so unit tests and APK assembly can run while API 37 availability is rechecked. The read-only Health Connect heart-rate integration remains foreground-only; no personal health records are persisted or uploaded by this slice. Physical Pixel 10 Pro verification, remote agent transport, avatar runtime, and production security certification remain outstanding.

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
- Read recent Health Connect heart-rate records only after an explicit user permission grant; preserve timestamps and source-app attribution.
- Offer user-triggered Gemini Nano analysis through Android AICore for the current foreground snapshot.

## Engineering principles

1. Never fabricate sensor readings or infer that a source is connected when it is not.
2. Every observation carries source, capture time, units, quality, and provenance.
3. Missing, disconnected, denied, stale, and failed are distinct states.
4. Health data stays on-device by default; no upload without a separately reviewed and authorized design.
5. Secrets and private keys are never committed to the repository.
6. Cryptographic primitives are delegated to maintained platform libraries; no custom cryptography.
7. Demo data is visibly marked as synthetic.
8. Project 7 receives only the minimum age-eligibility result explicitly authorized by the person and the applicable protocol—not raw identity records or the personal twin.

## Android and Health Connect status

- Compile SDK: Android 16 / API 36 in the CI fallback; Android 17 / API 37 remains unverified until the SDK package is available.
- Target SDK: API 36; no Android 17 target-SDK migration is claimed.
- Health Connect: client 1.1.0; read-only heart-rate permission; bounded recent window; page-token traversal; source and timestamp retained.
- No Health Connect history or background permission, no write permission, and no persistent personal health-data storage in this slice.
- Gemini Nano runs locally through AICore when the device/model supports it; it is distinct from the consumer Gemini app/account.

See [Pixel + Health Connect integration](docs/PIXEL-HEALTHCONNECT-INTEGRATION.md), [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).
