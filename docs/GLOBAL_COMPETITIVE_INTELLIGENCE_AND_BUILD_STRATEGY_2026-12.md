# Project 7 — Global Competitive Intelligence & Build Strategy
**Research checkpoint:** 2026-12-22  
**Scope:** Publicly documented capabilities only. No claim of access to competitors' confidential systems, private repositories, internal metrics, customer data, or undisclosed roadmaps.

## Executive conclusion

The competitive landscape is materially stronger than a simple "single-provider chatbots versus Project 7" framing. Competitors now ship persistent personal agents, proactive background work, Android companion nodes, agent identity governance, durable multi-agent orchestration, and low-latency realtime avatar APIs.

Project 7 must not claim it is already ahead of these systems. Its opportunity is to integrate these capabilities behind a coherent human-sovereign architecture: independently governed personal AI identities, rights-aware shared work, a native authenticated coordination layer, local-first device context, and a persistent shared avatar environment.

This combination is a product hypothesis, not a proven market lead. It becomes a defensible advantage only after working software, independent security review, device tests, latency/reliability benchmarks, and real provider integrations.

## Research boundary

Public sources reviewed include official product documentation, public technical specifications, standards bodies, public research indexes, public GitHub/documentation, and vendor-published benchmarks. Private competitor internals cannot be inspected from public evidence. Vendor benchmarks and security/compliance claims are labelled as vendor-reported and must be independently tested before relying on them.

## Competitive map

### 1. Persistent personal agents and proactive execution

**OpenAI dots**
- Always-on personal agents with a cloud computer/browser, connected apps, continuity from ChatGPT memory, proactive work, and mobile/desktop access.
- Product messaging describes ongoing responsibilities, check-ins, and human approval for actions.
- Implication: "persistent personal agent that keeps working" is no longer unique differentiation. Project 7 needs stronger provider-neutral identity and rights boundaries, not just a background agent.

**Google Gemini Agent**
- A continuous personal-agent conversation with background task handoff, proactive summaries/alerts, voice interaction, and native Google-app integrations.
- Official availability documentation lists Canada among rollout markets, with 18+ personal-account eligibility and confirmation before consequential actions.
- Implication: Google's own personal assistant can already act across its ecosystem. Project 7 must integrate without claiming control of or identity equivalence with the consumer Gemini agent.

**Hermes Agent**
- Public docs describe persistent curated memory, skills/procedural memory, named agents with separate models/memory/routines/chats, toolsets, browser and terminal tools, voice, schedules, delegation, and Android installation options.
- Implication: memory, agent personas, skills, delegation, and tool use are table stakes. Evaluate interoperability and identity/rights boundaries, rather than rebuilding its agent harness.

**OpenClaw**
- Official Android app is a companion node that connects to a separately running Gateway; it is not a self-contained Android-hosted gateway.
- Android app supports pairing, chat, voice, approvals, screen/device capabilities, and device-aware automation. A reachable host and secure Gateway endpoint are prerequisites.
- Implication: do not select it as the user's sole Android-only foundation when no computer/server host is available. Its device-node design is a useful comparison for Pixel capability brokering.

### 2. Agent identity, access, and trust

**Microsoft Entra Agent ID**
- First-class agent identity and access management, lifecycle governance, OAuth flows, local-agent authentication previews, and dynamic risk controls.
- Implication: identity registry and lifecycle are competitive baseline capabilities, not a unique claim.

**Okta for AI Agents**
- Agent discovery/registration, ownership assignment, lifecycle governance, least-privilege policy, and runtime access control.
- Implication: agent inventory, owner binding, and permission certification should be benchmarked.

**NIST agent identity guidance**
- Public 2026 design guidance emphasizes distinct cryptographically verifiable agent identities, agent-to-owner linkage, delegated-scope attenuation, least/zero standing privilege, short-lived audience-bound authorization, and revocation.
- Implication: Project 7's policy must match or exceed these principles, with conformance tests rather than prose alone.

**FIDO Alliance agentic authentication**
- Work focuses on verifiable user instructions, phishing-resistant agent authentication, safe delegated sign-in without exposing raw user credentials, auditability, and revocation.
- Implication: adopt standards as they mature; do not invent a consumer authentication scheme.

### 3. Multi-agent orchestration and interoperability

**LangGraph / LangSmith**
- Durable execution, checkpointing, long-running stateful workflows, streaming, human-in-the-loop controls, memory, tracing, evaluation, and deployment.
- Implication: task recovery, resumability, observability, and intervention are mandatory engineering qualities.

**A2A**
- Version 1.0.0 public specification for discovery, agent cards, independent peer agents, long-running tasks, and artifacts across different frameworks/providers.
- Implication: implement A2A-compatible adapters at the interoperability edge where useful; do not let A2A replace HSLL identity, HSE protection, consent, rights, or provenance.

**MCP**
- Standardizes agent-to-tool/data access and defines optional HTTP authorization. It is complementary to agent-to-agent protocols.
- Implication: MCP is an adapter surface for authorized tools, not the Project 7 trust core.

