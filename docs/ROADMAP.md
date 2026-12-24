# HSLL Hybrid Sensing Roadmap

## M0 — Contracts and design
- [x] Hybrid edge/cloud architecture
- [x] Five sensing engine boundaries
- [x] Observation, evidence, consent, and provenance contract
- [x] OpenAPI draft
- [x] Threat model and deployment gates
- [ ] Domain model and unit tests

## M1 — Android sensing foundation
- Compose onboarding, source dashboard, consent center, diagnostics
- Runtime sensor capability discovery
- CameraX foreground session shell
- Opt-in microphone session shell
- SensorManager adapters for supported motion/light/pressure hardware
- Health Connect read-only adapter with per-data-type permissions
- Device-state adapters using supported Android APIs
- No live upload until cloud authorization and HSE validation exist

## M2 — Edge signal processing
- Camera pulse research estimator with motion, exposure, tracking, and signal-quality gates
- Audio feature extraction with raw audio discarded by default
- Motion and environmental feature normalization
- Battery, thermal, privacy-indicator, and background-policy testing
- Synthetic fixtures clearly labeled and separated from live source state

## M3 — HSE cloud ingestion
- API gateway, identity, device enrollment, consent registry
- Signed envelopes, idempotency, replay defense, rate limits
- Tenant-isolated encrypted observation store and audit ledger
- Revocation, export, deletion, retention, and device unlinking workflows

## M4 — Soulprint intelligence
- Provenance graph and source registry
- Personal baseline and temporal features
- Measured/reported/inferred distinctions and uncertainty
- Owner-controlled summaries and context packages

## M5 — Mira and authorized agent coordination
- Personal experience and Energy House visualization
- Per-connector identity, destination consent, expiry, and audit
- Minimum-necessary context sharing; no implied access to Gemini internals

## M6 — Pilot and production
- Real Pixel device test matrix
- Owner-authorized test account and verified provider/device permissions
- Security review, privacy disclosures, policy review, incident response, backups, key rotation, and penetration test
- Production deployment only after all release gates pass

## Definition of done

A milestone requires implemented code, automated tests, and real-device or live-cloud verification where applicable. Documentation or mockups alone do not establish runtime integration. Never claim a live sensor, connected provider, cloud deployment, or clinical-grade measurement without evidence.
