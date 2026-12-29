# SelfArk 0.3.3-test · Restore boundary checks

Unpublished Android candidate, version code 6, package app.selfark.restoretest, minimum API 33 and target 35. Use fictional data. Keep the public app and earlier test builds installed. Temporary signing prevents reliable in-place updates. Rebuilding produces a different signed APK.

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

## Runtime checks still required

The previous API 36 run stopped at an absent pixel_8 profile. This branch removes that choice, defaults to pixel_7 and checks the actual SDK device list before creation. Dispatch the workflow on this branch with candidate, 36, pixel_7. Inspect the recorded profile, device properties, installation, launch, both April views and relaunch. No Actions dispatch or local emulator run occurred for this build. No KVM or Android device was available here.

On a device, open My library in the empty test app. Select a trusted fictional M2 backup. Cancel once, verify the library stays empty, then confirm the legacy restore and compare IDs and both April views. Repeat with a current backup on a clean test instance. Corrupt a copy and confirm rejection. Verify persistence after restart, cancellation, document provider behavior, Android Keystore, SQLite rollback and storage exhaustion. No device, OEM or production readiness claim.
