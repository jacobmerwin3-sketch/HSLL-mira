# Mira AI — Platform and SDK engineering baseline

Status: implementation slice v1; not a production competitor claim.

## Product shape
Mira is the user-facing AI platform in the existing HSLL Project 7 Android application. It does not silently impersonate consumer identities from Gemini, ChatGPT, or Grok.

## Product surfaces
- Android application: Compose UI, account/session controls, conversation history, model picker, agent/tool permissions, privacy controls, age-gated environment.
- Mira SDK: provider-neutral client contract, policy gate, explicit tool registry, local/self-hosted and authorized remote backend adapters.
- HSLL/HSE: identity, consent, provenance, secure exchange, age proof verification and policy decisions.
- Ghost Cloud: optional owner-operated control plane for sync, routing, model hosting and signed release metadata.
- EDU: distinct minor environment; no access to adult-only capabilities.
- Adult environment: requires verified, audience-bound age eligibility from the Project 07 credential verifier.

## Required production architecture
1. Inference adapters: local model runtime on device where hardware permits; owner-hosted inference endpoint; authorized third-party provider adapter. Expose capabilities, context limits, modality support, residency and cost metadata. Never claim local inference if a request leaves the device.
2. Conversation runtime: bounded context windows, user-controlled memory, export/delete, per-conversation retention, retrieval provenance, and explicit cross-agent sharing.
3. Agent runtime: typed tool manifests, capability grants, user approval for high-impact actions, sandboxing, quotas, timeouts, and audit receipts. Model-generated instructions are untrusted input.
4. Self-hosting: reproducible service bundles, owner-held keys, tenant isolation, health checks, resource quotas and encrypted backups. No vendor-held master key.
5. Self-updating: signed release manifest, pinned signing keys, monotonic version counter, staged rollout, health verification and rollback to last-known-good. No unsigned or model-authored update execution.
6. Android security: Keystore-backed key wrapping, backup exclusion for secrets, visible sensitive capabilities, explicit OS permissions, and supported package/update mechanisms.
7. Project 07: issuer/verifier separation, minimal age claims, proof audience/purpose/expiry binding, replay prevention, revocation, and independent conformance testing. BC Services Card or government ID use requires formal provider authorization and partnership.

## SDK v1 implementation
The android/mira-sdk module provides a MiraBackend adapter contract, typed messages/requests/responses, explicit adult/EDU environment gate, default-deny tool invocation requiring a trusted verifier-issued, subject/tool/scope/purpose-bound grant, and no implicit storage, telemetry, or automatic tool execution. The age evidence enum is an integration seam only, not cryptographic proof. Production hosts must accept only a verifier-issued HSLL/HSE authorization artifact.

## Release gates
- Unit tests for adult/minor/unknown routing, backend identity and tool scope.
- Android build and APK artifact from CI.
- Emulator smoke test and physical Pixel 10 Pro install/launch test.
- HSE verifier integration and server-side Seven Gate enforcement.
- Independent application and cryptographic review before production identity data.
- Signed release provenance and reproducible build attestation.

## Competitive evaluation
Do not claim superiority over Gemini, ChatGPT and Grok without repeatable benchmarks. Evaluate task success, latency, cost per successful task, context retention, tool safety, privacy leakage, offline availability, accessibility, multimodal quality, and user-controlled deployment against current published baselines.
