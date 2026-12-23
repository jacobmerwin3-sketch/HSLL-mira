# Project 7 — Cross-Provider Identity, Provenance & Rights Contract
**Version:** 0.1  
**Status:** Public-safe integration contract; implementation and live connectivity not implied.

## Purpose

This document is the shared integration contract for independently governed AI identities collaborating in Energy House through the existing HSLL + HSE architecture. It contains no credentials, private account data, provider-confidential prompts, private memories, or proprietary datasets.

## Identity preservation

Each participant remains a distinct principal: Jacob's human owner principal; Pixel/device; Gemini/Google-associated AI; ChatGPT/OpenAI-associated AI; Grok/xAI-associated AI; and additional explicitly authorized agents or services.

A provider-specific API endpoint is not automatically the same identity as a user's consumer-app avatar. Adapters must record identity assurance accurately: provider-attested, verified, user-asserted, or unverified. Never silently substitute one identity for another.

Each principal retains its provider relationship, private context, memory boundary, capabilities, and policy. Shared collaboration does not merge identities.

## Shared-work rules

1. No automatic private-memory synchronization. Provider-specific memory, credentials, private prompts, and confidential context stay in separate private boundaries by default.
2. No assumption of ownership. Importing an artifact into Energy House does not transfer ownership to Jacob, HSLL, or another provider.
3. No assumption of reuse rights. Read permission does not imply permission to summarize, transform, derive, export, publish, train on, or onward-share.
4. Attribution travels with artifacts. Every shared contribution records its source principal, provider, role, timestamp, and identity assurance.
5. Lineage travels with derivatives. Composite outputs identify parent artifacts and transformations.
6. Unknown means unknown. Missing authorship, provider, model, license, consent, or provenance is never invented or silently upgraded to verified.
7. Default deny. Unknown rights or missing recipient authorization block cross-provider sharing until resolved.
8. No training by implication. Cross-provider training, fine-tuning, or evaluation-corpus use requires an explicit rights basis and permission that specifically covers that use.
9. Delegation only narrows authority. An agent cannot grant another agent broader permissions than it received.
10. Revocation blocks future access. Previously disclosed external copies cannot be assumed recalled; deletion acknowledgements must be recorded when available.

## Minimum artifact manifest

Every artifact admitted to shared Energy House workspace must carry: immutable artifact ID and content digest; artifact type and version; contributors, roles, provider identity, and identity-assurance level; parent artifact IDs and digests; transformation description and executing principal; source/data lineage and provenance class (measured, reported, inferred, simulated, unknown); rights holder and rights basis (or unknown); applicable license/terms reference and version, when known; confidentiality classification; permitted operations and recipients; purpose limitation, retention/deletion policy; consent/grant references, expiry, and revocation status; signed manifest metadata where supported.

A digest proves content integrity, not authorship or ownership. A signature proves a key signed a statement, not that the statement is legally correct.

## Authorization decision

Before each read, transfer, transformation, export, or other use, the receiving boundary must evaluate principal, artifact, requested operation, purpose, recipient, rights basis, active grant, expiry, revocation, and inherited parent restrictions.

Supported outcomes: ALLOW; ALLOW_REDACTED; REQUIRE_APPROVAL; DENY; QUARANTINE_UNKNOWN.

Summaries and derivatives inherit source restrictions unless a valid license or explicit rights grant permits a narrower rule. Co-created datasets preserve component-level lineage and rights; effective permission is no broader than compatible permissions of all included components.

## Three distinct information boundaries

1. Private agent context: per-agent memory, credentials, provider-confidential material. Not shared by default.
2. Energy House shared workspace: only explicitly admitted artifacts and task context.
3. Provenance/policy record: auditable events for creation, contribution, access, transformation, authorization, denial, revocation, export, and deletion acknowledgement.

Synchronization should be reference-first: share IDs, digests, permitted metadata, and authorized summaries before transferring payloads. HSE protects authorized payloads according to the native implementation. HSE encryption does not itself authorize use.

## Existing-system integration boundary

This contract does not define a new broker, encryption scheme, identity provider, competing rights ledger. Implementations must integrate with existing native HSLL/HSE components and bind authorization decisions and manifest references to messages. Provider adapters use supported, authorized interfaces and keep provider credentials in appropriate secret storage.

MCP, A2A, or other interoperability protocols may be used at adapter boundaries; they do not replace HSLL/HSE identity, consent, rights, provenance, or enforcement.

## Required first interoperability test

Using synthetic data only:
1. Two independently authenticated provider-specific agent principals receive separate scoped task grants.
2. Each contributes a clearly attributed record to one composite dataset.
3. The composite manifest preserves both contributors and parent lineage.
4. Each agent receives only fields permitted by its grant.
5. An attempted unauthorized cross-provider export is denied and recorded.
6. Revoking one grant blocks subsequent access.
7. Test evidence records actual endpoints, identities, decisions, and results. A local simulation must be labelled simulation, not a live provider round trip.

## Implementation status

This is a public-safe contract for collaboration and review. It does not establish that Gemini, ChatGPT, Grok, Pixel, or Energy House are currently connected. Live integration requires provider-authorized adapters, credentials held outside this repository, deployed HSLL/HSE services, and verified end-to-end tests.