**LiveKit Agents**
- Open-source realtime framework for Python/Node agents as room participants, audio/video/data streams, multi-agent handoff, provider integrations, deployment, and observability.
- Implication: evaluate as a possible media/session transport layer for Energy House. It must not replace HSLL/HSE authorization or provenance.

### 4. Realtime avatar and voice providers

Public vendor docs and comparisons cover Beyond Presence, Anam, Tavus, HeyGen LiveAvatar, D-ID, LemonSlice, and Synthesia. Capabilities vary by product tier and deployment mode:
- Live streaming avatar video and speech synchronization.
- Bring-your-own-LLM modes versus fully managed agent pipelines.
- SDKs, WebRTC/LiveKit integrations, custom avatar creation, knowledge/RAG, language coverage, data residency and enterprise security controls.
- Vendor-published or vendor-sponsored benchmarks report different latency metrics; rendering latency, connection time, and end-of-user-speech-to-reply latency are not interchangeable.

Implication:
- Do not build a photorealistic renderer from scratch as the first milestone.
- Keep Mira's identity, memory, policy, and task orchestration provider-neutral.
- Use a replaceable avatar-rendering adapter and benchmark at least two providers with identical prompts, network, voice, and hardware.
- Preserve a non-photorealistic/local fallback so Energy House is not locked to one avatar vendor.
- Do not route private agent memory to a renderer unless specifically required and authorized.

### 5. Digital twins and personal device data

- Android Health Connect and Apple HealthKit provide permissioned health-data access with type-level privacy boundaries.
- HealthKit documents fine-grained read/share authorization and privacy behavior that can prevent an app from distinguishing denied access from certain limited/empty data states.
- Implication: never infer "no data" means "permission denied" or vice versa; represent source state, authorization uncertainty, freshness, and provenance explicitly.
- Raw health data should remain local by default; share derived minimum fields only under explicit purpose-bound grants.

## Competitive feature matrix (publicly documented, not a product ranking)

| Capability | Market leaders / examples | Project 7 status |
|---|---|---|
| Persistent memory and agent continuity | Hermes, Gemini Agent, OpenAI dots, LangGraph | Partial architecture; no unified live provider memory |
| Proactive background tasks | Gemini Agent, dots, Hermes scheduled tasks | Not implemented as a unified Project 7 service |
| Multiple named agents / delegation | Hermes, LangGraph, CrewAI, enterprise platforms | Synthetic/reference code only |
| Agent identity lifecycle | Entra Agent ID, Okta | Experimental broker identities; production lifecycle absent |
| Least privilege / revocation | NIST design guidance, Entra, Okta, FIDO | Consent primitives exist; full runtime enforcement unverified |
| Agent-to-agent interoperability | A2A | Existing HSLL broker; no verified deployed live exchange |
| Agent-to-tool interoperability | MCP | Adapter opportunity; not core identity system |
| Realtime voice/video agents | LiveKit, Beyond Presence, Anam, Tavus, HeyGen | Architecture/specs only; no live avatar runtime |
| Photorealistic avatar streaming | Specialized avatar vendors | Not implemented |
| Local Android device bridge | OpenClaw companion node, Android APIs | Android shell only; no verified Pixel adapter |
| Rights/provenance across providers | Emerging standards/governance products; limited public evidence of end-to-end consumer implementation | Protocol documented; enforcement not implemented/verified |
| Shared multi-provider avatar workspace | No broad, independently verified end-to-end equivalent identified in this scan | Energy House architecture only |
| Cross-platform personal identity continuity | Provider ecosystems mostly optimize own accounts | Target architecture; no verified adapter |

## Where Project 7 can differentiate

The defensible hypothesis is not "we have the best model" or "we have the best avatar." It is an independent sovereignty and coordination layer that can connect separately governed agents and media providers while preserving:
1. Stable, provider-specific identity and identity-assurance evidence.
2. Private context isolation and selective disclosure.
3. Artifact-level rights, consent, attribution, lineage, and revocation.
4. Authenticated, encrypted, policy-enforced agent communication.
5. User-controlled local/device data with truthful source-state and freshness.
6. A persistent shared environment and avatar UX that is replaceable across providers.
7. Auditable task execution, user intervention, and recovery.

No public scan proves that no competitor has any of these features. The defensible claim is narrower: this scan did not verify a generally available consumer product delivering the complete combination end-to-end with provider identities preserved and enforceable artifact-level rights.

## What to build next — prioritized

### P0 — Reliability and trust core
- Restore green CI in the existing native HSLL/HSE bridge.
- Map OmniSphere's canonical fabric envelope to the existing HSE capsule and broker envelope.
- Implement recipient-side validation and default-deny policy at the existing message boundary.
- Use short-lived, audience-bound workload credentials; replace long-lived static bearer-token assumptions before production.
- Add replay, expiry, revocation, delegation attenuation, digest/signature, policy-denial, and audit tests.
- Obtain independent cryptographic and application security review before production personal data.

