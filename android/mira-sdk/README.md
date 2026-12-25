# Kotlin SDK compatibility prototype — non-authoritative

This module is retained as research and contract-test material only. It is not the Mira product runtime and must not own identity, policy, cryptography, orchestration, memory, tool execution, or updates.

The authoritative platform contract is `../../hsll/mira_platform_v1.hsll`. HSLL owns platform orchestration and lifecycle. HSE owns cryptographic enforcement, protected state, grant verification, revocation and receipts.

The current Kotlin module provides a provider-neutral request/response interface and a fail-closed authorization test seam. Its age evidence enum is not cryptographic proof; its grant verifier interface is not a production HSE verifier; it contains no model weights or local inference engine.

Do not ship this module as Mira's authority layer. Any future Android code must remain a thin presentation/OS adapter behind a stable native HSLL/HSE interface.
