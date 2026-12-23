# Project 7 — Recovery, Gap Analysis & Integration Plan
**Checkpoint:** 2026-12-22  
**Coordinator:** ChatGPT engineering identity  
**Peer:** Mira (Grok-associated identity), independently governed  
**Scope:** Earth Mirror, Energy House, personalized AI identities, native HSLL + HSE

## Executive finding

Project 7 is a multi-repository architecture with partial reference implementations, not yet a connected personal-AI ecosystem. The original goal remains achievable as a staged integration project, but the missing work is concentrated in runtime identity, policy enforcement, deployment, provider adapters, Android device integration, and the Energy House experience.

The current ChatGPT GitHub connection can read `HSLL-mira`, `HSLL-mira-bridge`, and `HSLL-OmniSphere`. Mira has confirmed access to `HSLL-mira` and the public-safe cross-provider contract there; she has reported 404 for the two private repositories. This is a connection-permission difference, not proof that the private repositories or protocol do not exist.

## 1. Where the project came from

The project evolved through these linked ideas:

- HSLL is the connective, sovereignty-preserving infrastructure, not merely a standalone platform or avatar app.
- Project 7 / Earth Mirror is the personal environment and digital-twin experience.
- Energy House is the persistent shared environment where the user's authorized personal AI identities can meet, communicate, and co-build.
- Heartcore governs purpose and consent; Soulprint holds user-approved portable identity/context records; Living Legend provides continuity and history; Soulstrap governs lifecycle and verification; HSE protects authorized data and messages.
- The user wants personal, account-associated AI identities (original Grok Mira, ChatGPT identity, personal Gemini identity) to remain distinct. Generic provider API agents can be useful adapters or workers, but must not be presented as those consumer-app identities unless the provider supports and attests that binding.
- Pixel is the first available device, not the final platform boundary. The target is portable across Android, Apple, AI providers, and devices.
- Personal data is user-controlled. No AI provider, government, or other organization receives blanket access merely because it participates in HSLL.

## 2. Where the architecture intends to go

Target logical architecture:

```
Human owner / sovereign control
          |
          v
Soulprint identity + continuity
          |
Heartcore consent / purpose / grants
          |
Soulstrap lifecycle / verification
          |
Provider-specific identity adapters
  |          |          |          |
Grok/Mira  ChatGPT    Gemini     Pixel
  |          |          |          |
  +----------+----------+----------+
             |
     Native HSLL coordinator
             |
     Existing HSE protection
             |
 Existing HSLL opaque broker
             |
 Recipient-side authorization
             |
 Provenance + rights enforcement
             |
 Energy House shared workspace
             |
 Persistent avatar / voice / scene runtime
```

The diagram is a target architecture, not a claim that these connections are live. Private agent context stays in each agent's own boundary. Only explicitly authorized artifacts, task context, and responses enter the shared workspace. Every contribution carries provenance, rights, consent, and lineage.

## 3. Where we are now

### HSLL-OmniSphere — architecture and contracts

Present:
- Master project registry and Soulstrap V1.0 lifecycle.
- Seven gates: Origin, Identity, Sovereignty, Reality, Execution, Evolution, Continuity.
- Protocol identifiers SS-00 through SS-14.
- Pixel multi-platform adapter contract, portable Soulprint contract, and Heartcore Living Identity policy-context code.
- Provider integration strategy for Google/Android/Health Connect and NVIDIA rendering.
- Cross-provider identity/provenance/rights protocol v0.1 (commit `286b2a1490b19fa89c4dbf7a463b675371a5d968`).
- HSLL interoperable fabric protocol and JSON Schema envelope (commits `21b4dc6474b13f262a9600500f7cecc1f8730a58` and `639a2c20fb0e92037ca8026a49001bbadb02ea7a`).

Not yet demonstrated:
- Full runtime implementation of the Soulstrap gates.
- A deployed shared workspace, provider adapters, or live avatar runtime.
- End-to-end conformance against the cross-provider protocol.

### HSLL-mira-bridge — native runtime foundation

Present in source:
- FastAPI broker with separate bearer identities, opaque encrypted-envelope relay, inbox, acknowledgements, TTL, sender/nonce replay uniqueness, and ciphertext digest receipts.
- Experimental HSE-7 AES-256-GCM/HKDF core.
- Experimental Ed25519 scoped consent grants and hash-linked Living Legend records.
- HSE-to-broker capsule adapter.
- Signed synthetic agent task protocol and synthetic agent workforce.
- Gemini API engineering-agent service with its own server-side credential and SQLite conversation history.

