# Bio-Envio Data Flow Contract

Status: design contract; no live device collection or external transfer is enabled by this document.

## Flow

`Pixel sensors/providers -> source adapter -> observation validation -> local owner-controlled store -> HSLL/HSE policy gate -> explicitly approved destination`

The first implementation remains local-first. Cloud, Mira, Gemini, ChatGPT, and other agents are destinations only when the owner creates a purpose-bound grant for that destination. No agent-to-agent relay is implied by connectivity alone.

## Canonical observation envelope

Every observation must preserve:

- stable observation ID
- canonical domain: BIOLOGICAL, ENVIRONMENTAL, DIGITAL, or ENERGY
- metric and unit
- source ID and provider/version where available
- observed-at and received-at timestamps
- source state
- provenance method
- evidence class: observed, provider-reported, user-reported, inferred, or unknown
- synthetic/demo marker
- consent/grant reference when collection or disclosure requires it
- quality/confidence only when the provider or derivation method can justify it

Measured values and derived estimates must never be conflated. Derived values must identify their input observation IDs and derivation method. Unknown confidence remains unknown; it is not converted to a numeric score.

## Routing rules

1. Collect only through a platform-supported provider or sensor API and only after the required runtime permission or provider grant.
2. Keep raw observations on the device by default.
3. A destination receives only the categories and fields named in an active, purpose-bound owner grant.
4. Missing, expired, revoked, or mismatched grants deny disclosure.
5. A source that is unavailable, denied, stale, or not configured cannot produce a fresh live value.
6. Network connectivity is not consent to inspect traffic or disclose personal observations.
7. Health and location records receive the strictest category-level controls; do not export them by default.
8. Revocation blocks future reads/disclosures under that grant. Deletion and retention behavior must be explicit and auditable.
9. The flow ledger stores decision metadata only; never raw personal values, credentials, or health details.
10. Synthetic/demo observations remain visibly marked and are excluded from live-data claims.

## First safe delivery sequence

- Discover battery and storage capabilities locally without uploading values.
- Add explicit owner-visible permission state for motion, environment, Health Connect, and location.
- Validate observation envelopes and provenance before persistence.
- Keep personal health persistence disabled until encryption-at-rest, key lifecycle, migration, and deletion behavior are implemented and reviewed.
- Add a destination preview showing exact categories/fields and purpose before any export.
- Add a local-only test destination first; external agent relays remain disabled until grant, revocation, and audit tests pass.

## Current implementation boundary

The seven-domain source registry is a capability inventory, not a live feed. The existing observation model, development store, and metadata-only flow ledger are foundations. This contract does not claim that Pixel readings are currently being collected, synchronized, or shared.
