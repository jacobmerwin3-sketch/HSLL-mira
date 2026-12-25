# Pinned HSLL private-RC test artifact

- Source repository: `jacobmerwin3-sketch/HSLL-OmniSphere`
- Source path: `compiler/tests/hsll-private-rc.wasm`
- Source ref at import: `feat/hsll-compiler-acceptance-integration`
- Git blob SHA (source and vendored copy): `b59f0943441926bcd1b5e3beb12d704b679ed300`
- Expected byte length per canonical compiler README: 4,995 bytes.
- Purpose: reproducible conformance execution for Mira's HSLL runtime programs in CI.

This is a pinned test dependency, not a fork of the compiler and not a production inference engine. The canonical source remains HSLL-OmniSphere. Update this artifact only from a reviewed canonical compiler release and record its source blob SHA. The module is expected to expose the private-RC six-function interface, have zero imports, and use fixed one-page private memory; the tests assert the exposed interface and import boundary.

The artifact alone does not implement cryptography, networking, text inference, memory, or a production Mira service.
