# Project 7 Roadmap

## M0 — Foundation (current)
- [x] Repository structure and engineering boundaries
- [x] Observation/source-state contract
- [x] Privacy and consent baseline
- [x] Threat model and roadmap
- [ ] Kotlin domain model and unit tests
- [ ] Android shell and build verification

## M1 — Local Android demonstrator
- Compose dashboard showing source states and clearly labeled synthetic fixtures
- Local persistence with schema migration strategy
- Consent settings and source diagnostics
- Pixel device installation and smoke test

## M2 — Authorized device data
- Health Connect availability and permission flow
- Read-only, minimum-scope metrics selected by the user
- Android sensor adapters only where device APIs and permissions support them
- Freshness, provenance, and failure-state tests

## M3 — Heartcore / Soulprint integration
- Define reviewed interfaces and data mapping
- Confirm identity, consent, and data ownership boundaries
- Implement only after source access and purpose are authorized

## M4 — HSLL/HSE agent coordination
- Specify identity, signed messages, authorization, expiry, replay defense, audit, and revocation
- Build test harness before connecting external agents
- No live cross-platform agent communication is claimed until deployed and verified

## M5 — Mira / Energy House experience
- Persistent avatar identity and interaction shell
- Energy House visualization driven by validated state
- Voice/video integration only through supported, authorized platform capabilities

## Definition of done
A milestone is complete only when code exists, automated tests pass, and any device-dependent behavior has been exercised on a real supported device. Documentation or mockups alone do not count as runtime integration.
