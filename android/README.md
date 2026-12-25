# Android compatibility prototype

The Android sources in this directory are a non-authoritative compatibility experiment. They are not Mira's product architecture and must not become the source of truth for identity, policy, orchestration, cryptography, memory, agent execution or updates.

Mira's authoritative platform contract is `../hsll/mira_platform_v1.hsll` and its intended runtime is native HSLL + HSE. Android integration, if retained, is limited to presentation and supported OS APIs behind explicit HSLL/HSE interfaces.

The current Compose screen is an OpenAI-compatible HTTP chat prototype. It is not a native HSLL client, does not execute HSLL/HSE, does not provide local inference, and is not a production-ready Mira application. Do not interpret a successful Android build as validation of the native platform.
