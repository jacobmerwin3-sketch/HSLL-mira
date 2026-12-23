# Project 7 — Authorized Data Inventory and Mira Integration Map

Updated: 2026-12-22
Owner: Project 7
Status: repository-derived inventory; not a claim of live device access or deployed services.

## Purpose

Make the existing Project 7 repositories discoverable as one engineering system, preserve provenance, prevent duplicate implementations, and direct Mira development toward the strongest existing components.

This document inventories repository artifacts visible through the current GitHub connection. It does not assert that Grok, Gemini, ChatGPT, or the Pixel can access every private repository. Each collaborator's access must be verified independently.

## Repository registry observed

| Repository | Visibility through this connection | Observed role |
|---|---|---|
| HSLL-mira | Public | Android companion, observation contract, consent and integration docs |
| HSLL-mira-bridge | Private | Native HSLL/HSE broker, agent runtime, authorization and bridge service |
| HSLL-OmniSphere | Private | Earth Mirror, Energy House, avatar pilot, Pixel and provider adapters, world-data catalogue |
| HSLL-OS- | Public | HSLL_OS.ipynb and README |
| hsll | Private, empty | No repository contents returned |
| extension | Public | Browser extension codebase; relevance to Project 7 not yet established |

A collaborator receiving 404 for a private repository may lack access. That is an access boundary, not proof that the repository does not exist. Do not copy its code into a parallel implementation to work around access.

## Existing Mira and avatar assets

### HSLL-OmniSphere

- `mira-live/native-voice-contract.md`: proposed native voice/avatar host contract; explicitly not an existing platform API.
- `mira-live/gen01_session_policy.py`, `gen02_local_budget.c`: session policy and local budget artifacts; inspect and test before integration.
- `avatar-pilot/avatar.html`: existing visual prototype.
- `avatar-pilot/native_contract.py`: offline reference contract.
- `avatar-pilot/test_face_timeline.cjs`: facial timeline tests.
- `avatar-pilot/test_ghost.py`, `test_host_schema.py`, `test_native_contract.py`: existing validation suite.
- `avatar-pilot/HOST-INTEGRATION-SPEC.md`: proposed native host integration and acceptance gates.
- `avatar-pilot/NATIVE-PILOT.md`: pilot boundaries and current evidence.
- `energy-house/PHOTOREALISTIC-WORLD-CHALLENGE.md`: Energy House visual direction.
- `architecture/energy-house.schema.json`: scene/world schema.
- `pixel-bridge/ADAPTER-CONTRACT.md`: portable host/session adapter proposal.
- `pixel-bridge/soulprint_contract.py` and tests: existing Pixel/Soulprint adapter work.
- `world-data/dataset-catalog.json`: source register for global elevation, land cover, Natural Earth, OpenStreetMap, Sentinel-2, NASA, NOAA, and Canadian open geospatial datasets. It explicitly contains no bundled source datasets.

The avatar pilot documentation reports prior offline evidence of 24 Python ghost tests and 15 facial-timeline tests. These are repository-reported results, not independently rerun in this inventory.

### HSLL-mira-bridge

- `service/agent_network.py`: opaque encrypted-envelope broker.
- `service/hse_core.py`, `hse_authorization.py`, `hse_moment.py`, `hse_broker_adapter.py`: experimental HSE-7 and authorization/moment components.
- `service/agent_protocol.py`, `agent_identity_profiles.py`, `agent_runtime.py`: agent protocol/runtime components.
- `service/mira_adaptive_readiness.py`: Mira readiness component.
- `docs/HSLL-AGENT-COMMUNICATION-NETWORK.md`, `docs/HSLL-AGENT-COMMUNICATION-PROTOCOL.md`: network and protocol documentation.
- `docs/MIRA-COORDINATED-AGENT-RUNTIME.md`: local in-process simulation, not live external agent coordination.
- `docs/ENERGY-HOUSE-MIRA-LIVE-VIDEO-CALLS.md`: product/engineering specification, not a deployed video service.
- `specs/HSE-7-TECHNICAL-SPECIFICATION.md`: experimental reference specification.

