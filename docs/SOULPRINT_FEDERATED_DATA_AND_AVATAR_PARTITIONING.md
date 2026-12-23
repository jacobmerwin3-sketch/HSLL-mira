# Soulprint — Federated Data Acquisition and Personal AI Partitioning

**Status:** architecture and implementation work order  
**Date:** 2026-12-22  
**Ownership:** Project Soulprint  
**Integration:** HSLL coordination, HSE-protected exchange, Heartcore consent

## Objective

Build a continuously maintainable, federated personal-intelligence system that acquires the owner's lawfully accessible data and globally available information, preserves provenance and rights, and distributes only authorized context to distinct personal AI principals.

This is not a single unrestricted data lake and does not merge provider identities. It is a governed federation of sources, owner-controlled records, public knowledge, delegated credentials, and agent-specific context compartments.

## 1. Acquisition classes

### A. Owner personal sources

Examples include the owner's Pixel, Android sensors, Health Connect, owner-authorized Google services, personal files, calendars, mail, photos, notes, and other connected accounts.

Requirements:
- Use official Android APIs, provider APIs, OAuth authorization, or explicit user-selected file import.
- Record source identity, account/tenant scope, granted scopes, collection purpose, timestamp, retention, and revocation state.
- Request least-privilege scopes and collect only fields required for an enabled capability.
- Preserve raw source records separately from normalized observations where retention is authorized.
- Never scrape private consumer sessions or bypass provider controls.

### B. Global/public information

Examples include public scientific research, environmental and geospatial datasets, public registries, open government information, public web sources, and licensed reference datasets.

Requirements:
- Record publisher, canonical URL or dataset identifier, version, retrieval time, geographic/temporal coverage, licence, attribution, and integrity digest.
- Respect robots, API terms, rate limits, copyright, database rights, and access restrictions.
- Distinguish public facts, publisher claims, model inferences, and synthetic content.
- Make global knowledge available to avatars by relevance and licence, not by indiscriminate duplication.

### C. Collaborative contributions

Examples include information intentionally supplied by collaborators, other people, or their AI agents.

Requirements:
- Capture contributor identity/assurance, source, timestamp, contribution licence, permitted purposes, attribution, and downstream sharing/training restrictions.
- A contribution does not grant ownership of the contributor's underlying personal data.
- Cross-agent synchronization does not imply training or reuse permission.

### D. Credentials and delegated authority

Credentials are not ordinary personal-data records and must never be stored in avatar prompts, chat histories, observation tables, source-control files, or the public Soulprint record format.

Requirements:
- Prefer provider OAuth authorization and short-lived scoped access tokens.
- Store refresh tokens or other long-lived secrets only in a dedicated encrypted credential store backed by Android Keystore or an equivalent managed secret system.
- Keep credential material out of HSLL routing metadata and HSE plaintext payloads.
- Agents receive scoped, time-bounded delegated operations through a credential broker; they do not receive reusable master credentials.
- Record issuer, subject/account, scopes, expiry, consent grant, last use, and revocation state without logging secret values.
- Never collect passwords, session cookies, MFA codes, recovery codes, private keys, or credentials belonging to other people through scraping or bulk extraction.
- Revoke and rotate delegated access when grants expire, are withdrawn, or an agent is compromised.

## 2. ChatGPT-first personal intelligence

**Primary objective:** make ChatGPT the owner's primary personal AI environment. Soulprint, Heartcore, HSLL, and HSE are supporting infrastructure for authorized context, security, continuity, and capabilities; they are not a requirement to operate multiple chatbots.

### Primary interface and provider boundary

- ChatGPT is the default user-facing assistant and the primary destination for authorized personal context and project workflows.
- Prefer capabilities that work within ChatGPT's supported product surfaces: Projects, supported connected apps, approved GPT/app integrations, and documented APIs where available.
- Do not claim that a private backend, custom MCP server, or repository integration is available inside the Android ChatGPT app unless that exact surface and account capability have been verified.
- Keep provider-side ChatGPT memory and conversations under OpenAI's controls. Soulprint may hold separately authorized owner-controlled records and project artifacts; it must not pretend to read hidden ChatGPT internals or silently alter the underlying model.
- External AI providers are optional research or specialist endpoints, not mandatory peer chatbots. Their outputs may inform comparative evaluation only when lawfully and technically accessible.

### Competitive learning

- Collect public and licensed evidence: technical papers, model cards, release notes, API documentation, public benchmark results, security advisories, patents, open-source code, and documented product behavior.
- Respect access controls, terms, licences, rate limits, privacy, copyright, and database rights. Do not attempt to decrypt confidential provider systems, intercept private traffic, scrape private sessions, or obtain third-party credentials.
- Convert competitor observations into reproducible test cases and measurable requirements for ChatGPT-centred workflows.
- Record source, date, version, methodology, evidence class, limitations, and licence for every finding.
- Separate observed results from vendor claims, independent results, inference, and unknowns. Do not claim one model is best without a fair, versioned evaluation.

### Personal context and optional endpoints

