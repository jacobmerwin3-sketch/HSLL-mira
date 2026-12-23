# Pixel 10 Pro Health Connect integration — v0.1

## Purpose

Add a read-only, consent-gated Health Connect adapter to the Soulprint Android client. The Pixel 10 Pro remains the primary device and local authority.

## What this enables

When the owner has granted the matching Health Connect permissions and a compatible source has written records, the app can read:
- heart-rate samples;
- step totals;
- sleep-session windows;
- total-calorie records.

The adapter preserves timestamps and units and refuses reads when permission is absent. Health Connect does not create measurements by itself; it only exposes records supplied by compatible apps/devices or entered by the owner.

## Important Pixel-only limitation

The Pixel 10 Pro does not expose a dedicated continuous heart-rate sensor. A phone-only setup therefore cannot provide continuous live pulse. A future camera PPG feature could attempt short fingertip spot-checks while the app is open, with quality checks and a clear non-medical label. It must not claim continuous monitoring or write estimated readings into Health Connect as if they were measured by a certified sensor.

## Privacy

- Read-only permissions only; no write permissions are declared.
- No health records are uploaded or sent to the HSLL network by this adapter.
- Permission grant, data source, timestamps, freshness, and missing-data state must remain visible.
- A future sync to any cloud/avatar renderer requires a separate explicit opt-in and a documented data-classification policy.
- Health Connect permission UI must be launched by the app; the adapter does not bypass Android consent.

## Current implementation boundary

This change adds the SDK, granular manifest declarations, and a typed read adapter. It does not yet add the in-app permission screen, camera PPG, live sensor streaming, cloud sync, or avatar rendering. CI and Pixel installation must be verified before calling it device-ready.
