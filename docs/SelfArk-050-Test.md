# 0.5.0-test · candidate verification

**Android acceptance pending. No 0.5.0 APK release.** The local build and any fresh CI build have different temporary keys. Never substitute a local rebuild for an APK that passed runtime tests.

## Provenance

- Source branch feature/startup-041 at 47f107dce74d8fff3a21faf2ba18725a582f44aa. The MIT license and 0.4.2 voice plan are unchanged.
- Main at 030f10153d2eb5837050ca13fd9abf501ffd4495 supplied the seven-language introduction, release evidence and complete AI Hotel text. The declaration file was compared byte for byte.
- The supplied TagLinks archive contained two alternatives. The tree lacked Layers, so only From-0.4.1.patch was checked and applied. The standalone Layers patch, offline HTML and two-page TagLinks PDF guided review. The prototype tests passed before the Android integration. They were repeated after adding owner overrides, per-mark reverse lookup, duplicate mark validation and Android navigation.

## Reproduction

Use a checkout with full history for migration. Host environment used OpenJDK 21.0.13.1 targeting Java 17, Python and SQLite. For Android set ANDROID_HOME with platform 35 and Build Tools 35.0.0. No new runtime dependency.

```sh
sh core/test.sh
sh core/migrate-040.sh
sh core/migrate-041.sh
sh core/migrate-test.sh
bash android/build.sh
bash android/check.sh
sha256sum SelfArk-0.5.0-test.apk
```

Local candidate SHA-256 `0796ec49395173b2b8aace39d5f7f9e9a1e01a0dfc0301a339b3eab28cdf0671`. Package app.selfark.layers, version code 9, minimum API 33, target API 35. The Android compiler reported a deprecated API warning. APK v3 signature, alignment, launcher, zero requested permissions including INTERNET, backup restrictions and disabled cleartext traffic passed static inspection. Direct DEX reference screening found no references explicitly marked above API 33. No signing material is retained. Use a separate installation and migrate only synthetic JSON into an empty library. Export before uninstalling.

## Android runtime gate

Local adb, emulator and KVM were unavailable. No Android runtime, DocumentsUI, OEM, physical device or native voice result is claimed. CI syntax validation passed for YAML, five Bash sections and the Python driver. The exact050 verification shell step accepted a staged copy of the local APK and rejected a deliberately wrong digest. Artifact transfer itself has not been exercised.

1. Dispatch android-emulator.yml on feature/layers-taglinks-050 using candidate, Pixel 7, API 36. The job builds and signs once and runs the actual app. It saves Android-tested-050 only after the UI checks succeed. No release is created.
2. Record the successful run ID, source SHA and SHA-256 from apk-checksum.txt. Use exact050 on that source with tested_run and tested_sha256 from the candidate for API 33, then 34, 35 and 37 where the official image is available. The digest is checked before installation. An unavailable image is not a pass.
3. The driver checks both April views, restart, isolated profiles, one-session startup, opt-out persistence, original Maps, direct Guidance and indirect Polaris, manual L1 inclusion, DocumentsUI export, clear and restore, and restored paths and membership. Picker testing is mandatory for 0.5.0. Additional interactive checks remain for arbitrary tag edits, link creation and withdrawal, reverse filters and historical navigation.
4. Publish only the tested artifact after reviewing successful Android results. Record that artifact's own hash, run links and any unavailable targets. The local hash above identifies only the offline candidate.

## Host results

The 10,000-label run measured a full backup of 2,019,508 bytes with a single matching memory after restore. This is a synthetic JVM result. Android memory pressure and latency for large journals remain unmeasured. The Android restore transport limit remains 8 MiB. No fixed number of tags is configured.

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
PASS One approved event in three layers, then two. Time, profiles, revisions, restore and deletion
PASS 10 preferences + 1 topic, 4096 UTF-8 bytes per speaker. Default 10 + 0, layered 9 + 1
PASS Identity, style, scope, oversized records, speaker limits, exclusion, revocation and opt-out
PASS Many-to-many labels, normalization, exact ALL/ANY, history, atomic edits, scope and revision stability
PASS Branches, cutoffs, selective withdrawal, alternate paths, deletion, restore, malformed journals
PASS Same-memory links, converging roots and per-path confirmation times
PASS 10000 tags on 1 memory, 1 hit after restore, full backup bytes=2019508
PASS manual layer changes, expiry, scope, directed mark selection, consent, rollback, migration and purge
PASS 0.4.0 two-profile backup unchanged, preload defaults on
PASS 0.4.1 backup identical with exclusion and preload off
PASS original M2 export -> English legacy restore -> JSON export -> empty restore
```
