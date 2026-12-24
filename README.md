# Soulprint — HSLL Hybrid Sensing Ecosystem

## Binding deployment decision

**HYBRID EDGE/CLOUD.** A small, user-visible Android sensing client may run on an enrolled Pixel or other supported device. It accesses only hardware and platform data after the relevant Android permission and a separate purpose-bound HSLL consent grant are active. Signal quality checks and privacy-preserving feature extraction run at the edge; identity, longitudinal analysis, Soulprint context, orchestration, and storage run in the cloud.

This supersedes the earlier strict cloud-only sensing restriction. It does not authorize stealth capture, permission bypass, unrestricted device control, hidden background surveillance, or access to other apps' private data. Camera and microphone sessions must be user-visible, foreground, time-bounded, and immediately stoppable.

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume only a narrowly scoped, privacy-preserving age-eligibility proof explicitly authorized by the person; it must not access a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.
- **Mira:** personal AI experience and controlled connector orchestration.

## Architecture documents

- [Hybrid sensing architecture](docs/HSLL_HYBRID_SENSING_ARCHITECTURE.md)
- [OpenAPI draft](docs/HSLL_API_OPENAPI.yaml)
- [Security model and deployment plan](docs/HSLL_SECURITY_AND_DEPLOYMENT.md)
- [Architecture overview](docs/ARCHITECTURE.md)
- [Roadmap](docs/ROADMAP.md)
- [Privacy & consent](docs/PRIVACY_CONSENT.md)
- [Data contract](docs/DATA_CONTRACT.md)

## Five sensing engines

1. **Heartcore:** Health Connect read-only records and experimental foreground camera PPG/rPPG with strict signal-quality gates.
2. **Soulprint:** personal baselines, continuity, provenance, and measured/reported/inferred separation.
3. **BioEnvio:** supported environmental and motion sensors; external providers required for air-quality or temperature values not present on the phone.
4. **Digital Energy:** explicitly authorized device state and supported usage/connectivity signals.
5. **AI Perception:** contextual analysis over minimum-necessary, consented observations with uncertainty and evidence references.

## Engineering and privacy invariants

1. No sensor access before platform permission and purpose-bound consent.
2. Camera and microphone sessions are visible, foreground, time-bounded, and stoppable.
3. Audio is opt-in; raw audio retention is off by default and requires a separate grant.
4. Every observation carries source, timestamps, units, evidence class, quality, freshness, consent, and provenance.
5. Measured, provider-reported, user-reported, inferred, simulated, and unknown values remain distinct.
6. Tenant identity comes from authenticated credentials, never request bodies.
7. Sensitive payloads are encrypted under HSE-managed key custody before production persistence.
8. Secrets and private keys are never committed to source control.
9. User export, deletion, consent revocation, and device unlinking must be supported.
10. No live device feed, production provider connection, or deployment is claimed until verified on real infrastructure and hardware.

## Current status

The hybrid sensing architecture, API draft, security model, and deployment plan are design artifacts. They are not a deployed service or installed Pixel client. No live Pixel sensor feed, production cloud API, provider authorization, or production Mira runtime is claimed. Synthetic fixtures are for tests only and must never be represented as live observations.
