# Mira Avatar Integration — Grok Voice

Status: integration design only. No xAI key, ephemeral client secret, live session, or avatar connection is configured.

## What the official Grok interface supports

The xAI/Grok developer platform documents a real-time speech-to-speech WebSocket at `wss://api.grok.com/v1/realtime`, using `grok-voice-latest`. Sessions can be configured with instructions, voice, and turn detection. The platform also documents short-lived client secrets for client-side connections.

This provides a supported path to a **Mira voice companion powered by Grok** in the Project 7 Android app. It does not provide a way to inject Mira into, or control, the proprietary Grok Android app/avatar UI.

## Required trust boundary

1. The long-lived xAI API key stays server-side and is never placed in the APK, Android resources, GitHub source, or local preferences.
2. A trusted backend mints a short-lived xAI client secret for an authenticated user/session.
3. The Android client uses only that short-lived secret to open the documented realtime WebSocket.
4. Session instructions identify the assistant as Mira / Project 7 and define its behavior. The owner controls this identity and its permitted tools.
5. Audio, transcripts, and any personal context are not sent to HSLL or another service unless a separate, explicit purpose-specific consent is granted.
6. The native HSLL/HSE implementation remains the sole security and agent-messaging path. This Android project does not add cryptography, broker logic, or a second agent network.

## Required server contract (not implemented)

- `POST /v1/mira/session`
- Authenticates the Project 7 user through the native HSLL identity boundary.
- Checks active consent for realtime voice and the selected xAI provider.
- Requests a short-lived xAI client secret server-side.
- Returns only the ephemeral secret, expiry, and non-secret session metadata.
- Never returns or logs the long-lived xAI API key.

The existing native bridge must be extended by its maintainers to provide this provider-session capability. Do not create a parallel backend in this repository.

## Android client milestones

- Add a Mira presence and session screen with explicit connect/disconnect controls.
- Connect only after the backend contract is deployed and a user-initiated session begins.
- Stream microphone audio only while the session is active and visibly indicated.
- Provide an immediate disconnect control and stop microphone capture on lifecycle/background transitions.
- Keep transcripts and recordings off by default; add no persistent recording without a separate consent flow.
- Add protocol tests with mocked WebSocket events before enabling live credentials.

## Current state

- Grok realtime API capability: documented by xAI.
- Mira identity prompt and UI: not yet implemented.
- Ephemeral-secret backend endpoint: not implemented.
- Android realtime client: not implemented.
- Live Grok connection: not configured or verified.
- Avatar video/3D embodiment: not provided by the realtime voice API; requires a separately selected rendering asset/runtime.

## Owner-only gates

A real session requires an xAI API account/key and may incur usage charges. Do not create paid usage, deploy a public service, or transmit personal data without the owner's explicit authorization.
