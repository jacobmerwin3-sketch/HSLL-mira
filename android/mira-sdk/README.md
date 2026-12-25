# Mira SDK v1 — Android/JVM host contract

Mira SDK is a provider-neutral host library separating the Mira product from model providers.

Included:
- Provider adapter contract for local/self-hosted or authorized remote inference.
- Explicit model selection and bounded output-token requests.
- Separate ADULT and EDU environment authorization.
- Fail-closed age evidence handling: only VERIFIED_ADULT enters the adult environment; minor and unknown states are routed to EDU.
- Explicit tool invocation requiring a trusted verifier-issued, subject/tool/scope/purpose-bound grant. Model output never directly executes tools.
- No implicit telemetry, message persistence, identity upload, or bundled inference engine.

Add implementation(project(":mira-sdk")) to an Android host module. Implement MiraBackend for a supported local runtime or authorized provider endpoint. The host must obtain age evidence from the independently verified HSLL/HSE credential path; never accept a client-supplied boolean or self-asserted birthdate as proof.

The SDK defaults to denying tool grants until a trusted HSLL/HSE grant verifier is injected. This SDK is an integration surface, not a credential issuer, cryptographic verifier, sandbox, or production age-assurance certification. AgeEvidence is a typed boundary for host integration tests only. Production must replace it with a verifier-issued, signed, short-lived authorization result bound to subject, audience, purpose, expiry, nonce and revocation state. Adult and EDU deployments require separate server-side enforcement; client checks are defense in depth only.

Self-hosted inference is supplied by a host-selected backend adapter; no model weights or inference engine are bundled. Signed OTA update verification and rollback protection remain separate release-system requirements.
