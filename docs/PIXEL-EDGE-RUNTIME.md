# Pixel Edge Runtime — Implementation Status

**Branch:** `feature/pixel-sovereign-edge-runtime`  
**Status:** first native runtime increment; not installed or device-validated.

## Extended existing application

This work extends the existing `android/` Jetpack Compose application and preserves its existing Earth Mirror UI, source registry, and agent-principal registry. It does not create a parallel Android project.

### Implemented in this increment

- `PixelCapabilitySnapshot` discovers manufacturer/model, Android release/API level, security patch, StrongBox feature availability, available storage, device RAM, and whether the initialized queue AES key is reported as hardware-backed by Android Keystore.
- `EdgeCrypto` creates an AES-256 key in Android Keystore and uses AES/GCM/NoPadding with a fresh platform-generated 96-bit IV and job-ID additional authenticated data.
- `EdgeCrypto` also creates a device-local P-256 ECDSA key for future device receipts. This key is distinct from the owner's Ed25519 manifest-signing key; the owner key is not generated, exported, or replaced here.
- `EdgeTaskStore` persists encrypted task payloads in SQLite with WAL enabled, unique job IDs and nonces, expiry, bounded payload size, and recovery of interrupted RUNNING tasks to QUEUED after process recreation.
- `EdgeRuntimePanel` initializes the local queue and displays the capability and queue state in the existing Compose dashboard.

### Explicitly not implemented

- No body, biometric, Health Connect, camera, or microphone data is read.
- No background sensor service or always-on daemon is started.
- No FCM enrollment, broker endpoint, TLS client identity, or cloud relay is configured.
- No remote task signature verification or owner Ed25519 manifest verification is implemented in this increment.
- The local queue does not yet execute jobs; it provides durable encrypted storage and claim/finish primitives.
- No production key backup/recovery, rotation UI, migration, secure deletion, or independent security review is complete.
- No APK has been installed on the Pixel and no real-device validation is claimed.

## Security details and compatibility

The queue uses Android Keystore for AES-256-GCM key custody. The dashboard checks whether the key reports hardware-backed storage after queue initialization. StrongBox is reported as a device feature, not assumed to be available for every algorithm/key operation.

The device receipt key is P-256 ECDSA because Android Keystore does not guarantee Ed25519 support across supported devices. The broader HSLL owner-manifest Ed25519 key requirement remains separate and unresolved in the Android protocol adapter. Do not treat the ECDSA device receipt key as satisfying the Ed25519 owner-signature contract.

The queue stores ciphertext, nonce, job ID, expiry, state, and creation time. Job ID is authenticated as AES-GCM AAD. Payloads are limited to 256 KiB. Queue rows are local app-private data; Android backup is disabled in the existing manifest.

## Validation required next

1. Run the repository Android CI on this branch and fix compiler/test failures.
2. Install the generated debug APK on the owner Pixel and capture the actual capability snapshot.
3. Verify Android Keystore security level and StrongBox behavior on-device; do not infer it from the model name.
4. Add instrumentation tests for AES-GCM tamper rejection, duplicate job IDs, nonce uniqueness, expiry, process-death recovery, and queue state transitions.
5. Complete reviewed owner Ed25519 signature verification and signed task schema before accepting any remote task.
6. Add per-signal consent and revocation UI before implementing any sensor adapter.
7. Add FCM/WorkManager sync only after device enrollment and relay authentication are implemented. Use WorkManager for deferrable sync; do not claim continuous execution or bypass Android's foreground/background restrictions.

## Operating boundary

This is a local development runtime on the Pixel. The phone is not a guaranteed 24/7 public server. It may process and queue work while available, recover work after restart, and later connect to authorized peers through an authenticated protocol. An optional opaque relay may help with network reachability, but it must not become the owner identity root or an unencrypted data store.
