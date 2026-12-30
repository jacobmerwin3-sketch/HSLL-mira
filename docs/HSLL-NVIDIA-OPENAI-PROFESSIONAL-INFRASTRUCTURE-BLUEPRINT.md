# HSLL Partner Infrastructure Integration Blueprint
Version: 1.0
Status: architecture proposal committed to the Living Energy House branch; no NVIDIA or OpenAI partnership, credentials, deployment, or service connection is implied.

## Product principle

Use professional infrastructure where it is materially better than rebuilding it. Own the product, identity, permissions, world model, orchestration, memory policy, provenance, user experience, and portable integration contracts. Treat NVIDIA and OpenAI as replaceable capability providers behind HSLL/HSE boundaries, not as owners of the system.

Originality means original system design, integration, data model, experience, and governance—not rewriting GPU drivers, speech codecs, rendering engines, or foundation models.

## System ownership boundaries

### HSLL — owner authority and runtime
- Owns principal identity, device authority, avatar continuity, Energy House state, world selection, autonomy scopes, and user-facing controls.
- Holds the canonical scene graph and user-approved preferences.
- Decides which capability provider may receive a request and what minimum context it receives.
- Can run local-only, provider-assisted, or disconnected modes.

### HSE — exchange and protection
- Carries scoped requests and responses between HSLL and external providers.
- Enforces consent, purpose limitation, expiry, provenance, and revocation.
- Stores provider-neutral event records; secrets remain in platform secure storage and never in source control.
- Every provider response is untrusted input until HSLL validates it.

### NWA — independent world architecture
- Remains a separate architecture and world implementation.
- Exchanges explicitly selected artifacts with HSLL through HSE contracts.
- Retains its own identity, world state, provenance, and evaluation results.
- Competing worlds may be compared; they are not silently merged or deleted.

### Project 07 — Global Age Guarantee
- Owns the adult eligibility boundary and separate EDU routing policy.
- Adult access fails closed when eligibility is absent, invalid, expired, or revoked.
- The age decision is upstream of avatar, model, and rendering providers. NVIDIA/OpenAI services do not decide or infer a user's age.
- Minor EDU sessions use a separate product environment, account/session namespace, policy set, and content boundary.

## Provider capability map

| Capability | Candidate professional infrastructure | HSLL-owned responsibility |
|---|---|---|
| Conversational voice and optional live video | OpenAI GPT-Live / Realtime APIs | Session initiation, consent, scopes, identity continuity, provider routing, retention policy, revocation |
| Agent reasoning and delegated tasks | OpenAI models; optionally NVIDIA-hosted models | Mira principal, tools policy, action approval, provenance, cross-provider orchestration |
| Photorealistic digital human | NVIDIA ACE components, including Audio2Face and speech/avatar workflows | Mira identity specification, approved appearance assets, expression policy, animation state contract |
| 3D Energy House and Mirror Earth | NVIDIA Omniverse libraries and OpenUSD ecosystem | Canonical scene graph, persistent world state, object ownership, world boundaries, measured-vs-simulated labels |
| GPU inference and model serving | NVIDIA NIM / NVIDIA AI Enterprise where justified | Provider-neutral inference interface, model selection, cost/energy policy, fallback |
| Agent lifecycle and evaluation | NVIDIA NeMo where justified | HSLL acceptance criteria, test corpus ownership, evaluation records, release gates |

OpenAI GPT-Live documentation describes full-duplex spoken interaction and optional live video over WebRTC. NVIDIA ACE provides digital-human technologies, while Omniverse supports 3D workflows and digital-twin development. These are capability references, not evidence that an integration or commercial partnership exists.

## Runtime flow