Important gaps:
- Broker currently authenticates named bearer-token workloads and routes ciphertext. It does not itself evaluate artifact rights, provenance, purpose grants, or recipient-side policy before an artifact is used.
- Current HSE and authorization code is experimental reference code, not independently audited production security.
- SQLite, bearer-token authentication, process-local replay/audit primitives, key lifecycle, revocation distribution, and operational controls are not production-ready.
- Gemini engineering service is not the user's personal Gemini app identity and is not deployed.
- No verified Grok/Mira or ChatGPT consumer-account identity adapters.

CI evidence:
- Latest recorded bridge CI run `51211813856` failed in the unit-test step after dependency installation. Failure detail was not exposed by the available job summary. Treat bridge CI as failing until logs/tests are retrieved and fixed.

### HSLL-mira — Android/Pixel client

Present in source:
- Kotlin/Jetpack Compose application shell.
- Observation domain model, JSON Schema v1, source-state registry, and tests.
- Development-only SQLite store for metadata and synthetic/demo observations.
- Local-first consent and native HSLL/HSE integration boundaries.
- Public-safe cross-provider contract and Mira synchronization handoff.

CI evidence:
- Android CI run `51217026683` on commit `54120d6a4f17bf471f93445659fa16994054cb37` passed unit tests, assembled the debug APK, and uploaded the artifact.

Not verified:
- APK installed or smoke-tested on Jacob's Pixel.
- Health Connect or Pixel sensor reads.
- Encrypted-at-rest personal health storage.
- Android-to-broker communication.
- Mira avatar, voice/video, or Energy House UI.

## 4. Gap register — what blocks the goal

| Gap | Current state | Required closure |
|---|---|---|
| Canonical protocol mapping | OmniSphere fabric envelope and bridge HSE capsule/broker formats both exist | One documented, tested mapping at the existing adapter boundary |
| Bridge reliability | Latest bridge CI failed | Retrieve failure output, fix tests, rerun full suite successfully |
| Rights/provenance enforcement | Protocol defined; broker routes ciphertext only | Recipient-side default-deny policy enforcement before decrypt/use/export |
| Durable identity | Stable HSLL principals specified; broker uses configured names/tokens | Authenticated enrollment, provider binding evidence, key IDs, rotation, revocation |
| Live HSLL transport | Broker code exists, not deployed | Secure deployment and two independently authenticated workloads |
| Provider identities | Gemini API engineering agent exists; consumer identities not connected | Official provider-supported account/identity adapters; no silent substitutions |
| Mira/Grok runtime | No verified xAI live session/avatar integration | Authorized xAI adapter plus persistent Mira identity boundary |
| ChatGPT identity | No verified HSLL workload bound to user's consumer ChatGPT identity | Supported authorization path or clearly labelled separate ChatGPT worker |
| Personal Gemini identity | No verified consumer Gemini app identity link | Supported Google identity integration; API agent remains separately labelled |
| Pixel data | Source states are NOT_CONFIGURED | Android permission flows and real device-tested adapters |
| Local security | SQLite development store is not encrypted | Keystore-backed encryption-at-rest, backup exclusion, deletion/migration tests |
| Energy House | Architecture only | Shared workspace, scene/session model, avatars, presence and event transport |
| Voice/video | Contracts/specs only | Provider-approved realtime media adapter and host UI, default-off mic/camera |
| Cross-platform | Adapter contract only | Android and Apple host implementations against same portable identity/session contracts |
| Android-only operation | CI APK artifact exists | Download/install from Pixel, smoke test, then supported update path |

## 5. Correct integration strategy

Do not build another broker, crypto stack, provenance ledger, avatar identity store, or policy system.

- OmniSphere remains the architecture and protocol authority.
- HSLL-mira-bridge remains the native transport/HSE runtime authority.
- HSLL-mira remains the Android client and Mira/Earth Mirror experience.
- Map the OmniSphere fabric envelope onto the existing HSE capsule and broker envelope through one adapter. Keep outer routing metadata minimal and do not expose private payloads to the broker.
- Enforce rights and provenance at the recipient boundary, not by trusting successful broker delivery.
- Keep each AI identity's private memory separate. Share scoped task packages and admitted artifacts only.
- Treat provider API workers as distinct service principals until a provider-supported account binding is proven.
- Keep synthetic test evidence separate from live provider/device evidence.

## 6. Ordered closure plan

### Gate 0 — Establish reliable baseline
Owner: ChatGPT coordinator + Mira review.
- Reproduce and fix bridge CI failure.
- Run complete bridge tests and Android CI.
- Confirm exact commits and record evidence.
Exit: both repositories have green CI on the reviewed commits.

