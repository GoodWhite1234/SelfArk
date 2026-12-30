# SelfArk 0.4.1-test verification

Source baseline 1b45c0b0caefeab33030ebf07060e1a640eeec63 includes the 0.4.0 test report after release commit 8a5dbeb80df8cf9572c4eeba54c5e00631e1093f. The seven-language banner and public links come from main at fa0b8051173ee4719b7db6640bb4876a33d1ae06.

## Signed test artifact

SelfArk-0.4.1-test.apk · app.selfark.startup · version code 8 · min API 33 · target 35

SHA-256 `fc04d26e4080f629837c3904b1606d2749c34f90e7ccc87b29b37e293aa905d9`

OpenJDK 21.0.13.1, Java 17 sources, SDK platform 35 and Build Tools 35.0.0. Build passed with an Android deprecation warning. Verified APK v3 signature, alignment, launcher, backup exclusions, disabled cleartext traffic and zero requested permissions including INTERNET. A direct DEX reference scan found no references explicitly marked above API 33. This static check cannot establish runtime compatibility. The test key was temporary. Rebuilding produces a different signature and digest. Keep older apps and backups.

## Reproduce from a full checkout

Set ANDROID_HOME to the SDK and run the following at the project root.

```sh
sh core/test.sh
sh core/migrate-test.sh
sh core/migrate-040.sh
bash android/build.sh
bash android/check.sh
sha256sum SelfArk-0.4.1-test.apk
```

Both migration scripts passed. The M2 archive restored and round-tripped. The 0.4.0 two-profile backup re-exported byte for byte with both profiles enabled. Host output follows.

```text
PASS T01 V1 Planning suggestions=0
PASS T02 V2 Planning suggestions=0
PASS T03 V2 Planning suggestions=0
PASS T04 V2 Trial suggestions=0
PASS T05 V2 Planning suggestions=1
PASS T06 V2 Trial suggestions=1
PASS T07 V2 Trial suggestions=1
PASS T08 V2 Planning suggestions=1
PASS Atomic batch, future activation, unknown dates, source references, simultaneous tags and historical aliases
PASS Historical isolation, late entries, nanosecond boundaries, time zones, identity, search, suggestions and ordering
PASS Seven local operations, T/K, fixed scope, revocation, per-tool grants, append-only suggestions and intact sources and history
PASS AES-GCM random IV, tamper rejection and snapshot reopen
PASS Both inputs, classification, corrections, retry, conflict, invalid input, links, unknown roles, preview, receipt and cancellation
PASS Android demo reopened across JVMs, T01–T08 and March sharing isolation
PASS SQLite 3.55.0 chunks, rollback and plaintext spot checks
PASS Clear, extensions, Markdown selection and blocked preview after deletion
PASS A06 M2/M3 JSON restore, T01–T08, originals, IDs, events, unknown extensions, deletion, shared sources and expired MCP grants
PASS 22 refusals left the library unchanged
PASS English and Chinese classification, bilingual lookup, preserved values and time limits
PASS restore preview, legacy consent, destination race, stale grants and snapshot preflight
PASS two profiles, two speakers, scope, revocation, core priority, topic, drafts, history, attribution, data-only context
PASS profile restore, cancellation, corruption, encrypted reopen, deletion and backup equivalence
PASS session defaults, consent, isolation, one-shot delivery, revocation, read failure, append, history, exclusion, deletion, equal byte limits, restore rollback
```

## Pending runtime checks

Workflow YAML, five Bash steps and embedded Python passed syntax checks. No local ADB, emulator or KVM was available. After the exact signed asset is published, dispatch android-emulator.yml on the feature ref with build exact041, pixel_7, API 36 then 33 and picker enabled. The workflow checks the digest before installation, both April views, synthetic Nova and Sol, scoped Markdown preview, restart, local startup for both speakers and persisted opt-out. The optional DocumentsUI path exports the synthetic full library, clears the disposable emulator library, restores the file and checks both speakers. A candidate rebuild cannot substitute for exact041.

These runs, the Android picker, physical devices and OEM behavior remain unverified. Earlier 0.4.0 passes do not cover this APK. Native ChatGPT Voice startup and automatic handoff are outside the implementation.
