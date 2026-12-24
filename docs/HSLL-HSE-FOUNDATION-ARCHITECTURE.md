# HSLL + HSE Foundation Architecture

Status: architecture baseline; implementation is incremental and experimental.
Owner: Project 7 / personal sovereign infrastructure.
Primary constraint: native HSLL + HSE protocol and runtime logic. Android is the first endpoint, not the system boundary.

## 1. Mission

Build an invisible, extensible infrastructure fabric that securely connects authorized humans, AI agents, devices, data sources, digital twins, environments and services. Visible applications and avatars are clients of this fabric, not the architecture itself.

The platform has four core properties:

1. **Connectivity:** discover, address, route and coordinate authorized principals and endpoints.
2. **Sovereignty:** the human remains the authority over identity, data, consent, delegation and revocation.
3. **Security:** protect payloads end-to-end; treat brokers and transports as untrusted relays.
4. **Adaptation:** measure, test and improve system algorithms through a governed feedback loop.

## 2. Logical architecture

### A. Principal and identity plane

- Human principal, personal-AI principal, service principal and device principal are distinct identities.
- A device is not a human identity; an AI agent is not the human.
- Every principal has a stable opaque identifier, key material, lifecycle state and capability set.
- Enrollment, key rotation, recovery, suspension and revocation are explicit lifecycle operations.
- Authentication proves which principal controls a credential. Authorization separately checks a signed, scoped, expiring consent grant.

### B. HSLL coordination plane

HSLL is the native coordination and connectivity fabric. It owns:

- Principal and endpoint discovery.
- Capability and service registration.
- Message addressing, routing and delivery receipts.
- Agent-to-agent task negotiation and delegation.
- Event streams, state synchronization and subscriptions.
- Device and environment coordination.
- Message ordering, expiry, replay identifiers and idempotency.
- Policy-aware routing and audit references.

HSLL transports opaque HSE capsules. A relay or broker must not need plaintext personal context to route a message.

### C. HSE security plane

HSE is the native trust and protection fabric. It owns:

- Hardware-backed local key protection where supported.
- Authenticated encryption of stored and transmitted payloads.
- Context-bound key derivation and key epochs.
- Device enrollment and authenticated key establishment.
- Signed identity assertions, consent grants and revocation statements.
- Forward secrecy / ratcheting design for live agent sessions.
- Integrity-protected audit checkpoints and anti-rollback controls.
- Crypto-agility and a staged post-quantum migration path.

Use established, independently reviewed cryptographic primitives. Do not invent ciphers, key exchange or signature algorithms. Biometrics, emotional states, personal history and public Soulprint data are never key material.

### D. Moment and digital-twin data plane

A canonical moment is a provenance-preserving composition of:

- Heartcore reference.
- Human Soulprint reference.
- Living Legend revision.
- Digital Twin revision.
- Personal-AI Soulprint reference.
- Permissions/policy version.
- Observations and moment identifier.

Every observation carries source, timestamp, units where relevant, and an epistemic class: measured, user-reported or AI-inferred. Inference must never be represented as measurement. Raw sensitive payloads are encrypted before persistence or transport.

Heartcore, Soulprint, Living Legend and Digital Twin are domain models and services behind HSLL/HSE, not separate app silos.

### E. Adaptive systems plane

The improvement engine continuously:

1. Collects minimized operational telemetry and explicitly permitted feedback.
2. Detects failures, latency, resource waste, drift and repeated coordination friction.
3. Produces candidate algorithm/configuration changes.
4. Runs unit, integration, security, privacy, compatibility and regression tests in isolation.
5. Compares candidates against fixed baselines and safety invariants.
6. Promotes only approved candidates through staged rollout.
7. Monitors results and automatically rolls back regressions.

The optimizer may propose changes to routing, caching, scheduling, resource allocation and model selection. It cannot rewrite identity roots, consent policy, cryptographic trust anchors, revocation controls or its own authorization. Those require separately authorized, reviewable changes.

### F. Endpoint and integration plane

The first endpoint is the user's Android Pixel. Future endpoints may include other phones, wearables, home systems, cloud runtimes and external AI providers.

Each connector is a least-privilege adapter:
- Explicit enrollment and permission scopes.
- Source provenance and freshness metadata.
- No implicit access to unrelated device data.
- Local buffering with encrypted persistence.
- Revocation and deletion behavior.
- A conformance test suite before joining the network.

External platforms are integrations, not trusted authorities. Their outputs are untrusted input until validated and attributed.

## 3. Control plane vs data plane

**Control plane:** identity lifecycle, endpoint registry, capability manifests, consent grants, policy versions, key epochs, routing policy, revocation and software release authorization.

**Data plane:** encrypted observations, moments, agent messages, task results, state updates and event delivery.

Control-plane changes are signed, versioned and auditable. Data-plane relays receive only the metadata needed to deliver opaque capsules. Minimize metadata and avoid direct personal identifiers in routing headers.

