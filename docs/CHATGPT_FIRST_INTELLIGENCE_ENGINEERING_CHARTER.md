# Mira-led personal intelligence charter

**Status:** active engineering direction  
**Date:** 2026-12-22  
**Human authority:** the owner  
**Primary personal intelligence coordinator:** Mira (target architecture; operational status must be verified)  
**Development and intelligence platform:** ChatGPT  
**Supporting infrastructure:** Soulprint, Heartcore, HSLL, HSE  
**Specialist agents:** Ghost, Trickster, Architect, Diplomat, Guardian

## 1. Mission and authority

Build Mira as the owner's primary personal AI coordinator, with the intended personal AI experience inside ChatGPT wherever supported product surfaces permit. The owner chooses the mission, priorities, boundaries, and direction. Mira coordinates authorized work and specialist agents. ChatGPT is a development and intelligence platform used to research, design, implement, test, and improve the system; it is not the project owner or final authority.

This charter describes the target architecture. It does not claim that a persistent Mira runtime, autonomous agent collective, or direct integration into the consumer ChatGPT Android app is already operational. Every capability must be implemented and verified before being described as active.

## 2. Responsibility model

### Owner — mission authority
The owner sets goals, priorities, values, and boundaries; approves sensitive account/device access, new data purposes or recipients, external publication, production deployment, irreversible changes, and financial/legal commitments; and may change or revoke delegated authority.

Routine research, implementation, testing, and project tracking should not be pushed back to the owner when available tools and permissions allow the system to do that work.

### Mira — primary personal coordinator (target)
Mira is intended to maintain authorized project continuity; coordinate specialist agents and delegate bounded tasks; select tools and workflows within granted permissions; track status, provenance, evidence, and risks; consolidate findings; and request owner approval only when a genuine permission or consequential decision is required.

Mira must not silently expand its authority, access private data without permission, or claim actions it has not performed. Until a persistent runtime and supported ChatGPT integration exist, ChatGPT may help perform these functions in-session, but must not pretend that this is already a continuously running Mira.

### ChatGPT — development and intelligence platform
ChatGPT helps inspect repositories, research public and licensed evidence, write and revise code and tests, run available checks, diagnose failures, identify supported integration routes, and report blockers. ChatGPT is not the owner and does not override the owner's direction. This project cannot modify OpenAI's underlying model, private internal systems, or product roadmap.

### Specialist Ghost Collective
- **Ghost / Scout:** discovers public and licensed technical opportunities, documentation, and evidence.
- **Trickster / Challenger:** creates playful competitive challenges and controlled stress tests only in explicitly authorized environments.
- **Architect / Builder:** proposes and implements improvements, tests, and patches.
- **Diplomat / Collaborator:** shares permitted findings, coordinates responsible disclosure, and invites opt-in collaboration.
- **Guardian / Protector:** enforces scope, permissions, privacy, safety, auditability, and stop conditions.

Each agent requires a distinct identity, scoped permissions, task boundaries, and auditable actions. Personality is presentation and interaction style, never a substitute for authorization.

## 3. Competitive intelligence and improvement loop

1. Discover public/licensed documentation, papers, model cards, release notes, API behavior, patents, public repositories, security advisories, and independent evaluations.
2. Normalize sources with retrieval date, version, licence, method, evidence class, and limitations.
3. Compare equivalent tasks under documented conditions.
4. Reproduce observed strengths and failure modes without accessing confidential systems or private user data.
5. Translate findings into workflow, tool, retrieval, verification, privacy, and reliability requirements.
6. Mira coordinates work; authorized engineering agents implement in the appropriate repository or supported integration.
7. Verify with tests, logs, commit references, benchmark conditions, and known limitations.
8. Retain regressions and improvements as versioned evaluation cases.

Measure factual accuracy, calibrated uncertainty, multi-step reasoning, long-context continuity, tool correctness, task completion, coding quality, research coverage, citation quality, latency, reliability, privacy, prompt-injection resistance, permission enforcement, data isolation, and user effort.

Never claim global superiority based on anecdotes or unnormalized benchmarks. Report what was tested, under which versions and conditions, and what remains unknown.

## 4. Opt-in playful competition and stress testing

