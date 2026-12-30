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

## Runtime validation procedure

Workflow YAML, five Bash steps and embedded Python passed syntax checks. No local ADB, emulator or KVM was available. After the exact signed asset is published, dispatch android-emulator.yml on the feature ref with build exact041, pixel_7, API 36 then 33 and picker enabled. The workflow checks the digest before installation, both April views, synthetic Nova and Sol, scoped Markdown preview, restart, local startup for both speakers and persisted opt-out. The optional DocumentsUI path exports the synthetic full library, clears the disposable emulator library, restores the file and checks both speakers. A candidate rebuild cannot substitute for exact041.

## Actual exact-APK runtime results

The release tag points to `efb641988875d85a903a3770f0fec642dc63a482`. The exact published APK SHA-256 above was checked by the workflow (`test.apk: OK`); no rebuilding or re-signing. Pixel 7 virtual hardware, actual Google `sdk_gphone64_x86_64`, x86_64, 1080 × 2400 at density 420. These are Google reference virtual devices, not physical manufacturer firmware.

| System | Security patch | Cold TotalTime / WaitTime | Job duration | Outcome |
|---|---|---|---|---|
| Android 16 / API 36 | 2025-07-05 | 2968 / 2992 ms | 4m 49s | [PASS, run 11](https://github.com/GoodWhite1234/SelfArk/actions/runs/52658579605/job/162960949428) |
| Android 13 / API 33, initial | 2024-03-01 | 2070 / 2095 ms | 4m 34s | [Partial / failed, run 12](https://github.com/GoodWhite1234/SelfArk/actions/runs/52658627323/job/162961098449) |
| Android 13 / API 33, retest | 2024-03-01 | 2209 / 2532 ms | 5m 30s | [PASS, run 13](https://github.com/GoodWhite1234/SelfArk/actions/runs/52660181859/job/162966269922) |

Fingerprints:
- API 36: `google/sdk_gphone64_x86_64/emu64xa:16/BE2A.250530.026.F3/13894323:userdebug/dev-keys`
- API 33: `google/sdk_gphone64_x86_64/emu64x:13/TE1A.240213.009/12342917:userdebug/dev-keys`

Run 12 passed installation, both April time views, fictional two-profile restore, selected-note preview and relaunch, then failed to locate the “Prepare local session” control. Run 13 changed only the UI test navigation (smaller overlapping scrolls in both directions, screen precondition and diagnostics) at `99b0f1068e50fa579ca8673a70106386f1daf179`; the published tag and APK were unchanged. Retest passed.

Both passing runs logged local session LOADED with both speakers, profile isolation, revocation, persisted OFF, a real DocumentsUI full-library JSON export, clear, restore, and inspection of the two fictional speakers. They logged `PASS fictional JSON DocumentsUI round trip` and `PASS: exact041 APK install, launch, dual-time demo, relaunch`. All source file changes before the test-only commit matched the built source tree. Real hardware, OEM firmware, full reboot, active voice connection, manual transfer to an external AI and individual feature combinations remain unverified. Native ChatGPT Voice startup and automatic handoff are outside the implementation. The Android 13–17 range is the compatibility target, not a claim that this APK has been tested on all five versions.
