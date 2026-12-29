# 0.4.0-test verification · December 30

Feature branch based on v0.3.3-test at aa1b10ec6521a8c5b26aaaa592d465d744b63188. Package app.selfark.profiles, version code 7, minimum API 33, target 35. SelfArk Profiles installs separately from earlier test packages. Temporary signing means a rebuild can change the signature and checksum.

**Signed test asset** `SelfArk-0.4.0-test.apk`

SHA-256 `d5767b4d089882d1c0c0e0324a6b7a0dfd19b6f30d42084c9dd31b9faac929f8`

## Reproduce on a host

Use the complete Git history for the original M2 migration script, OpenJDK 21, Python 3 with SQLite and ANDROID_HOME pointing to SDK platform 35 and Build Tools 35.0.0. Rebuild in a separate checkout to preserve the signed asset.

```sh
sh core/test.sh
sh core/migrate-test.sh
bash android/build.sh
bash android/check.sh
```

## Actual results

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
PASS two profiles, two speakers, scope, revocation, core priority, topic, drafts, history, attribution, data-only context
PASS profile restore, cancellation, corruption, encrypted reopen, deletion and backup equivalence
PASS original M2 export -> English legacy restore -> JSON export -> empty restore
Verified using v3 scheme (APK Signature Scheme v3): true
package: name='app.selfark.profiles' versionCode='7' versionName='0.4.0-test' platformBuildVersionName='15' platformBuildVersionCode='35' compileSdkVersion='35' compileSdkVersionCodename='15'
sdkVersion:'33'
targetSdkVersion:'35'
Verified using v3 scheme (APK Signature Scheme v3): true
PASS APK signature, alignment, no permission requests, backup flags, launcher
```

The first profile test compilation used an unqualified inner Grant type. Qualifying Profiles.Grant fixed it. The Android compiler still warns about deprecated Activity APIs. Static checks found no requested permissions, including INTERNET. The API 35 SDK metadata scan found no direct DEX reference explicitly introduced after API 33. This is only a partial check. The APK was built and signed locally.

ProfileTest uses the Android sample generator and restore plan, duplicate display names, different profile IDs, two narrators, all three categories, manual approval, attempted unauthorized mutations, selection mixing, explicit revocation, instruction-like text, past approval boundaries, corrupt and canceled restore, backup equivalence, encrypted reopen and deletion. The original seven-tool suite and legacy M2 migration also ran. Host tests do not exercise Android Keystore or the system document picker.

## Runtime test procedure

Workflow YAML, Bash and embedded Python syntax were checked locally. The exact040 dispatch downloads the asset from the v0.4.0-test release path and stops on a SHA-256 mismatch. The asset must exist at that path first. Use API 36 and pixel_7, then API 33 and pixel_7. The candidate dispatch builds fresh source, so its results must be labeled separately. The release dispatch still checks the historic 0.3.1 English APK.

The smoke path boots a clean emulator, verifies the API, installs, checks the two stargazing time views and relaunches. For 0.4 it then restores the two fictional profiles into an empty library, checks both voices in Nova, selects one note, verifies the preview excludes other content, revokes, force-stops and opens Sol after relaunch. Additional device checks should cover manual entry, revision and approval, topic search, T/K, document picker cancellation, JSON restore, Markdown export, revocation, deletion and restart.

No Android installation was performed in the local development environment; the following GitHub-hosted results were verified after publication.

## Actual exact-APK reference emulator results

Both GitHub Actions runs tested published release **v0.4.0-test** at commit `8a5dbeb80df8cf9572c4eeba54c5e00631e1093f`. Both used the `exact040` path with the SHA-256 above; the verification step logged `test.apk: OK`. No APK was rebuilt or re-signed. Pixel 7 was the configured virtual hardware profile; the actual ADB model was Google `sdk_gphone64_x86_64`, x86_64, 1080 × 2400, density 420.

| Reference platform | Security patch | Cold launch TotalTime / WaitTime | Job duration | Result |
|---|---|---|---|---|
| Android 16, API 36 | 2025-07-05 | 4302 / 4303 ms | 3m 31s | [PASS, run 9](https://github.com/GoodWhite1234/SelfArk/actions/runs/52639937753/job/162898954848) |
| Android 13, API 33 | 2024-03-01 | 2566 / 2883 ms | 3m 54s | [PASS, run 10](https://github.com/GoodWhite1234/SelfArk/actions/runs/52639966089/job/162899048792) |

Device fingerprints:
- API 36: `google/sdk_gphone64_x86_64/emu64xa:16/BE2A.250530.026.F3/13894323:userdebug/dev-keys`
- API 33: `google/sdk_gphone64_x86_64/emu64x:13/TE1A.240213.009/12342917:userdebug/dev-keys`

Both runs logged successful ADB install, home screen, fictional demo, both April time views, force-stop/relaunch, example restore of two fictional profiles, two speakers, selected-note preview, and second profile persisted after restart. They logged `PASS: exact040 APK install, launch, dual-time demo, relaunch`. The test source and APK digest were independently matched to the published artifacts. These are smoke tests of Google reference AVDs, not OEM firmware or physical-device certification. Manual entry/revision and all topic/history edge cases, Android external JSON/Markdown document-picker round trips, full device reboot, physical devices and OEM behavior remain unverified. No automatic platform connection is implemented. Use synthetic data only.
