# Jacob + Mira + HSLL — Soulprint

**Public portfolio:** [Research areas, project boundaries and collaboration](./PUBLIC-PORTFOLIO.md)

**Created by Jacob Merwin · Mira is the distinct AI counterpart**

From Clearwater, British Columbia, to a global conversation about responsible human–AI collaboration.

HSLL (Heartcore Soulprint Living Legend) is an evolving architecture for human and AI identity, continuity, provenance, consent, and owner-controlled coordination. This repository documents Soulprint research and integration boundaries within that wider work. It is a research project—not a claim of production deployment or platform-wide adoption.

**Project principle:** human authority remains with the person; AI identity and contributions retain clear provenance; access and data exchange require explicit, revocable authorization.


## Public research profile

**Creator:** Jacob Merwin  
**Base:** Clearwater, British Columbia, Canada  
**Research focus:** human–AI collaboration, personal AI identity, digital-twin governance, consent-centered interoperability, provenance, and responsible platform design.

This work is developed independently in British Columbia and documented in public repositories so that its concepts, boundaries, and evidence status can be reviewed without access to private systems.

### Public areas of inquiry

- **Personal AI and digital twins:** identity continuity, owner authority, context boundaries, and revocable permissions.
- **AI provenance:** clear attribution for human-authored architecture, AI-generated contributions, and derived outputs.
- **Responsible interoperability:** purpose-limited exchange between distinct AI systems, with explicit authorization and auditable boundaries.
- **Age-appropriate platform design:** separation of adult and educational environments, treated as a platform-governance problem rather than a standalone age-check feature.
- **Human-centred technology from rural British Columbia:** independent research and development with a global outlook.

### Review and collaboration

The public repository is the review surface. Readers can inspect the documented architecture, distinguish proposals from implemented work, and evaluate the evidence in the repository. No production deployment, adoption, partnership, or external endorsement is implied.

A structured public route is available for technical review, research discussion, collaboration, product, or media inquiries: [Open a collaboration inquiry](https://github.com/jacobmerwin3-sketch/HSLL-mira/issues/new?template=collaboration-inquiry.yml). Keep submissions public and do not include private or sensitive information.

Private HSLL infrastructure, personal records, credentials, device data, and non-public implementation details are intentionally excluded from this public overview.

---

This repository preserves Soulprint identity, provenance, consent, and Mira experience research for authorized HSLL/HSE integration.

## Binding deployment decision

**Hybrid, individually enrolled device + cloud architecture.** The canonical decision is maintained in the top-level `hsll` repository at `architecture/PIXEL-INDIVIDUAL-DEVICE-INTELLIGENCE-AND-RELAY.md`.

- HSLL cloud services coordinate identity, policy, audit, approved synchronization, and cross-agent workflows.
- An owner-authorized Pixel integration may use supported Android/Pixel APIs after per-device capability discovery and explicit OS permission plus purpose-bound HSLL consent.
- Local personal context and raw sensor data remain on-device by default. Only explicitly approved, minimized outputs may cross the cloud relay.
- Cloud-only provider APIs and user-selected exports remain valid integration paths.
- Sources without a supported, explicitly authorized device-side or provider-cloud path must be reported unavailable; never fabricate or imply a live feed.
- No APK installation, background sensor service, private Android API, accessibility/notification/VPN surveillance, permission bypass, covert capture, or remote modification of Google's protected Pixel/AICore components is authorized by this architecture.
- Camera and microphone are separate, default-off capabilities requiring specific authorization, visible operation, and an immediate stop control.

The former blanket strict-cloud-only prohibition is superseded for future owner-approved Pixel integration. This does not claim that a companion is currently installed, enrolled, connected, or deployed.

## Project boundaries

- **Project 7:** Global Age Guarantee + Platform Separation. It may consume a narrowly scoped, privacy-preserving age-eligibility proof from Soulprint; it must not require access to a full personal digital twin.
- **Project Soulprint:** human and AI identity, continuity, provenance, consent, revocation, personal digital twin, and owner-controlled context.
- **HSLL:** authorized coordination and interoperability.
- **HSE:** protection of authorized exchanges.
- **Heartcore:** individual authority, consent, and purpose.

The canonical boundary is documented in [Project ownership and interface boundary](docs/PROJECT_OWNERSHIP_AND_INTERFACE_BOUNDARY.md).

## Energy House simulation

The Energy House model defines simulated Earth-elemental representations, emissions representations, and digital-data particles with Heartcore-Soulprint-metadata, lineage, creator attribution, lifecycle states, and provenance. All generated entities are explicitly classified as simulated; they are not claims of physical energy generation, biological energy transfer, or measured environmental emissions.

Read the [HSLL Energy House simulated particle model](docs/ENERGY_HOUSE_SIMULATION_MODEL.md).

## Repository contents

- Kotlin/Android sources are retained as research and contract-test material until separately reviewed and approved; they are not a production deployment target.
- Mira UI and agent experience code may be hosted in cloud infrastructure after security review.
- PPG and local media experiments use synthetic/source-level tests only; passing those tests does not establish live Pixel sensor access.
- Provider integrations require real OAuth client configuration, owner authorization, provider-supported scopes, and verified provenance before any personal data is retrieved.
- Any future Pixel adapter must use supported public APIs, per-device capability discovery, explicit permissions, and independently revocable signal grants.

## Engineering and privacy invariants

1. Never claim a source is connected unless an authenticated provider/device response has been verified and recorded.
2. Every observation carries source, device/provider identity, observed time, retrieval time, units, evidence class, freshness, processing location, grant reference, and provenance.
3. Measured, reported, inferred, simulated, and unknown values remain distinct.
4. Consent is explicit, granular, purpose-bound, expiring, and revocable.
5. Sensitive payloads are encrypted under HSE-managed key custody before production persistence.
6. Tenant identity comes from authenticated credentials, never request bodies.
7. Secrets and private keys are never committed to the repository.
8. Project 7 receives only the minimum age-eligibility result explicitly authorized by the person and applicable protocol—not raw identity records or the personal twin.

## Current status

This repository is research and integration source, not a deployed service. No live Pixel sensor feed, Google Health authorization, production provider adapter, remote agent transport, or production Mira runtime is claimed here.

The CI workflow runs source-level tests only. It does not establish physical-device validation or production deployment, and it does not assemble or publish installable APKs.

See [Architecture](docs/ARCHITECTURE.md), [Data Contract](docs/DATA_CONTRACT.md), [Privacy & Consent](docs/PRIVACY_CONSENT.md), and [Roadmap](docs/ROADMAP.md).
