# SelfArk 0.3.3-test · Restore boundary checks

Android pre-release candidate, version code 6, package app.selfark.restoretest, minimum API 33 and target 35. Use fictional data. Keep the public app and earlier test builds installed. Temporary signing prevents reliable in-place updates. Rebuilding produces a different signed APK.

- Verified source refs at checkout: main 150a576db22691afa1aa6a4b4c1a1b8fb2ccf0f3 and android13-compat-test 3493f10586128e8188b430194c88a1eb325948db. Development starts at the latter. The historical emulator report comes from main.
- Signed local APK SHA-256: 8bcae5b83ebc76769c82bab0fd5d5095cf3dff701623cb3358804bd9ec74488b
- Public English 0.3.1-test requires Android 15. Prior Android 13 and 14 CI runs used 0.3.2-compat-test. Their results do not establish compatibility of this build.

## Reproduction

Use a full Git clone for the original M2 migration test, OpenJDK 21, Python 3 with SQLite and ANDROID_HOME pointing to Android SDK platform 35 and Build Tools 35.0.0.

```sh
sh core/test.sh
sh core/migrate-test.sh
bash android/build.sh
bash android/check.sh
```

The [design record](../DESIGN.md) describes both changes. RestoreBoundaryTest exercises the actual plan and snapshot methods called by Android. It checks a canceled preview, malformed JSON, invalid checksum, missing legacy consent, a destination populated after preview, a successful restore with stale grant rejection, and refusal of an unreadable timestamp while retaining the last good snapshot. The failure simulation uses separate in-memory snapshots. SQLite rollback is tested separately on the host.

## Host results

```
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
PASS original M2 export -> English legacy restore -> JSON export -> empty restore
PASS APK signature, alignment, no permission requests, backup flags, launcher
```

Compilation still warns about deprecated Activity callbacks. Signing verified with APK signature scheme v3. No direct DEX reference explicitly marked above API 33 was found in the installed API 35 metadata. That check is incomplete for runtime behavior. Workflow YAML, defaults, five Bash sections and embedded Python syntax passed local checks. Simulated device lists accepted an exact pixel_7 ID and rejected a pixel_7_pro-only list.

## Android 16 emulator smoke test — PASS (2026-12-29)

[GitHub Actions run 8](https://github.com/GoodWhite1234/SelfArk/actions/runs/52527813048) and [job log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52527813048/job/162513265703) succeeded, 3m 25s total / 3m 20s job. Source commit `a81b0c2c84bf5e59763cec330efa1adf68187079` matched the local code tree byte-for-byte before this report update.

| Field | Recorded result |
|---|---|
| Requested profile | Pixel 7 (`pixel_7`), Google reference virtual device |
| Actual manufacturer/model | Google / `sdk_gphone64_x86_64` |
| Android | 16 / API 36 |
| Security patch | 2025-07-05 |
| Build fingerprint | `google/sdk_gphone64_x86_64/emu64xa:16/BE2A.250530.026.F3/13894323:userdebug/dev-keys` |
| ABI / display | x86_64 / 1080 × 2400, 420 dpi |
| Candidate | `app.selfark.restoretest`, version 0.3.3-test (6), min SDK 33, target SDK 35 |
| Cold launch | TotalTime 1739 ms; WaitTime 1745 ms |

- PASS: fresh CI build and v3 signing, alignment, no permission requests, backup flags and launcher.
- PASS: ADB install; home screen; fictional demo; April “as known” (Adopted V2 Planning); April “looking back” (Adopted V2 Trial); force-stop and relaunch.
- The previous API 36 run failed before boot because the selected Pixel 8 profile was absent. The corrected Pixel 7 profile ran successfully. No physical Pixel 7, OEM device or cross-device compatibility is established.
- CI rebuilt and signed the candidate using a fresh temporary test key. The separately signed local APK listed above has the same tested source, but is not byte-identical to the CI APK. The local file passed host/static checks; runtime smoke evidence applies to the CI build. This is not a release acceptance test.
- Run artifact: `SelfArk-candidate-api36-pixel_7` (28.5 KB; GitHub-listed SHA-256 `8894b85a8665c43ae8eea1bf0500a2e47b02dd0481dc8ff6d3d6da77cda1b2ad`). The artifact contents have not been independently downloaded/verified. Node 20 deprecation warning did not fail this run.

## Runtime checks still required

No physical device testing has been performed. Restore confirmation, corrupt backup, storage failure behavior and Keystore must still be exercised in Android, rather than inferred from host tests. ADB smoke testing is not proof of full Android 13–16 compatibility for this candidate.

On a device, open My library in the empty test app. Select a trusted fictional M2 backup. Cancel once, verify the library stays empty, then confirm the legacy restore and compare IDs and both April views. Repeat with a current backup on a clean test instance. Corrupt a copy and confirm rejection. Verify persistence after restart, cancellation, document provider behavior, Android Keystore, SQLite rollback and storage exhaustion. No device, OEM or production readiness claim.
