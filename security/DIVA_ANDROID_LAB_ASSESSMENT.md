# DIVA Android Lab — HSLL/HSE Security Assessment

**Status:** source-level reconnaissance complete; runtime exploitation not performed.  
**Target:** Payatu DIVA Android, package `jakhar.aseem.diva`.  
**Authorization boundary:** DIVA is intentionally vulnerable training software. Runtime testing must occur only in an isolated emulator or disposable lab device. Do not install it on a primary phone.

## 1. Confirmed source-level findings

| ID | Finding | Evidence | Risk | HSLL/HSE control to prove |
|---|---|---|---|---|
| DIVA-01 | Hardcoded authentication secret | `HardcodeActivity.access()` compares user input to the literal `vendorsecretkey`. | Reverse engineering reveals the credential; no server-side identity proof. | No embedded secrets. Authenticate principals with provisioned keys and scoped grants. |
| DIVA-02 | Plaintext credential persistence | `InsecureDataStorage1Activity.saveCredentials()` writes username and password to default SharedPreferences. | App-private storage is not encryption; backup/root/debug paths can expose secrets. | Encrypt sensitive records with non-exportable Android Keystore keys; never persist raw credentials. |
| DIVA-03 | Exported provider | Manifest sets `NotesProvider` to `android:exported="true"`. | Other installed apps may reach provider operations unless each operation enforces authorization. | Deny by default; authenticate caller and authorize every read/write; test cross-principal access. |
| DIVA-04 | Exported implicit-intent credential activities | Manifest exposes VIEW_CREDS and VIEW_CREDS2 intent filters; callers can resolve these actions. | Untrusted apps can invoke credential-display flows; extras must not be treated as proof of authorization. | Bind requests to authenticated principal, audience, purpose, nonce, and grant; reject caller-controlled authorization flags. |
| DIVA-05 | Backup enabled | Manifest sets `android:allowBackup="true"`. | Sensitive app data may enter backup/transfer paths unless explicitly excluded and protected. | Explicit backup policy; exclude secrets and private key material; test backup configuration. |
| DIVA-06 | Broad legacy storage permissions | Manifest requests READ/WRITE_EXTERNAL_STORAGE. | Expands data exposure surface and encourages unsafe external storage use. | No secrets in shared/external storage; least-privilege scoped storage. |

Evidence reviewed in the upstream source:
- `app/src/main/AndroidManifest.xml`
- `HardcodeActivity.java`
- `InsecureDataStorage1Activity.java`
- `AccessControl1Activity.java`
- `AccessControl2Activity.java`

Upstream project: https://github.com/payatu/diva-android

## 2. Attack-validation plan (isolated lab only)

1. **Static inspection:** decompile the DIVA APK; enumerate exported activities/providers, permissions, backup flags, hardcoded literals, and storage sinks.
2. **Access-control probe:** from a separate lab app, attempt to resolve the two credential actions and query the exported notes provider. Record whether access is granted without a legitimate principal grant.
3. **Storage probe:** enter synthetic credentials only; inspect the DIVA app's private preferences in a rooted disposable emulator and verify whether values are plaintext.
4. **Backup probe:** inspect backup eligibility/configuration in the lab; do not extract anyone's real data.
5. **Input-validation probe:** exercise only the app's own challenge inputs with inert test strings and local fixture files.

No real credentials, third-party apps, production endpoints, or personal data are in scope.

## 3. HSLL/HSE regression gates

The following are required pass/fail tests. They are **not yet claimed as implemented or passing**:

- **Secret hygiene:** repository and built APK contain no static authentication secrets or private key bytes.
- **At-rest confidentiality:** stored test observations are ciphertext; tampering causes authenticated decryption failure.
- **Key handling:** Android Keystore keys are non-exportable; app code never requires `key.encoded` for platform-backed keys.
- **Principal authorization:** an unregistered principal, wrong audience, wrong purpose, expired grant, or revoked grant is denied.
- **Replay resistance:** a previously accepted message nonce/sequence cannot be accepted again.
- **Provider isolation:** no exported component can return personal observations without a valid scoped grant.
- **Consent revocation:** after revocation, subsequent reads/transfers fail closed.
- **Data minimization:** Project 7 receives only the explicitly authorized eligibility result, never raw personal-twin records.

## 4. Current evidence and limits

This is a source-level assessment of DIVA and a defensive test plan for HSLL/HSE. It is not a live exploit report, penetration-test certification, or proof that HSLL/HSE currently blocks these attacks. Runtime validation requires an isolated Android emulator; the user's Pixel 10 Pro is not the lab target.

## 5. Exit criteria

A test is counted as **PASS** only when the attack is reproduced in the isolated lab, the corresponding HSLL/HSE control denies it, and an automated regression test fails when that control is deliberately removed. Record command/output evidence, app version, Android API level, and commit SHA for every result.
