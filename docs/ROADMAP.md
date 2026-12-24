# HSLL Cloud-Only Pixel/Soulprint Roadmap

## Binding deployment constraint

HSLL remains **strict cloud-only on the Pixel**: no HSLL APK, sideload, local daemon, background sensor process, local camera/microphone capture, accessibility service, notification listener, VPN, private Android API, or permission bypass.

The Pixel is a source device, not an HSLL runtime. HSLL may receive data only through a supported provider cloud API or a user-selected cloud export, after explicit, purpose-bound, revocable authorization. If a signal exists only inside a device sensor or local Android database, mark it `UNAVAILABLE_UNDER_CLOUD_ONLY`; do not simulate, infer, or imply a live feed.

## M0 — Cloud contract and security foundation
- [x] Observation/source-state contract
- [x] Privacy and consent baseline
- [x] Threat model and repository boundary
- [ ] Versioned provider-ingestion API contract
- [ ] OAuth/OIDC identity and consent binding design
- [ ] Tenant isolation, audit events, expiry, revocation, replay defense
- [ ] Contract tests for unavailable, denied, stale, and revoked sources

## M1 — Authorized cloud ingestion
- Provider registry with explicit capability declarations
- OAuth authorization-code flow with PKCE where supported
- Least-privilege scopes and per-source/per-purpose consent
- Signed ingestion envelopes with source, observed time, retrieval time, units, evidence class, freshness, and provenance
- Idempotency keys, replay protection, rate limits, and audit trail
- No credentials or private keys committed to source control

## M2 — Pixel-compatible provider sources
- Discover only provider APIs that expose the requested data in the cloud
- Support user-selected exports from services that provide a documented export mechanism
- Verify actual provider response and source provenance before showing a connected state
- Health Connect is device-local; it is not a cloud endpoint that HSLL can query directly under this deployment constraint
- Pixel camera/flash rPPG and ambient microphone sensing are unavailable without an authorized on-device capture client; do not claim these are active
- If a supported provider does not expose a requested metric, show `UNAVAILABLE` with the reason

## M3 — Soulprint and Heartcore
- Map validated provider observations into Soulprint with clear measured/reported/inferred distinctions
- Keep raw provider payloads compartmentalized and minimize retention
- Apply consent before every read, transformation, model context, and onward disclosure
- Owner-controlled export, deletion, expiry, and revocation

## M4 — HSE and agent coordination
- Implement authenticated service identities and signed messages
- Enforce purpose, destination, expiry, replay defense, audit, and revocation
- Keep ChatGPT, Gemini, and other providers as distinct principals
- Use only documented provider interfaces; no private Gemini app access or device takeover
- Run threat-model and isolation tests before enabling any external agent route

## M5 — Mira / Energy House experience
- Cloud-hosted personal AI experience and user-controlled settings
- Visualize only validated observations with source and freshness labels
- Keep unknown/unavailable data visibly unknown
- No claim of continuous sensing without a real, authorized source

## Definition of done
A milestone is complete only when code exists, automated tests pass, provider authorization is exercised with a real test account, and source provenance is verified. A successful cloud build does not prove Pixel sensor access. No live Pixel feed, provider connection, or production deployment is claimed until independently verified.