## 4. Canonical message envelope

The interoperable HSLL/HSE envelope must define, in one versioned schema:

- Protocol and schema version.
- Sender and recipient opaque principal references.
- Message ID, sequence number, creation time, expiry and replay nonce.
- Message type and purpose.
- Consent-grant reference and policy version.
- Key epoch and cryptographic suite identifiers.
- Authenticated ciphertext and authentication tag.
- Optional signature/checkpoint references.

All security-relevant header fields must be authenticated. Unknown versions, invalid tags, expired messages, replayed IDs, unauthorized purposes and revoked grants fail closed. The canonical serialization and exact cryptographic transcript must be specified before cross-platform interoperability is claimed.

## 5. Cryptographic interoperability gate

The current Android branch contains an experimental Android Keystore-backed HMAC-SHA-256/AES-256-GCM local vault. It currently uses an Android-specific envelope and binary AAD. The Python HSE-7 reference uses RFC 5869 HKDF-SHA-256 with a random root key as input keying material, canonical JSON AAD, and a different envelope shape.

These are **not interoperable** today.

Before production integration, select and document one canonical HSE-7 derivation and serialization contract. Android Keystore non-exportable keys constrain how RFC 5869 Extract can be performed: either define and review a PRK-root profile with matching implementations and test vectors, or use a hardware-backed derivation design that exactly implements the chosen profile. Do not silently label HKDF-Expand-only as full HKDF.

Publish deterministic test vectors for canonical context bytes, KDF output, AAD, envelope parsing and failure cases. Keep the Python reference as a test oracle only; production Android cryptographic operations remain native platform-backed Kotlin/JCA and Android Keystore.

## 6. Storage and privacy invariants

- No personal observation payload is persisted in plaintext.
- Encrypt before writing to SQLite, files, queues or cloud relays.
- Keep keys outside databases and backups; Android backup remains disabled for sensitive stores.
- Synthetic fixtures are used in development and CI.
- Store only the minimum routing metadata necessary.
- Separate measured, reported and inferred data.
- Consent is purpose-, recipient-, scope- and duration-bound.
- Revocation blocks future access and triggers defined key/session invalidation; deletion and cryptographic erasure semantics are documented.
- No production sensor ingestion until encrypted persistence, consent enforcement and deletion behavior pass tests.

## 7. Reliability and governance invariants

- Fail closed on authentication, authorization, parsing or policy errors.
- Least privilege for every agent and connector.
- Idempotent message handling and replay protection.
- Explicit expiry, retry, backpressure and dead-letter behavior.
- Signed software/configuration releases and rollback.
- Tamper-evident audit with trusted checkpoints; hash chaining alone is insufficient.
- No autonomous privilege escalation or self-approval.
- Human approval is required for changes to trust roots, consent rules, identity ownership and security policy.

## 8. Delivery sequence

### Foundation 0 — protocol freeze
Define principal IDs, canonical serialization, envelope, consent grant, message lifecycle, threat model and conformance vectors.

### Foundation 1 — native local security
Complete Android Keystore key lifecycle, interoperable HSE local capsules, encrypted observation persistence, migration strategy and device instrumentation tests.

### Foundation 2 — native HSLL runtime
Implement endpoint registry, authenticated message envelope, local event bus, routing contracts, replay/expiry/idempotency and policy enforcement.

### Foundation 3 — connected network
Deploy a minimal relay that handles opaque capsules only; implement enrollment, authenticated sessions, delivery receipts, revocation propagation and multi-endpoint tests.

### Foundation 4 — personal data fabric
Connect explicitly authorized Pixel data sources, Heartcore/Soulprint models, Living Legend and Digital Twin with provenance and consent enforcement.

### Foundation 5 — adaptive infrastructure
Introduce telemetry minimization, benchmark harness, candidate generation, isolated evaluation, staged promotion and automatic rollback.

### Foundation 6 — ecosystem integrations
Add Energy House, external AI runtimes, other devices and the personal companion/avatar as clients of the same HSLL/HSE fabric.

## 9. Current implementation reality

- Android app skeleton and principal/source registries exist.
- An experimental Android Keystore-backed local vault exists on branch `feat/native-hse-keystore`.
- JVM unit tests passed in the latest observed CI attempt.
- Android Keystore instrumentation tests were still running at the last status check; APK assembly and artifact upload had not started.
- ObservationStore currently writes observation values and provenance as plaintext. It is explicitly a development store and must not receive personal health data.
- The broker is not deployed and Android-to-broker transport is not connected.
- Device enrollment, distributed revocation, signed consent, end-to-end agent sessions, adaptive optimization and post-quantum key establishment are not implemented.
- No physical Pixel installation or on-device validation has been confirmed.

This document is the architecture baseline, not a claim that these capabilities are already operational.
