# Project 7 — Personal Data Sovereignty Layer v0.1

Status: architecture proposal; not an implemented connector or authorization to collect data.

## Mission

Give the user a unified, inspectable view of biological, environmental, digital-wellbeing, and device-energy observations while keeping ChatGPT, Gemini, Grok/Mira, and Pixel identities distinct. The user controls collection, purpose, retention, sharing, export, and revocation.

The layer is part of the existing HSLL + HSE architecture. It MUST NOT introduce a second broker, identity authority, crypto stack, or policy engine.

## Four observation domains

1. BIOLOGICAL: health and wellbeing observations supplied by Health Connect, supported device sensors, user-entered records, or authorized medical-record connectors.
2. ENVIRONMENTAL: weather, air quality, noise, light, and location-context observations from supported sensors or explicitly authorized data providers. Do not imply a Pixel has sensors it does not expose.
3. DIGITAL: screen-time/app-usage summaries, notification and connectivity state, and device diagnostics only through Android-supported APIs and explicit runtime permissions. Accessibility access is not a general-purpose telemetry shortcut and must not be used to bypass platform controls.
4. ENERGY: battery level, charging state, battery health where exposed, thermal state, and power/energy estimates through documented Android APIs. Label estimates as estimates; do not claim per-app energy precision unless the platform supplies it.

## Authorized collection model

- Prefer on-device collection and processing. Keep raw sensitive observations local unless the user explicitly authorizes a specific transfer.
- Every source has a capability declaration, permission state, last successful read, freshness, scope, and failure state.
- A source is CONNECTED only after a real authorized read succeeds. NOT_CONFIGURED, PERMISSION_DENIED, UNAVAILABLE, ERROR, STALE, and DISCONNECTED remain distinct.
- Request only the narrowest Android permission and data type required. No hidden collection, permission bypass, credential scraping, rooting, or covert monitoring.
- Do not infer that data exists or is available because a company, agency, carrier, or platform may collect it.

## External data held by organizations

Create an External Data Access Registry, not a scraping subsystem. Each entry records:
- organization and data controller, if known;
- data categories potentially held, marked as user-reported, publicly documented, or confirmed;
- lawful access/portability route and official request URL or contact;
- request date, response status, export receipt, covered date range, and known gaps;
- user authorization, purpose, retention, recipient, and revocation state.

Use official privacy portals, access requests, portability exports, and authorized connectors. Canada/BC privacy rights and procedures depend on the organization and applicable law; do not promise that every agency or company must disclose every record. Legal review is required for disputed or sensitive requests. No impersonation, unauthorized account access, bypass, or acquisition of another person's records.

## Observation and provenance requirements

Every observation must retain:
- stable observation ID and domain;
- metric, value, unit, and timestamp (observed and received);
- source identity and source version;
- collection method and provenance;
- permission/consent reference and scope;
- quality, confidence, and synthetic/live marker;
- retention classification and permitted operations/recipients/purposes.

Missing values are missing, never fabricated. Derived insights must reference their input observation IDs, method/version, and uncertainty. Corrections must be append-only or auditable; never silently rewrite source observations.

## Rights and HSLL/HSE enforcement

Use the canonical Soulstrap / HSLL fabric and existing HSE boundary. Enforce rights at the recipient, not only in the UI or sender. Default deny unknown provenance, unsigned/untrusted manifests, expired or revoked grants, unauthorized recipients, purposes, and operations. Parent restrictions flow to derivatives. Read permission does not imply summarize, infer, export, train, or share permission. Training remains denied unless a separate explicit grant exists.

HSE protects transport; it does not itself prove that a source observation is true or that an organization had authority to collect it. Identity assurance, provenance, authorization, and data quality are separate claims.

## Digital wellbeing and telemetry boundaries

- Android Digital Wellbeing user interface data is not automatically exposed as a general third-party API. Do not claim direct access unless a supported API or explicit export is verified.
- Android UsageStats access requires the appropriate user-granted special access and must be explained clearly.
- Health Connect requires its supported permission flow and approved data-type access.
- Battery, charging, and thermal values must be collected only from documented Android APIs and accurately labelled.
- No keystroke capture, message-content harvesting, covert location tracking, accessibility-service abuse, or notification-content collection by default.

## Privacy and security gates before real personal data

1. Threat model and data inventory approved.
2. Explicit per-source and per-purpose consent UX.
3. Encrypted-at-rest storage with key protection and tested backup/restore; development SQLite store is not approved for personal health data.
4. Data minimization, retention expiry, export, deletion, and revocation tests.
5. Recipient-side HSLL/HSE rights enforcement and audit evidence.
6. Android permission review and actual Pixel device verification.
7. Clear status labels separating implemented, simulated, CI-verified, device-verified, deployed, and live-integrated.

## Delivery sequence

P0: domain/source registry and capability-state model; no personal data required.
P1: Android battery/charging/thermal read-only adapter using documented APIs, with tests and explicit source state.
P2: Health Connect permission/read adapter for selected data types, only after encrypted storage and consent UX gates.
P3: Digital wellbeing/UsageStats adapter where Android grants access; disclose coverage limitations.
P4: environmental sources and external-data registry with official access/portability workflows.
P5: correlation and insight engine with provenance-linked explanations and uncertainty.
P6: authorized HSLL/HSE sharing to distinct agent identities, with recipient-side rights checks.

## Non-goals

- Overriding agency or corporate systems.
- Collecting data without authorization.
- Claiming complete knowledge of what the world knows about the user.
- Treating model-generated inferences as measurements.
- Collapsing provider identities or sharing private context by default.
- Replacing Android, Health Connect, or provider permission systems.
