# Pixel + Health Connect integration — first implementation slice

Status: implementation branch; CI and physical-device verification pending.

## Purpose

Connect the Soulprint Android app to the user's own Health Connect records without treating a records database as a live sensor stream.

## Included in this slice

- Android 17 compile SDK (API 37.0) using AGP 9.1.1, Gradle 9.3.1, and built-in Kotlin.
- Target SDK remains API 36 while Android 17 target-behavior migration is tested. Raising compileSdk does not by itself opt into API 37 runtime behavior.
- Health Connect client 1.1.0.
- Read-only heart-rate permission, requested only after the user presses Connect.
- Permission re-check before every read, explicit provider availability state, a bounded 24-hour default window, and full page-token traversal.
- Each sample retains its Health Connect timestamp and source app.
- The user can explicitly include the currently loaded sample set in an on-device Gemini Nano analysis by pressing the analysis button.
- No Health Connect history permission, background-read permission, write permission, cloud upload, or persistent raw health-data storage.

## Four-domain mapping

- BIOLOGICAL: Health Connect heart-rate records; direct Pixel sensor observations remain a separate source.
- ENVIRONMENTAL: only hardware sensors actually reported by Android; absent sensors remain unavailable.
- DIGITAL: limited foreground device metadata and sensor diagnostics, not unrestricted app surveillance.
- ENERGY: device battery telemetry. This is device power, not a measurement of a person's metaphysical or biological energy.

## Data and AI boundaries

Gemini Nano is accessed through Android AICore using the existing ML Kit Prompt API. It is distinct from the consumer Gemini app/account. The app supplies only the current foreground snapshot when the user explicitly requests analysis. Do not send raw readings to a cloud model by default.

The current ObservationStore is a development store and explicitly prohibits personal health persistence until encrypted-at-rest storage and key lifecycle are implemented and reviewed. This integration therefore keeps Health Connect samples in memory only. NativeHseVault's existing local capsule primitive is not, by itself, a complete encrypted database or remote key-establishment system.

## Acceptance gates

1. CI builds and unit tests pass on the integration branch.
2. Android emulator tests pass where supported.
3. On the actual Pixel 10 Pro: Health Connect availability, user permission prompt, permission revocation, empty result, multi-page result, source attribution, timestamps, and Gemini Nano availability are exercised.
4. No personal health data is persisted or transmitted in this slice.
5. Add more data types only as separate, purpose-specific permissions with a visible feature and tests.

## Android 17 upgrade policy

Compile against API 37.0 using the explicit minor API level in Gradle. Keep targetSdk at 36 until Android 17 behavior changes are reviewed and the app passes device testing. Then raise targetSdk to 37 in a separate reviewed change. Do not flash or change the phone's operating system from this repository; app compatibility work does not install an OTA on the user's device.
