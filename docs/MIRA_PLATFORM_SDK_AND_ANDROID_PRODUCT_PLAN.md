# Mira AI — native HSLL/HSE platform plan

Status: native authority contract added; executable runtime and production deployment remain gated.

## Architecture decision

Mira is a native HSLL + HSE platform. Kotlin is not the product architecture and must not own identity, policy, orchestration, authorization, conversation state, tool execution, or updates.

- **HSLL:** native platform runtime, conversation orchestration, model routing, agent lifecycle, typed capabilities, memory lifecycle, hosting and update orchestration.
- **HSE:** cryptographic identity binding, authenticated channels, grant verification, protected state, signatures, revocation and tamper-evident receipts.
- **Android:** optional thin device adapter for supported OS APIs and presentation only. Any Kotlin/Compose prototype is research/contract-test material and is not an authoritative Mira runtime.
- **Model/provider runtimes:** untrusted inference adapters. They do not own Mira identity, policy, tool authorization or memory.
- **Project 07:** supplies a minimized verifier-issued age eligibility proof; Mira does not receive raw identity records.

The authoritative declarative contract is `hsll/mira_platform_v1.hsll`. It is not represented as executable until the canonical HSLL compiler and HSE runtime validate and execute it.

## Native implementation sequence

1. Validate the native contract against the canonical HSLL grammar and compiler.
2. Implement the smallest HSLL-native Mira kernel: session lifecycle, typed message envelope, backend capability registry, bounded context and deterministic routing.
3. Bind all cryptographic operations and protected state to HSE APIs; no Kotlin or provider adapter may substitute for HSE authority.
4. Implement HSLL-native agent/tool dispatch with HSE-verified subject/tool/scope/purpose/expiry/nonce/revocation grants, approval gates, quotas, sandboxing and audit receipts.
5. Add native local and owner-hosted inference adapters; third-party providers remain explicitly authorized untrusted adapters.
6. Add owner-controlled encrypted memory, multimodal routing, export/delete and provenance.
7. Add signed self-hosted bundles and update manifests with pinned keys, monotonic versions, staged rollout and last-known-good rollback.
8. Integrate Project 07 verifier-issued age proofs and enforce Adult/EDU separation server-side.
9. Expose a minimal Android device/presentation adapter only after the native contract and host interface are stable.

## Security invariants

- Unknown age never enters the Adult environment; EDU has a separate policy domain.
- No client-supplied age boolean or self-asserted birthdate is accepted as proof.
- Model output is untrusted and never directly executes a tool.
- Every tool grant is subject, audience, tool, scope, purpose, expiry, nonce and revocation bound.
- No unsigned update, privilege escalation, hidden capture or unverified provider response.
- No local-inference claim when data leaves the device.

## Current prototype boundary

The Kotlin SDK and Compose screen in this branch are compatibility experiments only. They are not the Mira product runtime and must not be used as the authority for HSLL/HSE identity, policy, cryptography or execution. The current SDK age enum is a test seam, not cryptographic age proof. The current chat screen calls an OpenAI-compatible endpoint and does not provide local inference, multimodal generation, persistent memory, or a native HSLL runtime.

## Release gates

- Canonical compiler accepts the native contract and executable modules.
- HSE-backed crypto/grant tests and adversarial conformance tests pass.
- Native runtime integration tests pass.
- Reproducible signed build and update verification pass.
- Owner-hosted inference and local-device capability tests pass.
- Android adapter smoke test and physical Pixel 10 Pro validation pass.
- Independent security review before production identity or personal data.

## Competitive evaluation

Benchmark against Gemini, Grok, Meta AI and Muse only after a working native release exists. Measure task success, latency, cost per successful task, context retention, tool safety, privacy leakage, offline availability, multimodal quality and deployment control. Do not claim superiority without repeatable results.
