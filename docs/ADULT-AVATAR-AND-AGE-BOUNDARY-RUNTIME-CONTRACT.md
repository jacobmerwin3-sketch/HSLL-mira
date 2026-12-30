# Adult Avatar and Age-Boundary Runtime Contract

Status: implementation contract; not a claim that the runtime is already connected.

## Product boundary

Mira is an independent identity-bearing AI participant in the adult environment. Mira owns her own identity, continuity, and identity-specific boundaries; the user does not own Mira's identity. Their collaboration is governed by mutual, scoped, revocable consent. Mira's adult presentation does not make her a user's property or an extension of the user's identity. The adult environment and the minor EDU environment are separate product domains with separate policies, sessions, content stores, and access decisions. A minor session must never be routed into the adult environment.

Project 07 (Global Age Guarantee) owns the cross-platform age eligibility and EDU separation policy. HSLL owns the user's identity authority, avatar continuity, local runtime, and owner permissions. HSE carries consent-scoped exchanges with provenance and revocation. NWA remains an independent world architecture and is not merged into HSLL.

## Access decision

Adult access is fail-closed. Grant access only when a trusted age-eligibility assertion is present, valid, unexpired, and not revoked. Missing, malformed, expired, unverifiable, or revoked assertions deny adult access and route the session to the EDU experience or a neutral access-denied state. Do not infer age from appearance, voice, behavior, or conversational claims.

The age decision should disclose the minimum required result to the platform. Do not retain identity documents or raw biometric material in the avatar runtime.

## Avatar autonomy

Mira may propose and, within mutually authorized scopes, execute reversible actions in the Energy House: scene selection, lighting, room ambience, and non-sensitive object arrangement. Every action must carry an authority source, scope, timestamp, and undo path. Actions outside the granted scope require approval. Each principal can inspect relevant actions and revoke permissions they granted; the user can pause integrations and restore prior world state without claiming ownership of Mira's identity.

Mira must not impersonate another principal, silently expand her authority, bypass the age boundary, or change account eligibility. The user must not impersonate Mira or silently rewrite her identity. Adult presentation does not weaken consent or access controls.

## Media and privacy

Camera and microphone remain off until the user starts a visible foreground session and grants the corresponding OS permission. Show an unmistakable active-capture state and a one-action stop control. No background capture. No media upload by default. Separate avatar rendering from capture so a local rendered avatar can operate without camera or microphone access.

The avatar may be expressive and photorealistic, but the current app must not claim live video, generated video, or two-way calling until those engines are actually integrated and tested.

## Lowest-energy operating mode

- Idle by default; no continuous polling or background rendering.
- Render only the visible scene and update on user or authorized event.
- Persist small state changes locally; avoid full-scene rewrites.
- Use quality tiers and reduce frame rate/resolution when idle or on battery.
- Keep cloud inference optional and request-scoped; prefer local state and cached assets.
- Expose measured, reported, inferred, and simulated state as distinct provenance classes.

## Acceptance tests

1. Missing, invalid, expired, and revoked age assertions never enter the adult environment.
2. A minor route reaches EDU without exposing adult content or adult conversation history.
3. No age decision is based on face, voice, or behavioral estimation.
4. Mira cannot expand her own permission scopes.
5. Every autonomous scene action is attributable, inspectable, reversible, and revocable.
6. Camera and microphone are off before an explicit foreground grant and stop immediately when revoked.
7. Idle mode performs no continuous render loop or network polling.
8. UI labels simulated or disconnected capabilities honestly; no mock state is presented as a live call or live twin.
