# HSLL Hybrid Edge/Cloud Architecture

## Binding deployment model

HSLL uses a hybrid model: a small, visible, permission-controlled Android sensing client captures explicitly enabled observations; cloud services provide identity, HSE security, storage, Soulprint analysis, orchestration, and Mira experience. The user's explicit hybrid decision supersedes the earlier strict cloud-only sensing restriction.

No stealth capture, permission bypass, private Android API, unrestricted device control, hidden always-on microphone/camera, or access to other apps' private data is permitted.

See [the full hybrid sensing architecture](HSLL_HYBRID_SENSING_ARCHITECTURE.md), [API contract](HSLL_API_OPENAPI.yaml), and [security/deployment plan](HSLL_SECURITY_AND_DEPLOYMENT.md).

## Topology

    Pixel / enrolled devices
      |-- CameraX foreground pulse research
      |-- Opt-in microphone sessions
      |-- Motion / light / supported sensors
      |-- Health Connect read-only, granular permissions
      |-- Supported device-state signals
            |
            | TLS + short-lived device-bound credentials
            v
    HSLL API Gateway -> Identity + Consent -> HSE validation
            |                                |
            +-> encrypted observation store <-+
                             |
                      Soulprint services
                             |
                    Mira / authorized AI connectors

## Responsibilities

- **Device client:** permissions, explicit consent, sensing sessions, quality checks, feature extraction, encrypted queue, user controls.
- **API gateway:** authentication, schema validation, rate limits, idempotency, request limits.
- **HSE:** signature, tenant binding, grant/purpose, expiry, replay defense, destination policy, audit.
- **Soulprint:** provenance, evidence classes, personal baselines, longitudinal feature analysis, owner-controlled context.
- **Mira/connectors:** minimum-necessary, expiring context packages for individually authorized AI destinations.

## Failure semantics

A provider or sensor failure is not zero. Distinguish DISCONNECTED, PERMISSION_DENIED, UNAVAILABLE, UNAVAILABLE_ON_DEVICE, STALE, ERROR, REVOKED, and ACTIVE_SESSION. Do not present synthetic or inferred data as measured. No clinical diagnosis or accuracy claim is implied by experimental camera pulse estimation.