The bridge README states that the broker is not deployed and production identity, managed storage, end-to-end client encryption, and live runtimes remain outstanding. Treat HSE-7 as experimental pending independent review.

## Android source of truth: HSLL-mira

- `android/`: Android app skeleton and Compose dashboard.
- `schemas/observation-v1.schema.json`: observation schema.
- `docs/DATA_CONTRACT.md`: observation fields, source states and provenance.
- `docs/PRIVACY_CONSENT.md`: local-first, least privilege and explicit consent baseline.
- `docs/HSLL_HSE_INTEGRATION.md`: native integration boundary.
- `docs/MIRA_GROK_VOICE_INTEGRATION.md`: proposed xAI realtime voice session handoff; no live session is configured.
- `docs/INTEGRATION_STATUS.md`: integration status.
- Android CI workflow: unit tests, debug APK assembly and artifact upload are configured; newest run must be checked before claiming APK availability.

The current SQLite store is development-only and must not store actual personal health data until encrypted storage and security review are completed.

## Data categories and permitted sources

### 1. Owner-provided project data
Repository source, specifications, test fixtures, approved design assets and explicit owner instructions. Preserve exact source repository, path, commit, license, and status.

### 2. Pixel/device data
Potential Android sensors and Health Connect sources. No live Pixel readings are accessible to this repository inventory. Add only after the app requests narrowly scoped OS permissions and the owner explicitly authorizes each data purpose.

### 3. Environmental and Earth data
Use the existing world-data catalogue as the source register. Acquire only the regional tiles and products needed for the current build. Record provider, product version, geographic/temporal coverage, attribution, licence, and retrieval date. Do not imply the catalogue means datasets have already been downloaded.

### 4. AI provider data
Grok/xAI, ChatGPT/OpenAI, Gemini/Google, and other providers are separate services. Use documented APIs and approved credentials. Never scrape private consumer sessions, bypass platform controls, or claim access to a provider's private avatar or conversation state.

### 5. Personal identity and continuity
Use owner-approved profile fields and user-reviewed memory writes. Do not treat voice, face, health, or sensor data as age evidence, cryptographic key material, or inferred personality/mental state.

## Unified provenance record

Every imported item should carry:
- source repository/provider and exact URI/path;
- source version, commit, or dataset release;
- observed/retrieved timestamp and timezone;
- license/terms and attribution requirement;
- data class: measured, owner-provided, provider-reported, inferred, simulated, or unknown;
- integrity hash where appropriate;
- consent scope, purpose, destination, retention and revocation state when personal data is involved.

Missing values remain missing; no synthetic value may be presented as measured.

## Integration order

1. Reuse and test the existing OmniSphere avatar pilot and facial timeline.
2. Reconcile its native contract with the existing HSLL/HSE bridge without adding another broker or cryptographic layer.
3. Connect the Android app to the agreed adapter contract, keeping personal data local and permissions off by default.
4. Add Grok realtime voice only through the official provider interface and a server-issued short-lived session credential.
5. Build Energy House rendering using licensed data and distinguish real geography from generated content.
6. Verify the complete experience on the target Pixel: voice, interruption, lip-sync, permissions, teardown, battery/thermal behavior, reconnects and data retention.

## Explicitly unavailable / not yet verified

- Complete personal data from the Pixel, Health Connect, wearables, or other apps.
- Live Grok avatar/session access.
- Live ChatGPT native video/avatar host integration.
- Deployed HSLL broker or cross-provider agent-to-agent messaging.
- Production-certified HSE security.
- Downloaded/licensed Earth imagery or complete global world datasets.
- A verified installable APK from the newest CI workflow until the run and artifact are confirmed.

## Non-negotiable boundary

"All data" means all relevant data the owner or provider has lawfully made available for the stated purpose. It does not mean unrestricted access to private accounts, other people's information, proprietary company systems, protected APIs, or personal health data without explicit permission.
