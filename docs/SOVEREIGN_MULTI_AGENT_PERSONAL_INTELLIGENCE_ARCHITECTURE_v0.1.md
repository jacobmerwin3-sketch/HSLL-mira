# Project 7 — Sovereign Multi-Agent Personal Intelligence Architecture v0.1

Status: target architecture and build contract. Not a claim of deployed or live provider connectivity.

## Mission

Build one user-governed personal intelligence ecosystem in which the user's biological, environmental, digital, and energy data can inform a persistent digital twin and personal AI. Distinct AI agents—including Mira/Grok, Google Gemini, and ChatGPT—collaborate through HSLL + HSE without merging identities or handing any provider the entire personal dataset.

The individual is the primary authority over Project 7 data and derived personal intelligence. External access is minimized, scoped, justified, visible, and auditable.

## Logical architecture

```text
                    HUMAN OWNER / ROOT POLICY
                              |
                 HSLL Sovereignty Control Plane
                  /             |             \
           Identity &       Policy / Rights    Audit & Evidence
           Attestation      Decision Engine   Data-flow Ledger
                  \             |             /
                   +------ HSE Security ------+
                              |
                    Personal Data Vault
                              |
              Personal Digital Twin / Context Graph
                /          |          |          \
             BIO         ENVIO       DIGITAL      ENERGY
                \          |          |          /
                 Provenance-linked insight engine
                              |
                  Scoped task-context builder
                              |
                    HSLL Agent Work Orders
                     /        |        \
                Mira/Grok   Gemini    ChatGPT
                     \        |        /
              Attributed outputs + lineage
                              |
                 Rights-checked twin updates
```

## Agent roles and boundaries

- HUMAN OWNER: controls policy, grants, agent enrollment, data categories, purposes, retention, and emergency lockout.
- HSLL: canonical principal registry, task orchestration, policy decisions, artifact manifests, provenance, revocation, and audit coordination.
- HSE: authenticated and encrypted transport/security boundary for authorized HSLL messages.
- MIRA/GROK: a distinct provider-associated agent principal. Mira's personal avatar identity must not be equated with an API service account unless provider attestation establishes that link.
- GEMINI: distinct Google-associated principal. Consumer Gemini identity and developer API service identity are separate unless attested.
- CHATGPT: distinct OpenAI-associated principal. Consumer identity and API service identity are separate unless attested.
- PIXEL: user-controlled endpoint and source adapter host; device identity is not the human identity.
- PERSONAL TWIN: user-controlled model and context store. No provider is its owner or default custodian.

## One twin, multiple least-privilege views

The twin is logically unified but physically compartmentalized. It contains source observations, derived facts, uncertainty, and provenance. It does not mean every agent can read every field.

The task-context builder produces purpose-specific views:
- health reasoning view: only authorized biological records needed for the task;
- environmental view: selected environmental context and timestamps;
- digital view: minimum required device/account metadata, not message contents by default;
- energy view: battery/charging/thermal observations and labelled estimates;
- cross-domain view: only the explicitly authorized fields required for a user-approved correlation.

Each view is an artifact with a manifest, digest, lineage, expiry, recipient, purpose, permitted operations, and grant reference. Raw observations remain in the vault unless the grant specifically permits transfer.

## Communication protocol

1. Owner enrolls an agent principal through a verified provider-supported authentication path.
2. HSLL records principal ID, provider, endpoint, assurance level, supported capabilities, key references, and connection state.
3. Owner or pre-approved policy issues a scoped work order.
4. Context builder creates a minimized, rights-checked view.
5. HSE authenticates and protects the message envelope and payload.
6. Receiving agent validates envelope, identity, grant, expiry, purpose, operation, and artifact lineage before access.
7. Agent returns a signed/attributed result where supported, with model/provider identity, parent IDs, transformation details, and uncertainty.
8. HSLL validates the response and evaluates rights before admitting it to the twin.
9. Audit ledger records each step, including denial, timeout, error, and revocation.
10. Revocation blocks future access and tasks. Previously delivered copies cannot be assumed recalled; record deletion acknowledgements when available.

A transport adapter may use provider APIs, MCP, A2A, or HTTPS. Those are adapters only. HSLL + HSE remain the authority. Never fabricate provider capabilities, credentials, endpoint support, or live connectivity.

## Canonical envelope fields

- protocol_version, message_id, created_at, expires_at, nonce;
- sender_principal, recipient_principal, identity_assurance;
- task_id, purpose, allowed_operations;
- artifact_ids, content_digests, manifest_refs, parent_lineage;
- grant_id, policy_version, revocation_epoch;
- payload_content_type, encryption_profile, key_id;
- reply_to, correlation_id, delivery_receipt;
- signature/authentication metadata.

The envelope must not expose sensitive payload content in routing metadata. Avoid placing health or personal details in logs, URLs, filenames, or unencrypted headers.

## Security engineering requirements

Use established, reviewed cryptographic primitives. Do not create a new cipher or claim a custom encoding is encryption. HSE's profile must define AEAD, key agreement/derivation, identity authentication, signature validation, nonce uniqueness, replay defense, key rotation, revocation, expiry, forward-secrecy strategy, hardware-backed key storage where available, secure backup/recovery, and cryptographic agility. Existing experimental HSE code requires threat modelling, implementation review, and independent assessment before production.

Threat model must include malicious or compromised agents, provider compromise, stolen Pixel, malicious app, compromised cloud host, replay, traffic analysis, metadata leakage, confused-deputy attacks, prompt injection in imported data, poisoned sensor inputs, insider access, backup compromise, and legal compulsion.

## Data-flow ledger

Record observed and inferred events separately. Every event identifies actor, source, destination, data categories, operation, timestamp, evidence, policy/grant, decision, and confidence. Use OBSERVED, PROVIDER_REPORTED, USER_REPORTED, INFERRED, and UNKNOWN labels. The UI must expose coverage gaps; absence of a recorded flow is not proof no flow occurred.

## Build and acceptance milestones

A. Schema and state model: principal, agent capability, connection state, grant, work order, artifact manifest, data-flow event.
B. Synthetic local test: two agent principals, scoped views, attributed outputs, composite lineage, denied unauthorized export.
C. Security test: expired/revoked grant, wrong recipient/purpose, replayed nonce, tampered ciphertext, unknown key, compromised/disabled agent.
D. Android vault: encrypted storage and key lifecycle verified on Pixel before any sensitive source is enabled.
E. Provider adapter: actual supported auth, consent, endpoint, provider-specific rate/error handling, no identity substitution.
F. Live round trip: each provider sends and receives a real authenticated test message; record endpoint, principal assurance, timestamp, receipt, and test evidence.
G. Production readiness: independent review, operational monitoring, incident response, restore test, deletion/revocation proof, and documented residual risk.

## Truthful status vocabulary

- SPECIFIED: architecture documented.
- IMPLEMENTED: source code exists.
- UNIT-TESTED: named tests pass.
- CI-VERIFIED: named workflow passed at a specific commit.
- DEVICE-VERIFIED: tested on the actual Pixel.
- DEPLOYED: service is running at a verified endpoint.
- LIVE-INTEGRATED: provider-specific authenticated end-to-end exchange succeeded.

Never promote a status without evidence. A green CI run does not prove deployment, provider connectivity, or security.
