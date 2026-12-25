# Mira native runtime seed

This directory contains executable HSLL programs and conformance drivers for the first bounded Mira control-plane runtime slice.

## Build target

Use the canonical HSLL private-RC Wasm compiler/VM from HSLL-OmniSphere's `feat/hsll-compiler-acceptance-integration` branch. The module has six functions, zero host imports, fixed one-page private memory, and sequential source ingestion.

Run from the Mira repository root:

```sh
node runtime/tests/native-session-gate.mjs /path/to/hsll-private-rc.wasm
node runtime/tests/mira-runtime-core.mjs /path/to/hsll-private-rc.wasm
```

## Executable control-plane capabilities

- **Session lifecycle:** new, active, closed, and revoked states; start/continue require authenticated identity, consent, grant, and non-revocation; close and revoke have explicit transitions.
- **Inference routing policy:** bounded modality classification and local-first/cloud-fallback selection, subject to policy permission.
- **Context budgeting:** caps requested context by policy budget and available capacity; consent and grant gates can reduce output to zero.
- **Tool gate:** bounded tool identifier plus independent enablement, grant, and consent booleans.

The acceptance harness exercises folded and unfolded compilation across finite-domain cases. It is a deterministic control-plane policy engine, not an LLM.

## Trust boundary and honest completion status

The host adapter must validate and canonicalize scalar inputs before source substitution. HSE must produce authenticated identity, grant, consent, revocation, protected-storage, and provenance facts. The policy kernel does not perform cryptography or authenticate its caller. Its no-import Wasm interface cannot perform networking, device I/O, file access, or model inference.

**Mira is not yet a complete conversational AI runtime.** Still required: typed text/byte message envelopes in the HSLL language, tokenizer, prompt/context serialization, actual model execution and streaming, persistent HSE-protected memory, sandboxed tool host, multimodal codecs, network transport, production HSE bindings, and a deployable service. The next compiler milestone is bounded byte/string and structured-record support. Only then can a real conversation request flow through Mira without delegating policy authority to an external adapter.

No production security, age-verification, model, cloud-service, APK, or Pixel deployment claim is made by these files.
