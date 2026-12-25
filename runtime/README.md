# Mira native runtime seed

This directory contains executable HSLL control-plane programs and conformance drivers for the first bounded Mira runtime slice.

## Build target and verified CI

The tests use the pinned canonical HSLL private-RC Wasm artifact at `runtime/vendor/hsll-private-rc.wasm`. Its source blob SHA and upstream location are recorded in [vendor provenance](vendor/README.md). The module has six functions, zero host imports, fixed one-page private memory, and sequential source ingestion.

Run from the Mira repository root:

```sh
node runtime/tests/native-session-gate.mjs runtime/vendor/hsll-private-rc.wasm
node runtime/tests/mira-runtime-core.mjs runtime/vendor/hsll-private-rc.wasm
```

GitHub Actions run `51854512502` passed both tests on commit `024fd170146e0cde22be97810c5695b6ee85145e`:
- `MIRA_NATIVE_SESSION_GATE 32 PASS`
- `MIRA_RUNTIME_CORE_ASSERTIONS 102 PASS`

The tests execute both folded and unfolded compiler paths. These are local Wasm conformance tests, not production or device tests.

## Executable control-plane capabilities

- **Session lifecycle:** new, active, closed, and revoked transitions. The HSLL gate composes authenticated identity, active consent, scoped grant, and non-revocation facts. State/event classification is currently supplied as canonical flags by the adapter.
- **Inference routing policy:** local-first/cloud-fallback selection, subject to a policy permission flag. This chooses a route; it does not execute a model.
- **Context budgeting:** caps requested context by policy budget and available capacity; consent and grant gates can reduce output to zero.
- **Tool gate:** independent enablement, grant, and consent checks before dispatch.

The HSLL subset currently supports bounded scalar expressions, local slots, arithmetic, comparisons, and conditional selection. The host-side JavaScript files are test harnesses only; they are not Mira's policy authority or product runtime.

## Trust boundary and honest completion status

The host adapter must validate and canonicalize scalar inputs before source substitution. HSE must produce authenticated identity, grant, consent, revocation, protected-storage, and provenance facts. The policy kernel does not perform cryptography or authenticate its caller. Its no-import Wasm interface cannot perform networking, device I/O, file access, or model inference.

**Mira is not yet a complete conversational AI runtime.** Still required: typed text/byte message envelopes in the HSLL language, tokenizer, prompt/context serialization, actual model execution and streaming, persistent HSE-protected memory, sandboxed tool host, multimodal codecs, network transport, production HSE bindings, and a deployable service. The next compiler milestone is bounded byte/string and structured-record support. Only then can a real conversation request flow through Mira without delegating policy authority to an external adapter.

No production security, age-verification, model, cloud-service, APK, or Pixel deployment claim is made by these files.