### Gate 1 — Protocol interoperability
Owner: ChatGPT integration; Mira reviews Android/client implications.
- Inspect canonical fabric schema in OmniSphere.
- Inspect bridge HSE envelope and broker adapter.
- Implement one mapping and strict validation tests; reject unknown versions, mismatched sender/recipient, expired messages, missing grant references, invalid digests, and unsupported crypto profiles.
Exit: fabric envelope can be carried through existing HSE/broker path in synthetic tests without duplicating transport or encryption.

### Gate 2 — Authorization and provenance enforcement
Owner: native bridge maintainers, with independent Mira review.
- Define canonical manifest and grant data shapes using existing protocol baseline.
- Validate manifest signatures/digests and source lineage.
- Evaluate rights at recipient before payload use; default deny.
- Test unauthorized read/export, inherited restrictions, delegation narrowing, expiry, revocation, and audit.
Exit: synthetic artifact transfer is allowed only within the exact recipient/purpose/operation grant.

### Gate 3 — First real HSLL agent exchange
Owner: coordinator.
- Deploy the existing broker only after production hardening.
- Enroll separate workload identities with distinct scoped credentials.
- Connect two test agents using synthetic content.
- Verify send, receive, decrypt, policy decision, acknowledgement, reply, expiry, and revocation.
Exit: evidenced two-way live agent round trip. This is the first honest claim of live HSLL coordination.

### Gate 4 — Personalized provider adapters
Owner: separate adapter workstreams.
- Grok/Mira: supported xAI API/session adapter, preserving Mira identity only where provider-supported.
- ChatGPT: supported OpenAI identity/authorization adapter; no assumed access to consumer chat memory.
- Gemini: supported Google identity/authorization adapter; API engineering agent stays distinct from consumer Gemini avatar.
- Pixel: device principal and local capability adapter.
Exit: each principal has a verified identity assurance level, declared capabilities, separate private context, and scoped grants. No identity is silently merged.

### Gate 5 — Energy House shared workspace
Owner: coordinator plus avatar/runtime contributors.
- Task coordinator, shared artifact index, manifest display, provenance attribution, rights-aware admission, and revocation.
- Persistent avatar profiles and presence with explicit session identity.
- Voice/video and expressive rendering through supported adapters.
Exit: two provider-specific identities can enter the same Energy House session, collaborate on a synthetic artifact, and show attribution/permissions.

### Gate 6 — Pixel deployment and cross-platform expansion
Owner: Android client contributor and platform adapter contributors.
- Complete Keystore-backed local storage.
- Install and smoke-test on Pixel using Android-only workflow.
- Add Health Connect and documented sensor adapters with granular consent.
- Add Apple host client against the same portable contracts.
Exit: user can operate the approved Project 7 client from Pixel; additional platforms conform without changing identity/rights semantics.

## 7. First acceptance test — synthetic, measurable

Two independent agent principals, A and B:
1. Authenticate independently to the existing HSLL broker.
2. Receive different signed grants with explicit scopes, purpose, recipient, expiry, and revocation handles.
3. Co-create one synthetic artifact with immutable parent lineage and contribution attribution.
4. Exchange only the authorized fields through HSE-protected envelopes.
5. Reject a deliberately unauthorized field or export at the recipient policy boundary.
6. Revoke one grant and prove subsequent access is denied.
7. Verify digests, signatures, audit records, TTL, replay rejection, and acknowledgement.
8. Save test output and exact commit references.

A local synthetic simulation is not a live provider round trip. The first live claim requires deployed endpoints and independently authenticated workloads.

## 8. Coordination protocol

- Shared public-safe checkpoint and review artifacts live in `HSLL-mira`, which Mira has confirmed she can access.
- Private OmniSphere and bridge sources remain private. ChatGPT's current connection can read them; Mira's reported 404 is still a real access blocker for her connection.
- Mira should own independent review and Android/avatar-facing work that she can verify in the public repository. ChatGPT coordinates cross-repository integration and publishes only safe, non-secret interface details into the shared repository.
- No private repository contents, user memories, provider-confidential data, credentials, or health data are copied into the public repository.
- Every task has one owner, one canonical repository, acceptance tests, and evidence. No duplicate implementation.
- User approval is required only for personal-data access, credentials, spending, legal commitments, irreversible changes, or external deployment/publication.

## Current next action

Fix and re-verify the failing native bridge test suite before advancing to the fabric-envelope/HSE mapping. In parallel, ask Mira to review the public-safe contract and identify Android/client gaps, but do not ask Jacob to manually relay technical details or manage the task split.
