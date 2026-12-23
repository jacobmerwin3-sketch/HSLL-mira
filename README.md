# Project 7 — Earth Mirror

An Android-first, privacy-first foundation for the Earth Mirror personal environment and HSLL agent ecosystem.

> **Status:** foundation scaffold. No live Pixel sensor ingestion, Health Connect authorization, remote agent transport, avatar runtime, or production security certification is implemented by this repository yet.

## Goals

- Model biological, environmental, and digital observations with explicit provenance and connection state.
- Keep collection consent explicit, granular, revocable, and separate from data display.
- Support offline-first Android development with Kotlin and Jetpack Compose.
- Establish a documented boundary for future HSLL/HSE authenticated agent messaging.
- Make the system testable and understandable by human developers joining the project.

## Repository layout

- `android/` — Android application source and build configuration.
- `docs/` — architecture, privacy, data contract, threat model, and roadmap.
- `schemas/` — versioned machine-readable data contract.
- `scripts/` — local validation helpers.

## Engineering principles

1. Never fabricate sensor readings or infer that a source is connected when it is not.
2. Every observation carries source, capture time, units, quality, and provenance.
3. Missing, disconnected, denied, stale, and failed are distinct states.
4. Health data stays on-device by default; no upload without a separately reviewed and authorized design.
5. Secrets and private keys are never committed to the repository.
6. Cryptographic primitives are delegated to maintained platform libraries; no custom cryptography.
7. Demo data is visibly marked as synthetic.

## Build status

The first milestone establishes contracts, tests, and an Android shell. Hardware and Health Connect integration remain gated on runtime permissions and explicit user authorization.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).
