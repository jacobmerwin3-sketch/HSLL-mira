# Mira native runtime seed

This directory contains the first executable HSLL runtime slice for Mira.

## Native session gate

- Source of truth: `mira_session_gate.hsll`.
- The gate is compiled and executed by the canonical HSLL private-RC Wasm compiler/VM.
- The adapter supplies four canonical boolean facts only after their respective authority checks: authenticated subject, active consent, valid scoped grant, and revocation status.
- The gate returns allow only for authenticated + consented + granted + not revoked.
- The acceptance harness exhaustively tests all 16 input combinations in folded and unfolded compilation modes.
- The Wasm module is expected to have zero imports and only the six published private-RC functions.

Run:

```sh
node runtime/tests/native-session-gate.mjs /path/to/hsll-private-rc.wasm
```

## Explicit capability boundary

This is an executable policy-kernel seed, **not a complete AI runtime**. It does not perform cryptographic verification, model inference, tokenization, string/message handling, networking, persistent memory, tool execution, multimodal processing, or HSE calls. HSE must authenticate the subject and verify consent/grants before the adapter supplies these booleans. The next compiler/runtime milestone must add typed message envelopes and bounded byte/string handling before Mira can execute real conversations. No production security claim is made by this gate alone.
