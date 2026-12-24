# Pixel → Heartcore integration

## Scope of this milestone

- Adds a read-only Android Health Connect adapter.
- Requests only heart rate, steps, sleep sessions, and exercise sessions.
- Reads a bounded seven-day window after the user grants those permissions.
- Reports record counts and summary totals to the local app UI.
- Does not write to Health Connect, access camera/microphone/location, run a background collector, or transmit health records.
- Does not replace or modify Google Pixel AI / Gemini.

## Security and data-flow boundary

Health Connect records remain on-device in this milestone. The app must not send them to an HSLL endpoint until an HSE-authenticated transport, explicit destination, retention policy, and per-domain sharing control have been implemented and reviewed.

Each future HSLL observation must carry source identity, observed timestamp, received timestamp, permission/consent reference, and a non-synthetic provenance marker. Missing permissions produce a permission-required state, never synthetic or inferred measurements.

## Android requirements

The Health Connect 1.1.0 stable SDK requires compileSdk 36 and Android Gradle Plugin 8.9.1 or later. The app declares read-only permissions for the four requested record types. Users grant or revoke access in the Android Health Connect permission UI.

## Not yet verified

- Build and CI results for this change.
- Installation or runtime behavior on the user's Pixel 10 Pro.
- Which records actually exist in the user's Health Connect store.
- HSE broker deployment or Gemini/Mira agent-to-agent exchange.

## Next gate

Only after CI passes should the debug APK be offered for user-initiated installation. On first launch, the user reviews the four Health Connect permissions. No permission is granted by the build itself.
