# 0.5.0-test · verification record

**Host regression and Android 13, 14, 15 and 16 reference-emulator acceptance passed on the same signed APK.** Public APK release remains pending: the final publication gate verified the artifact and evidence, but GitHub rejected creation of its release tag (HTTP 403). The local build and any fresh CI build have different temporary keys. Never substitute a local rebuild for an APK that passed runtime tests.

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

## Android runtime gate (reproduction procedure)

Local adb, emulator and KVM were unavailable during the offline build. Android runtime and DocumentsUI acceptance were subsequently executed in GitHub Actions, not on physical devices. CI syntax validation passed for YAML, five Bash sections and the Python driver. The exact050 verification shell step accepted a staged copy of the local APK and rejected a deliberately wrong digest. The later CI runs verified the actual artifact transfer and APK digest.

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

## Android runtime results — 2026-12-31

Tested source: [1e01df8](https://github.com/GoodWhite1234/SelfArk/commit/1e01df83ea85bd6e80489c292f8621742cb1d06c).
Candidate artifact: Android-tested-050, run 52958877046, artifact ID 18327596758.
Exact **APK** SHA-256 (not the ZIP artifact digest):

`04aff367c513c4133646ee6765daedae873b454216effff82cc9d06a518fa030`

| Android / API | AVD profile | Security patch | Cold start total / wait (ms) | Result |
|---|---|---|---|---|
| 13 / 33 | Pixel 7 | 2024-03-01 | 3725 / 3728 | [PASS](https://github.com/GoodWhite1234/SelfArk/actions/runs/52960740254/job/163972723344) |
| 14 / 34 | Pixel 6 | 2023-09-05 | 2424 / 2437 | [PASS](https://github.com/GoodWhite1234/SelfArk/actions/runs/52960780691/job/163972840047) |
| 15 / 35 | Pixel 5 | 2024-09-05 | 2987 / 3324 | [PASS on attempt 2](https://github.com/GoodWhite1234/SelfArk/actions/runs/52960806374/job/163976931100) |
| 16 / 36 | Pixel 7 | 2025-07-05 | 3313 / 3342 | [PASS](https://github.com/GoodWhite1234/SelfArk/actions/runs/52958877046/job/163966531396) |
| API 37 | Pixel 7 | — | — | [NOT TESTED: image unavailable](https://github.com/GoodWhite1234/SelfArk/actions/runs/52960834908) |

All tested targets used Google's x86_64 Android reference images (model sdk_gphone64_x86_64), not physical manufacturer firmware. API 33/34/36 used 1080×2400 at density 420; API 35 used 1080×2340 at density 440. API 35's [first run](https://github.com/GoodWhite1234/SelfArk/actions/runs/52960806374/job/163972912627) installed and launched successfully but failed the first UI assertion on a blank view. A single rerun with the identical source and APK completed all acceptance assertions; the original failure is retained as evidence, not classified as a proven crash or erased.

The four successful runs exercised the fictional April dual-time views, cold start and restart, two AI profiles, one-session consent, startup preview, isolation, revocation and persistence of the OFF switch. They then inspected original Maps, direct Guidance and indirect Polaris, edited and withdrew manual L1 membership, performed a system DocumentsUI JSON export, cleared and restored the library, and checked restored profile isolation, paths and layer membership. The host 10,000-tag test is not a 10,000-tag Android stress benchmark.

**Pending:** physical devices and OEM-specific firmware, Android large-journal pressure and latency, exhaustive arbitrary-tag and link creation/revocation/reverse/history UI scenarios, encrypted portable .selfark backup, native AI platform voice integration and voice memory. The test release is a separate installation; it is not production acceptance.

## Publication status

[Publication gate run 52963622816](https://github.com/GoodWhite1234/SelfArk/actions/runs/52963622816/job/163982253044) reached tag creation after validating source, run evidence and exact APK bytes. GitHub returned HTTP 403, Resource not accessible by integration, before release creation. The tested APK remains in the [successful candidate CI artifact](https://github.com/GoodWhite1234/SelfArk/actions/runs/52958877046). A public release asset is not available. Do not substitute an untested local APK or overwrite the tested tag.

## Extended retention

The [preservation run 52974424875](https://github.com/GoodWhite1234/SelfArk/actions/runs/52974424875/job/164018035445) downloaded the four successful original CI evidence sets and the original APK, checked source provenance and its exact SHA-256, and archived only the APK, synthetic test evidence, and checksums. The job completed successfully with a read-only repository token, and the upload specified 90 days of retention, within the configured repository limit. No APK rebuild or signing occurred. The [verified archive](https://github.com/GoodWhite1234/SelfArk/actions/runs/52974424875#artifacts) (artifact 18334550332, 105206 bytes) has ZIP SHA-256 `594be79e2cd520c5ef7f1c501c2feb4a549e163c601993b184399e26b53ecc9a`. Extract it to find the original signed APK and SHA256SUMS.txt. GitHub sign-in is required to download CI artifacts. It is not a release asset or a public Release; the previously reported tag permission issue remains.