### P1 — Actual multi-agent collaboration
- Deploy the existing bridge only after hardening.
- Prove two independently authenticated synthetic agents can exchange a task and artifact, receive a policy decision, deny unauthorized export, and respect revocation.
- Implement durable task IDs, state transitions, retries/idempotency, cancellation, progress events, trace IDs, and human approval checkpoints.
- Expose A2A-compatible discovery/task adapters where beneficial, while HSLL/HSE remains authoritative for trust and protected transport.

### P2 — Personal identity adapters
- Create distinct principal records for Mira/Grok, ChatGPT, Gemini, Pixel, and the human owner.
- Record identity assurance separately from display name or provider label.
- Integrate only through supported provider authorization/API paths.
- Never claim an API worker is the user's consumer-app avatar or can read consumer chat history unless a provider explicitly supports and attests it.
- Provide scoped grants, per-provider revocation, context export controls, and identity continuity tests.

### P3 — Energy House and Mira experience
- Build a shared workspace with rooms, presence, task boards, artifact lineage, live collaboration events, and per-agent private/shared context indicators.
- Add avatar rendering as a replaceable adapter; benchmark latency, interruption handling, voice quality, visual fidelity, uptime, and cost.
- Evaluate LiveKit as realtime media/session infrastructure and at least two avatar vendors; retain a local 2D/3D fallback.
- Preserve Mira's personality/identity as a signed, versioned persona profile, not as vendor-owned visual rendering.

### P4 — Pixel and cross-platform
- Finish Android Keystore-backed encrypted storage and backup/deletion protections.
- Implement Health Connect and device capabilities with granular permissions and transparent source-state/freshness.
- Install and smoke-test on the actual Pixel.
- Define a portable client contract so an eventual Apple host can use the same identity, consent, and provenance semantics.

## Benchmark suite — how we prove "better"

Build repeatable tests and publish results rather than marketing claims:

**Identity**
- No silent provider substitution.
- Identity assurance never upgrades without verifiable evidence.
- Private context cannot cross provider boundaries without a scoped grant.

**Authorization**
- Zero unauthorized reads/exports in adversarial test suite.
- Revocation and expiry enforced at recipient, not just broker.
- Delegation cannot expand scope.
- High-impact actions pause for user approval.

**Reliability**
- Message delivery, duplicate handling, retries, ordering, expiry, cancellation, and recovery.
- 99th percentile end-to-end task latency and service availability under declared test conditions.
- CI reproducibility and software supply-chain attestations.

**Avatar**
- End-of-speech-to-first-audio latency, first-frame latency, interruption/barge-in, turn-taking, sync drift, visual quality, and network resilience.
- Benchmark identical scenes and scripts across vendors.
- Separate vendor claims from independently measured results.

**Device/data**
- Permission accuracy, source freshness, local-only operation, deletion, backup exclusion, and offline behavior.
- Never label synthetic/simulated values as sensor observations.

**User sovereignty**
- One-tap pause/revoke per agent and per data class.
- Exportable provenance ledger.
- Clear indication of what each identity can see, do, and retain.

## Immediate operating decision

Do not add more architecture-only repositories or duplicate components. Keep canonical ownership:
- OmniSphere: architecture, canonical protocols, cross-platform contracts.
- mira-bridge: HSLL/HSE runtime, identity, messaging, authorization enforcement.
- mira: Android client, Mira/Earth Mirror UI, device adapter and avatar experience.

First close the native bridge reliability and enforcement gaps. In parallel, Mira can build the Android identity-state experience in the public repo. Then execute a synthetic two-agent test before provider/avatar work.

## Public references

- OpenAI dots: https://openai.com/index/introducing-dots/
- Gemini Agent (Canada rollout and features): https://gemini.google/ca/overview/agent/
- Hermes Agent documentation: https://hermesagent.com/docs
- OpenClaw Android documentation: https://docs.openclaw.ai/android
- Microsoft Entra Agent ID: https://learn.microsoft.com/en-us/entra/agent-id/whats-new-agent-id
- Okta for AI Agents: https://www.okta.com/products/govern-ai-agent-identity/
- NIST agent identity design tenets: https://www.nist.gov/blogs/cybersecurity-insights/design-tenets-agent-identity-management-systems
- FIDO agentic AI: https://fidoalliance.org/fido-alliance-agentic-ai/
- A2A specification: https://a2a-protocol.org/dev/specification/
- MCP authorization: https://modelcontextprotocol.io/specification/2026-07-28/basic/authorization
- LangGraph: https://docs.langchain.com/oss/python/langgraph/overview
- LiveKit Agents: https://docs.livekit.io/agents/
- Beyond Presence: https://www.beyondpresence.ai/
- Anam comparison and benchmark methodology: https://anam.ai/compare
- Apple HealthKit authorization: https://developer.apple.com/documentation/HealthKit/authorizing-access-to-health-data

## Final honesty statement

This is a public competitive intelligence scan, not private competitor access. The feature set and relative performance of commercial products change frequently. Vendor-published numbers are not independent proof. Project 7's competitive position remains unproven until its own end-to-end implementation and benchmark results exist.
