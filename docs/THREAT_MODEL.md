# Initial Threat Model

## Assets
- Personal observations and derived summaries
- Consent and revocation records
- Device-held keys and session credentials
- Agent identity and message integrity (future HSLL/HSE boundary)

## Threats
- Unauthorized local or remote access
- Overbroad permission requests
- Stale readings presented as current
- Spoofed provider data or forged agent messages
- Replay, downgrade, and impersonation attacks
- Accidental secret or personal-data commits
- Confusing synthetic data with real sensor data

## Initial mitigations
- Explicit source state and provenance on every observation
- Least-privilege permissions and per-domain consent
- Local-first storage and no default network upload
- Platform-backed key storage; vetted crypto libraries only
- Message expiry, nonces, identity verification, and revocation required before agent transport
- Secret scanning and test fixtures containing synthetic values only

## Open risks
This is an initial design checklist, not a completed security assessment. Storage encryption, backup behavior, app hardening, dependency review, network protocol, and independent penetration testing remain release gates.
