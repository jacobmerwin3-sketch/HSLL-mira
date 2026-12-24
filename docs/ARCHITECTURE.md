# HSLL Cloud-Only Architecture

## Binding deployment model

HSLL is a cloud service. **No HSLL software is installed or run on the Pixel.** The Pixel remains the user's device and may provide data only through supported provider cloud APIs or user-selected cloud exports that the user explicitly authorizes.

This architecture does not use an APK, sideload, local daemon, background sensor process, local camera/microphone capture, accessibility service, notification listener, VPN, private Android API, or permission bypass.

A device-local signal is not automatically a cloud source. Health Connect stores health data on-device; it does not provide HSLL with a general remote cloud endpoint. Pixel camera/flash rPPG and ambient audio capture require an on-device capture component and therefore are outside the current strict cloud-only deployment. Report those capabilities as unavailable rather than implying access.

## Service topology

```text
Pixel / Google / other provider
        |
        | documented cloud API or user-selected export
        | explicit OAuth / purpose-bound consent
        v
HSLL API Gateway
        |
        v
Identity + Consent + Tenant Policy
        |
        v
HSE Ingestion Validation
        |
        +--> Provenance / Source Registry
        |
        +--> Encrypted Observation Store
        |
        +--> Audit + Revocation Ledger
        |
        v
Soulprint Context Service
        |
        v
Mira / authorized AI connectors
```

No direct connection to Pixel sensors, Android private interfaces, or Gemini app internals is implied.

## Service boundaries

- **API Gateway:** TLS termination, request validation, rate limits, idempotency, abuse controls.
- **Identity:** authenticate users and provider grants; derive tenant identity from verified credentials, never request bodies.
- **Consent Policy:** check subject, source, metric, purpose, destination, expiry, and revocation for every operation.
- **Provider Adapters:** call only documented cloud APIs or ingest user-selected exports; expose capability and freshness metadata.
- **HSE:** validate signatures, authorization, schema, replay windows, tenant binding, and destination policy before persistence or disclosure.
- **Observation Store:** encrypted, retention-limited records with immutable provenance references.
- **Soulprint:** distinguish measured, provider-reported, inferred, simulated, and unknown values.
- **Mira / AI Connectors:** receive only the minimum authorized context; providers remain distinct principals.

## Observation contract

Every observation must carry:
- source provider and source account identifier (pseudonymous where possible)
- metric name and unit
- observed timestamp and retrieval timestamp
- evidence class: measured, reported, inferred, simulated, or unknown
- freshness and quality/confidence metadata when supplied by the source
- provenance reference and transformation history
- consent/grant reference and intended purpose

A missing provider response is not zero. Distinguish `DISCONNECTED`, `PERMISSION_DENIED`, `UNAVAILABLE`, `UNAVAILABLE_UNDER_CLOUD_ONLY`, `ERROR`, `REVOKED`, and `STALE`.

## Security requirements

- TLS in transit; envelope encryption at rest with HSE-managed key custody
- Short-lived OAuth tokens stored in a secrets manager, never source control
- PKCE for supported authorization-code flows
- Tenant isolation enforced server-side
- Signed, expiring ingestion envelopes and replay protection
- Purpose-bound, least-privilege, revocable grants
- Audit events for reads, transformations, exports, and onward disclosures
- Data minimization, retention limits, and owner-controlled deletion/export
- Project 7 receives only a minimal age-eligibility proof explicitly authorized by the person, never raw identity or full Soulprint data

## Deployment status

This document specifies target architecture, not a deployed system. No production API, live provider authorization, encrypted production store, remote agent transport, or Pixel sensor feed is claimed until code, tests, and live verification exist.