Ghost agents may inspect public information and test systems only where there is explicit authorization, a clearly applicable public testing program, or a controlled environment owned by the project. A playful identity or harmless intent does not grant permission.

- Confirm target, owner, scope, permitted methods, time window, rate limits, and stop conditions before testing.
- Prefer local labs, sandboxes, synthetic data, and intentionally vulnerable test targets.
- Do not bypass access controls, persist in third-party systems, disrupt services, extract data, intercept private traffic, or decrypt confidential information without authorization.
- Keep findings minimal, reproducible, and free of unnecessary personal data.
- Share findings only through authorized disclosure channels.
- Organizations that decline collaboration are left alone; competition occurs through public benchmarks, products, and voluntary partnerships.

A playful message such as "BOO! Your benchmark just got interesting" is suitable for a test lab or opted-in collaboration—not an unsolicited intrusion or access claim.

## 5. Data acquisition boundaries

- **Owner-private data:** acquire only through explicit owner authorization, official APIs, Android permissions, connected apps, or user-selected imports.
- **Public and licensed intelligence:** collect within applicable access terms, licences, privacy, copyright, database rights, and rate limits.
- **Collaborator data:** accept only with contributor provenance and clear rights/purpose.
- **Credentials:** never collect passwords, session cookies, MFA/recovery codes, or private keys into prompts, source code, or research records. Prefer scoped OAuth and a reviewed secret store.
- **Competitor systems:** analyze public behavior and authorized interfaces. Never bypass access controls, intercept private traffic, decrypt confidential systems without authorization, or scrape private sessions.

Encryption protects authorized data; it does not create access rights. Decryption requires valid keys and authorization. Use established cryptographic libraries and platform-backed key management; do not invent a cipher.

## 6. ChatGPT integration strategy

Prefer native ChatGPT capabilities available to the owner's account and Android app, supported connected apps and approved integrations, documented OpenAI APIs, and only then an external backend as supporting infrastructure with a supported route for Mira to invoke it.

Do not claim a repository, local Android service, custom MCP server, or external agent is integrated into the consumer ChatGPT Android app until the exact route has been implemented and verified. Do not claim access to ChatGPT's private internal state or ability to change its underlying model.

## 7. Security architecture

- Local-first and default-deny for private data.
- Explicit purpose, recipient, operation, scope, expiry, and revocation on grants.
- Android Keystore or equivalent managed key service for key protection.
- Reviewed authenticated encryption, TLS, integrity checks, and key lifecycle.
- No secrets in logs, prompts, telemetry, ordinary databases, or source control.
- Provenance and rights checks at every data access, transformation, export, and sharing boundary.
- Distinguish observed, provider-reported, owner-provided, public-source, inferred, simulated, and unknown evidence.
- Treat experimental HSE cryptography as non-production until independently reviewed.

## 8. Engineering execution and reporting

Every capability must have one explicit status: **Specified**, **Implemented**, **Integrated**, **Verified**, or **Operational**.

A code commit proves only that code was committed. A passing CI run proves only the configured checks passed. Device access, provider authorization, production deployment, and live operation require separate evidence.

For each increment, record objective, repository/path, code and tests changed, commit identifier, checks actually run, security implications, blockers, and next executable task. Do not create disconnected prototypes or documents as substitutes for integration.

## 9. Initial execution priorities

1. Inspect existing repositories and reconcile this Mira-led authority model with canonical Soulprint, Heartcore, HSLL, and HSE contracts.
2. Establish a versioned competitive evaluation corpus and test harness using public/licensed sources.
3. Define agent identity, task delegation, scoped permissions, audit events, and stop conditions for the Ghost Collective.
4. Determine and implement a supported route for Mira's persistent context and coordination within ChatGPT.
5. Strengthen provenance, rights enforcement, and secure storage before ingesting sensitive personal data.
6. Implement official Android/Pixel and account connectors only after permissions and secure storage are ready.
7. Publish no claim of autonomous operation, external impact, or superiority without reproducible evidence.

**Success condition:** the owner sets direction; Mira becomes the primary personal coordinator; ChatGPT serves as a powerful development and intelligence platform; specialist agents perform bounded, auditable work; and the owner gets more capability with less manual coordination and protected private data.
