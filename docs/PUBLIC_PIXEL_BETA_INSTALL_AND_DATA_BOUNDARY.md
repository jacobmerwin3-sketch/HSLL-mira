# Project 7 Earth Mirror — public Pixel beta

## Install

A public beta is published only after the Android CI workflow passes and a maintainer creates a tag named `pixel-beta-vX.Y.Z`.

1. Open the repository's **Releases** page.
2. Choose the newest **Project 7 Pixel Beta** prerelease.
3. Download `Project7-Earth-Mirror-beta.apk` and `SHA256SUMS.txt`.
4. Verify the APK checksum before installing.
5. On your Pixel, open the APK and approve installation from that source if Android asks.
6. Open the app and grant only the sensor and Health Connect permissions you want to use.

The beta APK is a debug-signed test build, not a Play Store production release. Do not install APKs from unofficial mirrors.

## What the beta does

- Reads supported heart-rate, steps, sleep and energy records through Health Connect after explicit permission.
- Offers a user-started experimental camera pulse estimate.
- Keeps camera frames in memory; it does not save or upload them.
- Labels derived "digital energy" values as estimates rather than a physical energy measurement.

## What it does not do

- It does not secretly access Pixel, Google, Gemini or other apps' private data.
- It does not run continuous camera monitoring.
- It does not send health data to a global server or model API.
- It does not claim medical-grade pulse, diagnosis or treatment.

## Global infrastructure boundary

GitHub Actions builds the APK and GitHub Releases distributes tagged beta packages. That is the current globally reachable distribution path.

The HSLL/HSE regional server fabric remains a deployment blueprint until provider accounts, credits, regional locations, key custody, operational monitoring and an approved privacy/security review are in place. No cloud provider has been provisioned by this repository, and no personal health stream is routed to a server.

## Test report required before widening the beta

- CI unit tests and APK assembly pass.
- Install and launch on a physical Pixel 10 Pro.
- Verify Health Connect permissions and empty/no-data states.
- Compare camera pulse estimates against a reference pulse monitor under documented conditions.
- Verify permission revocation, app data deletion and network silence for health payloads.
- Complete a security and privacy review before any server sync is enabled.
