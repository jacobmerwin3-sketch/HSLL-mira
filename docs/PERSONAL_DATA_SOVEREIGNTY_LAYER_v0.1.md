# Project 7 — Personal Data Sovereignty Layer v0.2

Status: architecture specification. This document does not claim that external providers or institutions are connected, that all data flows are observable, or that legal rights are identical across jurisdictions.

## Governing principle

The individual is the primary authority over personal data and personal intelligence derived from it. The personal digital twin and personal AI exist to serve the individual. They are not institutional collection, profiling, or isolation channels.

Project 7 is a user-controlled sovereignty and interoperability layer spanning biological, environmental, digital, and energy-related information. It must preserve access to the individual's own data and useful intelligence while minimizing disclosure to platforms, agencies, service providers, and AI providers.

## Architecture invariants

- The human owner principal is the root authority for Project 7's personal-data policy.
- HSLL is the single coordination and policy architecture; HSE is its security boundary. Do not introduce a second broker, identity authority, crypto stack, or rights engine.
- Each AI identity (Mira/Grok, Gemini, ChatGPT, and future agents) remains a distinct principal with separate provider relationship, private context, keys, capabilities, and assurance state.
- No provider receives the full twin by default. Agents receive task-scoped, time-bounded, purpose-bound views.
- Default deny for unknown identity, provenance, rights, purpose, recipient, or authorization.
- No invisible institutional backdoor into the personal twin. Any external access must have a recorded legal basis, scope, purpose, recipient, and audit event. Project 7 cannot promise to veto every legally authorized disclosure.
- User consent is not a substitute for a valid legal basis, nor does a user-side policy magically bind an external organization that has not accepted it.
- No fabricated sensor readings, inferred facts presented as measurements, or unverified provider identity claims.
- No covert persistence, credential scraping, authentication bypass, unauthorized intrusion, or extraction of protected third-party data.

## System planes

### 1. Personal data plane

The individual's personal vault and digital twin store source observations and derived intelligence. Prefer local-first storage on the user's device or user-controlled infrastructure. Raw sensitive data remains local unless a narrowly scoped transfer is authorized.

Domains:
1. BIOLOGICAL: Health Connect, supported sensors, user-entered records, and authorized medical-record sources.
2. ENVIRONMENTAL: weather, air quality, noise, light, and location context from supported sensors or explicitly authorized providers.
3. DIGITAL: device/app usage summaries, permissions, connectivity state, and diagnostics through documented Android APIs and explicit grants.
4. ENERGY: battery, charging, thermal state, and platform-provided energy estimates. Estimates must be labelled; do not claim unsupported per-app precision.

### 2. Sovereignty control plane

The control plane is authoritative for Project 7's own collection, storage, processing, sharing, retention, export, and deletion. It must:
- define policies by data class, source, recipient principal, purpose, operation, time, and retention;
- issue narrow, revocable, time-bounded grants;
- enforce at both sender and recipient boundaries;
- record allow, redact, approval, deny, quarantine, revocation, export, and deletion events;
- expose a user-readable explanation for every decision;
- prevent derived artifacts from silently acquiring broader rights than their inputs.

For external systems, it supports lawful access, correction, objection, portability where available, privacy requests, appeals, and regulator complaints. It can constrain flows on user-controlled devices/accounts/networks where supported. It cannot unilaterally alter external databases, compel an organization without lawful process, or guarantee visibility into opaque server-side processing.

### 3. Observation and evidence plane

Maintain an append-only, tamper-evident data-flow ledger. Each event records:
- event ID, timestamp, actor/principal and assurance level;
- source, destination, data categories, artifact IDs/digests, and observed metadata;
- operation (collect, read, derive, disclose, export, delete, deny);
- stated purpose, legal/consent/grant basis, policy version and decision;
- evidence source and confidence;
- visibility class: OBSERVED, PROVIDER_REPORTED, USER_REPORTED, INFERRED, or UNKNOWN.

Never convert UNKNOWN or INFERRED into OBSERVED. Coverage reports must state which devices, accounts, protocols, and destinations were and were not observable. A content digest establishes integrity, not truth, authorship, ownership, or lawful collection.

### 4. Agent collaboration plane

