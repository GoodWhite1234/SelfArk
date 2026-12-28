# SelfArk 0.3.1-test — English edition verification

This edition translates the public project introduction, documentation, architecture PDF, user interface, examples, and test messages into English. It uses the independent application ID `app.selfark.en` and requires Android 15 or later. Keep the prior M2 and M3 applications and their data; this test package has a temporary signature.

## Verified results

- T01–T08 and historical isolation, late-entry ordering, identity and search passed.
- All seven local memory operations, grant scope, revocation and append-only suggestions passed.
- AES-GCM tamper rejection, host SQLite persistence, import, classification, correction and preview tests passed.
- A06 JSON restoration, shared-source deletion, invalid-input atomicity, and 22 rejection checks passed.
- The English/Chinese vocabulary and bilingual search regression passed. An actual M2 archive containing Chinese text was restored into the English library and exported and restored again. Stored values and time limits remained intact.
- APK compilation, signature, alignment, package identification, disabled backup and cleartext traffic flags and absence of requested permissions passed. SHA-256 of the distributed APK: `4318f9b25f2a737688bdcc2a725fe429f0036ee1c5f263a6ff7a4e8e375dd8df`.
- The four-page translated architecture overview was rendered and inspected. A scan of the current text files and PDF extraction found no literal Chinese ideographs. Chinese vocabulary remains represented as Unicode escape sequences in source and tests to keep imports and bilingual search working; these sequences are not translated or overwritten in stored data. Historical commits and the prior release's APK remain unchanged.

## Reproduction

Run `sh core/test.sh` from the repository root. To reproduce the M2 migration, use a full repository clone with the M2 history and run `sh core/migrate-test.sh`. Set `ANDROID_HOME` to an Android SDK containing platform 35 and build-tools 35.0.0, then run `bash android/build.sh` and `bash android/check.sh`. A new build generates a new temporary signature and hash.

**Not yet verified on a physical Android device:** installation and startup, device restart, Android Keystore/SQLite persistence, system sharing, Storage Access Framework import/export, backup exclusion and device transfer. No external MCP server or portable encrypted .selfark backups are implemented. Use fictional data only; full JSON backup remains plaintext.