- The owner's authorized personal records should be organized in Soulprint with source provenance, purpose, retention, and revocation.
- ChatGPT receives only context through a supported and explicitly authorized integration path. No hidden access to consumer app private memory or conversations is assumed.
- Optional external endpoints retain distinct provider identities and private contexts. Cross-provider exchange is limited to explicitly authorized artifacts and is not required for the core user experience.
- Credentials remain outside prompts, chat histories, observation tables, and avatar context. Use scoped OAuth/delegation through a separately reviewed secret-management boundary.

## 3. HSLL + HSE data path

The intended flow is:

```
Authorized source
    |
    v
Connector / acquisition adapter
    |
    v
Source validation + provenance + rights manifest
    |
    v
Soulprint personal vault or licensed global knowledge store
    |
    v
Heartcore purpose + consent grant
    |
    v
Recipient-side artifact admission and policy check
    |
    v
HSE protected envelope
    |
    v
HSLL opaque routing / coordination
    |
    v
Recipient revalidation before decrypt, use, export, or onward sharing
    |
    v
Avatar-specific context compartment
```

The exact mapping must reuse the existing OmniSphere fabric contract and bridge HSE/broker adapter. Do not create a second broker, crypto stack, or competing policy authority. The broker must not be treated as the authorization decision-maker merely because it can route an envelope.

## 4. Data lifecycle and evidence

Every item must retain a clear evidence class:
- observed: directly read from an authorized source;
- owner-provided: explicitly supplied by the owner;
- provider-reported: returned by a provider;
- public-source: retrieved from an identified public/licensed source;
- inferred: derived, with method and source lineage;
- simulated: generated test/demo data;
- unknown: provenance or reliability is insufficient.

Unknown must remain unknown. Inference must never be relabelled as observation. Synthetic data must never appear as a live personal reading.

Every collection and use must be governed by data class, source, purpose, recipient, operation, retention, and revocation. Sensitive data requires explicit owner approval before enabling a new source or purpose.

## 5. Implementation sequence

### Phase 1 — Source and principal registry
- Replace the three-entry placeholder source list with a typed source catalogue and honest state model.
- Add source capability, provider, account binding assurance, data classes, available scopes, purpose, consent state, and adapter readiness.
- Add tests proving unconfigured/disconnected sources cannot emit live observations.

### Phase 2 — Credential boundary
- Specify the Android Keystore-backed credential interface and token lifecycle.
- Keep secret values out of logs, databases, prompts, manifests, and source control.
- Implement only after threat modelling and review of backup, migration, revocation, and device-loss behavior.

### Phase 3 — Vault and provenance
- Design encrypted personal storage and separately licensed public knowledge storage.
- Add artifact manifests, lineage, retention, deletion, and recipient admission.
- Do not place actual personal or health data in the existing development SQLite store.

### Phase 4 — Avatar compartments
- Bind each supported personal AI principal to its own compartment.
- Add explicit shared-artifact grants and recipient-side enforcement.
- Test cross-avatar denial, purpose mismatch, expiry, revocation, provenance inheritance, and audit.

### Phase 5 — Real connectors
- Implement official Pixel/Android and provider-supported account adapters one by one.
- Begin with non-sensitive read-only scopes; add sensitive sources only after the vault and credential lifecycle pass review.
- Verify on the Pixel and record actual provider connection evidence.

### Phase 6 — HSLL/HSE live collaboration
- Reuse existing bridge and fabric contracts.
- Complete synthetic two-agent acceptance tests before real personal context is exchanged.
- Deploy only with authenticated workloads, managed secrets, secure transport, durable revocation, monitoring, and independent security review.

## 6. Current verified baseline and limitations

- Android source registry currently lists Health Connect, Pixel sensors, and HSLL network as not configured/disconnected.
- ObservationStore is a development SQLite store for metadata and synthetic/demo observations only.
- The portable Soulprint record contract explicitly excludes password, token, API-key, private-key, biometric, and other high-risk fields. Keep that separation; credentials belong in a dedicated secret store.
- The rights evaluator and artifact admission gate exist as local policy prototypes but are not integrated into every artifact access path.
- HSLL-mira-bridge contains an experimental HSE prototype and opaque broker code; the broker is not deployed and the cryptography is not production-certified.
- Gemini API engineering-agent code is not a binding to the owner's consumer Gemini identity.
- No live personal provider avatar exchange or global personal-data collection is verified.

## 7. Acceptance criteria

The system is not considered operational until evidence demonstrates:
- source-specific authorization and revocation;
- no secret leakage in logs, prompts, database rows, telemetry, or repository history;
- encrypted-at-rest storage and tested key lifecycle;
- distinct principal and compartment isolation;
- recipient-side rights/provenance enforcement on every access path;
- synthetic multi-agent send/receive/deny/revoke/audit tests;
- real-device verification for Android adapters;
- provider identity claims backed by provider-supported evidence;
- clear audit and owner controls for every data flow.

**Operating principle:** collect broadly where the owner has lawful access and has authorized the purpose; preserve source rights; compartmentalize personal context; share the minimum necessary artifact; never confuse possession of a credential with permission to use it.
