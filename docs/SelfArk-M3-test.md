# M3 test report · 0.3-test

The local m3 branch started from independent M2 commit 234bff87b2f61c1065561ea7c305bab5507edec1. The coordinator handled later remote synchronization. The original SelfArk M3 build used app.selfark.m3 and required Android 15/API 35. Temporary keys prevent guaranteed in-place upgrades. Keep M2 and test migration with fictional records.

## Reproduce at M3

Set ANDROID_HOME to an SDK containing platforms/android-35 and build-tools/35.0.0. The migration script requires full Git history. The original developer archive included an audit bundle that must stay out of the repository. In a complete GitHub clone the script also supports equivalent M2 milestone 3d88c1b2739d225f9a2bec504e301e95e234f90a.

```sh
sh core/test.sh
# In a full clone
sh core/migrate-test.sh
# Or with the original developer bundle
git clone history.bundle audit
(cd audit && sh core/migrate-test.sh)
bash android/build.sh
bash android/check.sh
```

OpenJDK 21 ran Java 17 source and bytecode targets. D8 generated API 34-compatible DEX with minimum API 35 in the manifest. Legacy Activity APIs still caused a warning. The original signed APK hash changes on rebuild.

## Historical output (translated)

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
PASS original M2 export -> M3 legacy restore -> M3 export -> empty restore
Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): false
Verified using v3 scheme (APK Signature Scheme v3): true
Verified using v3.1 scheme (APK Signature Scheme v3.1): false
Verified using v4 scheme (APK Signature Scheme v4): false
Verified for SourceStamp: false
Number of signers: 1
package: app.selfark.m3
      A: android:allowBackup(0x01010280)=(type 0x12)0x0
      A: android:fullBackupContent(0x010104eb)=(type 0x12)0x0
      A: android:usesCleartextTraffic(0x010104ec)=(type 0x12)0x0
      A: android:dataExtractionRules(0x0101063e)=@0x7f030000
        A: android:name(0x01010003)="selfark.Main" (Raw: "selfark.Main")
Lselfark/Main;
PASS APK signature, alignment, no permission requests, backup flags, launcher
f630a5b184b6bdf2fb0274b3735d5a6239ad7badc0857ab8b8a2523de5d0a2a2  SelfArk-M3.apk
```

## Scope and fixes

- T01–T08 passed on the original data, after desktop encrypted SQLite reopen and after JSON restore. Seven Java permission tests passed, including stale authorization after deletion and restore. No external AI connected.
- Host assertions covered A01 name separation, topics, aliases and original messages, A02 vocabulary and corrections, A03 historical isolation, suggestions, late entries and boundaries, A04 two entry routes and a local receiver with cancellation, and A05 retries, conflict, damage, links, roles, zones, encryption and rollback. Android acceptance remained open.
- A06 first reproduced “duplicate object accepted” at deca745. The old reader overwrote identical IDs. Temporary full validation now rejects duplicates, dangling references, tag cycles, unordered versions, invalid schema, fields and checksums. One malformed-sequence test missed the final field and triggered “invalid test mutation.” Correcting the sample fixed the test. All 22 rejected operations left backups unchanged, including failed restores, stale grants, unconfirmed extension deletion and previews after deletion. Tests covered unknown extensions, shared messages, history and export isolation, clearing and selected Markdown. The original M2 sample was compiled, piped to M3, exported and restored again.
- Encryption checks used temporary JVM keys and desktop SQLite. Android Keystore, SQLiteOpenHelper and PRAGMA secure_delete were unverified. No adb, emulator or /dev/kvm. Installation, launch, screenshots, recording, external recipients, SAF, backup exclusions, device restart and deletion remain open. No penetration test or independent security audit. Whole-library snapshots and main-thread processing suit only small trials.
- See the migration guide and release checklist. Production signing, license selection and public release were pending at the time of this test. The founder subsequently approved Apache-2.0 and the public preview.
