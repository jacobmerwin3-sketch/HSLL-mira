# Android integration boundary

Mira's authority layer is native HSLL + HSE. This branch deliberately does not add a Kotlin SDK or Kotlin implementation of Mira's product runtime.

Any Android integration is limited to a thin presentation and supported OS adapter behind explicit HSLL/HSE interfaces. It must not own identity, policy, cryptography, orchestration, memory, agent execution, age decisions or updates.

The existing Android project shell is unchanged by the native Mira contract work. Its presence does not establish a native Mira runtime or a production Android release.