Gemini, Grok/Mira, ChatGPT, and other agents collaborate through HSLL + HSE only when their provider-supported interfaces and actual credentials permit it. A2A, MCP, HTTPS, or provider SDKs may be adapter transports; they do not replace HSLL identity, policy, provenance, or HSE security.

Each task is represented by a scoped work order:
- owner principal and task ID;
- assigned agent principal and identity assurance;
- minimum necessary context references or redacted payload;
- allowed operations, purpose, deadline, and output destination;
- rights and lineage requirements;
- explicit prohibition on onward sharing unless separately granted.

Use reference-first exchange: share artifact IDs, digests, policy metadata, and approved summaries before transferring raw payloads. Each agent returns attributed outputs with parent lineage, model/provider identity when known, and uncertainty. Agents may critique each other's work but cannot broaden grants or synchronize private memories by implication.

No live agent-to-agent communication is claimed until authenticated provider endpoints, deployed HSLL/HSE services, and end-to-end tests demonstrate it. A shared repository is a development coordination surface, not proof of live messaging.

## Encryption and cryptographic design

Do not invent a new cipher or a proprietary "language" and call it stronger. Use mature, independently reviewed cryptographic primitives and a versioned HSLL/HSE protocol profile.

Required design direction:
- authenticated encryption with associated data (AEAD) for payload confidentiality and integrity;
- modern key agreement and key derivation with domain separation;
- separate keys per principal, device, session, and purpose where practical;
- authenticated identity and signed grants/manifests, with key rotation and revocation;
- nonce uniqueness, replay protection, bounded message size, expiry, rate limits, and secure error handling;
- forward-secrecy strategy for sessions where supported;
- hardware-backed Android Keystore key protection where available;
- encrypted local storage, secure backup/restore, and recovery that does not silently create an institutional recovery backdoor;
- cryptographic agility and a documented migration path, including post-quantum transition planning when standards and platform support are mature.

HSE must be threat-modelled and independently reviewed before production use. Existing experimental AES-GCM/HKDF/Ed25519 code is not automatically production-grade. Emoji or other textual encodings are transport representation only, never cryptography. Encryption does not establish authorization, truth, legal rights, or safe endpoint behavior.

## Android-only execution constraints

The Pixel client is the first user-controlled endpoint. Use documented Android APIs and user-visible permissions. UsageStats requires special user access; Health Connect requires per-data-type grants; environmental sources may require provider access; notification and accessibility access are not general-purpose telemetry shortcuts. A local VPN can observe or filter some network metadata when explicitly enabled but cannot decrypt arbitrary HTTPS or defeat certificate pinning. Do not claim complete network or platform visibility.

## Security and privacy gates

Before real personal data is admitted:
1. Threat model, data inventory, attacker model, and trust boundaries reviewed.
2. Per-source, per-purpose consent and clear permission UX.
3. Encrypted-at-rest storage, key management, backup and recovery tested.
4. Rights evaluation integrated at sender and recipient; parent restrictions inherited.
5. Data minimization, retention, export, deletion, revocation, and audit tests pass.
6. Android permission and network-observation coverage documented.
7. Security review and independent cryptographic review completed.
8. Status labels distinguish implemented, unit-tested, CI-verified, device-verified, deployed, and live-integrated.

## Delivery sequence

P0: Freeze this architecture and threat model; define canonical principal, grant, artifact, and audit-event schemas in existing HSLL/HSE.
P1: Implement append-only data-flow ledger and policy decision explanations using synthetic data.
P2: Complete encrypted local vault/key lifecycle before personal data collection.
P3: Build Android source adapters with honest coverage and permission states.
P4: Implement scoped agent work orders and recipient-side rights enforcement.
P5: Prove two-agent synthetic interoperability, denial, revocation, lineage, and replay resistance.
P6: Add provider adapters only through supported APIs and separately verified identity assurance.
P7: Add authorized institutional request/appeal workflows and evidence tracking.
P8: Conduct external security review and real-device verification before production personal data.

## Non-goals

- Unauthorized access to third-party systems or protected data.
- Claims of total observability or universal authority over external organizations.
- Institutional access to the full personal twin by default.
- Collapsing provider identities or sharing private memory automatically.
- Treating experimental cryptography or a CI-green build as production security.
