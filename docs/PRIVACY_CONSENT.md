# Privacy and Consent Baseline

1. **Local-first:** personal observations remain on the device by default.
2. **Least privilege:** request only the Android/Health Connect permissions needed for a user-selected feature.
3. **Purpose limitation:** permission to read a metric is not permission to upload, profile, or share it.
4. **Granularity:** biological, environmental, and digital sources have separate consent scopes.
5. **Revocation:** users can disable a source; adapters stop reading after revocation.
6. **Transparency:** show provider, last successful read, permission state, and data freshness.
7. **No covert collection:** no background collection until the feature, platform restrictions, and user-visible controls are implemented.
8. **No secrets in Git:** credentials, tokens, private keys, and real personal health records are prohibited in commits and test fixtures.
9. **Data minimization:** retain only fields needed for the enabled feature; define retention and deletion before cloud sync.
10. **Synthetic data:** demo fixtures are explicitly marked and kept separate from live repositories.

## Release gate

Before enabling any Health Connect or sensor collection, verify current Android permission declarations, Google Play policy requirements, data safety disclosures, and user-facing consent flows. This repository is not a legal or compliance certification.