1. User explicitly starts a session in the adult or EDU application.
2. Project 07 policy service returns a signed, short-lived eligibility/routing decision. No facial or voice age estimation.
3. HSLL resolves the user's local avatar/world state and requested capability.
4. HSE creates a purpose-limited provider envelope with minimum necessary context and an expiry.
5. Provider capability is invoked only if the relevant permission, connectivity, and budget policy allow it.
6. HSLL validates the response, records provenance, and applies only authorized actions.
7. Mira may propose changes freely within the UI; execution is limited to owner-granted, reversible scopes. Permission expansion always requires the owner.
8. On revocation, HSLL stops the session, invalidates provider credentials where supported, and blocks further exchange.

## Energy and cost controller

Every workload receives a class:
- E0: local state reads and UI updates.
- E1: local scene interaction and cached assets.
- E2: on-demand voice/model request.
- E3: active real-time audio/video or high-fidelity rendering.
- E4: offline generation, training, or world-scale simulation.

Default policy: E0/E1 while idle. E2 only on demand. E3 only during a visible, user-started session. E4 requires explicit scheduling and a resource budget.

Controller requirements:
- No continuous polling, background camera/microphone capture, or idle high-rate rendering.
- Prefer event-driven state changes, cache reuse, delta updates, adaptive frame rate, adaptive resolution, and GPU time limits.
- Route to local capability first when quality and device constraints permit; otherwise use the least-cost eligible provider.
- Track latency, energy estimate, provider cost, quality, and failure rate per capability.
- Do not claim energy savings without measurements. Mark estimated energy separately from measured device telemetry.
- If the budget is exhausted, degrade gracefully to cached/static scene, text, or local interaction rather than silently escalating spend.

## Portability and exit strategy

- Define provider-neutral HSLL capability contracts for speech session, avatar animation, scene rendering, inference, and delegated tools.
- Keep provider-specific adapters isolated. No provider SDK types in the canonical HSLL domain model.
- Store canonical user/world state in owner-controlled formats; provider caches are disposable.
- Support provider substitution and offline read-only operation.
- Never require a proprietary provider to decrypt or own the user's canonical identity, scene graph, or consent ledger.

## Security and privacy requirements

- Camera and microphone default off; foreground permission and visible capture indicator required.
- No background capture. Provide immediate stop and revocation.
- Do not transmit raw identity documents, full personal memory, or unrelated Bio-Envio streams to a provider.
- Provider credentials are server-side or platform-keystore protected; never committed to Git.
- Separate adult and EDU data planes, histories, credentials, tools, and policy configurations.
- Treat provider output as untrusted; validate structured actions against HSLL permissions.
- Maintain inspectable audit events without retaining unnecessary media.

## Delivery sequence

1. **Contract and provider inventory** — this document; confirm supported services, licensing, device targets, and commercial requirements.
2. **Adapter skeletons** — provider-neutral interfaces and disabled-by-default adapters; no credentials committed.
3. **First voice proof** — one user-started GPT-Live session, explicit mic/camera controls, HSE-scoped backend delegation, cost/latency logging.
4. **Digital human proof** — evaluate NVIDIA ACE on a supported workstation/cloud GPU; animate a licensed Mira asset with audio-driven facial motion.
5. **World proof** — export/import the Energy House scene through an OpenUSD-compatible pipeline; retain HSLL canonical scene ownership.
6. **Device bridge** — Android client connects to HSLL session broker; Pixel is a controller/client, not assumed to run workstation-class photorealistic rendering locally.
7. **Age boundary validation** — independent tests for adult fail-closed behavior and EDU separation before any adult capability is exposed.
8. **Production readiness** — load, privacy, abuse, resilience, cost, energy, licensing, and provider-exit tests.

## Acceptance gates

- No provider integration is described as live until credentials, a real request, and an observed response are verified.
- No NVIDIA/OpenAI partnership or endorsement is claimed without written confirmation.
- HSLL remains the source of truth for identity, permissions, scene state, provenance, and user controls.
- NWA remains independent.
- Project 07 adult/EDU separation is enforced before providers receive session context.
- Idle mode has no continuous high-cost workloads.
- Every autonomous action is authorized, attributable, inspectable, reversible, and revocable.
