# Architecture

## Current foundation

Project 7 is organized as a local-first Android application with domain contracts isolated from platform adapters. The Android app is the first executable client; HSLL/HSE transport is a future separately reviewed service boundary, not an assumed capability.

```text
Android UI (Jetpack Compose)
        |
Application / use cases
        |
Domain contracts ------------------- Versioned JSON schema
        |
Repository interfaces
   |                 |
Local storage     Platform adapters
                  |-- Health Connect (future, permission-gated)
                  |-- Android sensors (future, capability-gated)
                  |-- Environment providers (future, explicit source)
                  |-- Digital activity providers (future, explicit source)

Future boundary: HSLL/HSE authenticated message transport
(not implemented; no agent network connection is implied)
```

## Module boundaries

- **domain**: immutable observation and source-state models; no Android dependencies.
- **data**: repositories, serialization, local persistence, provenance validation.
- **platform**: Android/Health Connect adapters. Adapters must report unavailable or denied states honestly.
- **app**: navigation, dashboard, consent UI, and user-facing status.
- **integration**: future agent and external-provider adapters, disabled until independently authorized.

## Data flow

1. A provider reports its availability and authorization state.
2. An adapter obtains a reading only after the platform grants the required permission.
3. The adapter attaches source identity, timestamp, unit, quality, and provenance.
4. Domain validation rejects malformed or untraceable observations.
5. Local storage persists only data covered by active consent.
6. UI labels the source and freshness; no synthetic values are presented as live.

## Security boundaries

- Android Keystore is the intended location for device-held cryptographic keys.
- Do not export private keys or place secrets in source control.
- Network transport must use authenticated TLS and a documented message protocol.
- Future HSLL/HSE messages require identity binding, authorization, replay protection, expiry, audit events, and revocation.
- No claim of end-to-end encryption or secure agent messaging is made until implemented and independently tested.

## Failure semantics

A provider failure is data, not a zero reading. Distinguish `DISCONNECTED`, `PERMISSION_DENIED`, `UNAVAILABLE`, `ERROR`, and `STALE`. Never silently substitute cached or synthetic values for a current reading.
