# Data Contract v1

## Observation

Every observation must include:

- stable observation identifier
- domain: biological, environmental, or digital
- metric name and value
- unit (use UCUM-compatible units where practical)
- source identifier and source type
- observed-at timestamp in UTC
- received-at timestamp in UTC
- quality/freshness metadata
- provenance and consent reference

Values are nullable at the transport boundary only when the state explicitly explains why no value exists. A missing reading is never encoded as zero.

## Source states

| State | Meaning |
|---|---|
| CONNECTED | Provider is reachable and authorized |
| DISCONNECTED | Provider is not connected |
| PERMISSION_DENIED | Required permission was not granted or was revoked |
| UNAVAILABLE | Capability or provider is not present on this device |
| ERROR | Provider attempted access and failed |
| STALE | Last known value exceeds its freshness threshold |
| NOT_CONFIGURED | No provider has been configured |

## Provenance

Record provider name, provider version when available, acquisition method, timestamp, and whether a value is synthetic. Synthetic/demo observations must be visibly labeled and must never be mixed into live feeds without a clear UI distinction.

## Consent

Consent is scoped by data domain, metric, purpose, destination, and retention. Revocation blocks future collection and sharing. Deletion behavior for already stored data must be documented before remote sync is enabled.
