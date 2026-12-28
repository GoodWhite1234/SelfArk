# Android virtual-device compatibility: test attempt record

**Last updated:** 2026-12-28 08:15 UTC (16:15 China Standard Time)  
**Status:** Android 15 release and Android 13/14 compatibility candidate reference AVD smoke tests passed. Android 16 run stopped during AVD profile selection; Android 17 and physical/OEM devices remain unverified.

## Release under test

- [SelfArk v0.3.1-test](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3.1-test), English public beta.
- Application ID: `app.selfark.en`; version code 4; minimum and target API 35.
- Released APK SHA-256: `4318f9b25f2a737688bdcc2a725fe429f0036ee1c5f263a6ff7a4e8e375dd8df`.
- The test is designed to download and verify this exact APK, not rebuild a different binary.
- Runner: GitHub Actions, Ubuntu 24.04, official Google APIs x86_64 virtual-device images, maximum three concurrent jobs.
- Only fictional demo data is used.

## Observed test attempts

[Run 1](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217042065): all six jobs failed during SDK setup. The setup could not locate `sdkmanager` (exit code 127). The workflow was updated to bootstrap official Android SDK command-line tools and verify the download checksum.

[Run 2](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109), workflow commit [6652f8b](https://github.com/GoodWhite1234/SelfArk/commit/6652f8b468076f73af842e56ca93b1b5e65b8abd): the final review found that five jobs could not launch the emulator executable because its Linux dependency `libpulse.so.0` was missing (exit 127). The API 37 job could not find the requested system-image package (exit 1).

| Planned AVD profile | Android / API | SDK setup result in run 2 | Job at review |
|---|---|---|---|
| [Pixel 5](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109/job/161474483164) | 13 / 33 | Missing libpulse.so.0 (45 s) | Cancelled: execution limit |
| [Pixel 6](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109/job/161474482749) | 14 / 34 | Missing libpulse.so.0 (47 s) | Cancelled: execution limit |
| [Pixel 7](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109/job/161474483247) | 15 / 35 | Missing libpulse.so.0 (44 s) | Cancelled: execution limit |
| [Pixel 8](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109/job/161474483185) | 16 / 36 | Missing libpulse.so.0 (43 s) | Log capture still in progress |
| [Pixel 8 Pro](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109/job/161474483104) | 17 / 37 | Requested Google APIs x86_64 image unavailable (8 s) | Log capture still in progress |
| [Pixel Tablet](https://github.com/GoodWhite1234/SelfArk/actions/runs/52217196109/job/161474483245) | 15 / 35 | Missing libpulse.so.0 (40 s) | Log capture still in progress |

The run summary reported three of six jobs completed and three errors for exceeding the 25-minute job execution limit. These are infrastructure failures, not demonstrated defects in SelfArk, nor evidence that SelfArk is bug-free. In all six inspected jobs, the boot and install/UI steps showed zero elapsed time or had not run. At the time of review there were no verified installed or booted devices; no measured device properties, screen dimensions, security patch levels, or test artifact checks are available. Profile names in this table identify the intended virtual hardware, not actual device observations.

### Run 3: single Android 15 reference profile

[Run 3](https://github.com/GoodWhite1234/SelfArk/actions/runs/52234991425), workflow commit [07543b3](https://github.com/GoodWhite1234/SelfArk/commit/07543b30c14efb52edbc277dbf9bffd519fff7d6), completed with **Failure** in 1m 27s. This run targeted the released v0.3.1-test APK, Android 15 / API 35, and the intended Pixel 7 profile.

| Stage | Observed result |
|---|---|
| Host/KVM and Linux runtime | Completed, 26 s |
| SDK/image/executable preparation | Completed, 43 s; previous missing Linux dependency was no longer the blocking error |
| Release APK verification step | Marked completed by Actions, 0 s; checksum output not independently inspected |
| Boot/install/UI step | Failed, 5 s, exit 1; emulator 37.3.10.0, build 16970787, gfxstream |
| Device installation, launch, April views and force-stop/relaunch | Not reached; no runtime pass |
| Diagnostic artifact | [SelfArk-release-api35-pixel_7](https://github.com/GoodWhite1234/SelfArk/actions/runs/52234991425/artifacts/18025088916), 2.79 KB; listed by Actions, download did not complete during review |

The [job log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52234991425/job/161531164124#step:6:107) reports: `Unknown AVD name [SelfArkTest]` and no `SelfArkTest.ini` in `$HOME/.android/avd`. This is an AVD creation/discovery failure before Android boot, not an application crash. No device properties or UI evidence were collected. The next corrective step is to create the AVD in an explicit, shared `ANDROID_AVD_HOME`, verify its INI and configuration paths and `emulator -list-avds` before launching. Do not expand the matrix until the reference device actually starts and passes the app checks.

The unpublished API 33 compatibility candidate now also rejects malformed unpaired UTF-16 surrogates before persisting JSON, with a host regression test. Core T01–T08, migration, build and signing checks passed; its APK has not been published or emulator-tested.

### Run 4: first successful Android 15 reference smoke test

[Run 4](https://github.com/GoodWhite1234/SelfArk/actions/runs/52239632230), workflow commit [2f08563](https://github.com/GoodWhite1234/SelfArk/commit/2f085631be1547243b0895ee25a148c27f927105), completed **Success** in 2m 51s (emulator job 2m 47s). The exact released v0.3.1-test APK passed the SHA-256 verification step (log: `test.apk: OK`). The explicit AVD registry path and discovery checks resolved the preceding boot blocker. The [job log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52239632230/job/161545924314#step:6:109) provides the following measured device properties.

| Property | Observed value |
|---|---|
| Intended AVD hardware profile | Pixel 7 |
| Manufacturer / reported model | Google / sdk_gphone64_x86_64 |
| Android release / API | 15 / 35 |
| Security patch | 2024-09-05 |
| Build fingerprint | google/sdk_gphone64_x86_64/emu64xa:15/AE3A.240806.043/12960925:userdebug/dev-keys |
| ABI | x86_64 |
| Display | 1080 x 2400, density 420 dpi |

| Test | Result |
|---|---|
| Boot and ADB device/API verification | Pass |
| APK streamed install | Pass: Success |
| Cold start of app.selfark.en/selfark.Main | Pass: Status ok, TotalTime 1296 ms |
| Home screen | PASS 01-home SelfArk Capture a conversation |
| Fictional demo | PASS 03-demo Fictional demo |
| April as-known view | PASS 07-april-as-known Adopted V2 Planning |
| April looking-back view | PASS 13-april-looking-back Adopted V2 Trial |
| Force-stop and relaunch | PASS 14-relaunch SelfArk Capture a conversation |
| Workflow final result | PASS: release APK install, launch, dual-time demo, relaunch |

The [diagnostic artifact](https://github.com/GoodWhite1234/SelfArk/actions/runs/52239632230/artifacts/18026942914) is listed as 26.4 KB with SHA-256 `26d066d735f6a982d45c2f165cc4d3f3e1bd89cbe24bf8ab55fb59cd85a9f0d1`. The browser download did not complete during review, so artifact contents and digest were not independently inspected. These results are from the public Actions job log, not an OEM phone. No broad device-compatibility claim is made; Android 13/14/16/17, system file-picker export and restore, full Keystore persistence across reboot, and actual manufacturer hardware remain outstanding.

### Run 5: successful Android 13 compatibility candidate smoke test

[Run 5](https://github.com/GoodWhite1234/SelfArk/actions/runs/52245163336), [android13-compat-test](https://github.com/GoodWhite1234/SelfArk/tree/android13-compat-test) at commit [3493f10](https://github.com/GoodWhite1234/SelfArk/commit/3493f10586128e8188b430194c88a1eb325948db), completed **Success** in 3m 26s (emulator job 3m 23s). Unlike Run 4, this run built the compatibility source on the runner with a newly generated 2048-bit RSA self-signed test key. The [build log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52245163336/job/161563435803#step:5:24) reports APK Signature Scheme v3 verified, one signer, package `app.selfark.compat`, version code 5, version name `0.3.2-compat-test`, minimum API 33 and target/compile API 35. The build and checking step completed in 11 s. This result applies to the CI-built candidate, not the separately signed local candidate APK. There was a compiler deprecation note, not an error.

The [runtime log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52245163336/job/161563435803#step:6:109) reports the following actual properties and results.

| Property | Observed value |
|---|---|
| Intended AVD profile | Pixel 7 |
| Manufacturer / reported model | Google / sdk_gphone64_x86_64 |
| Android release / API | 13 / 33 |
| Security patch | 2024-03-01 |
| Build fingerprint | google/sdk_gphone64_x86_64/emu64x:13/TE1A.240213.009/12342917:userdebug/dev-keys |
| ABI | x86_64 |
| Display | 1080 x 2400, density 420 dpi |

| Test | Result |
|---|---|
| SDK image and AVD boot, ADB/API verification | Pass |
| Candidate build and static/signing checks | Pass, v3 signature |
| APK streamed install | Pass: Success |
| Cold start of app.selfark.compat/selfark.Main | Pass: Status ok, TotalTime 2079 ms |
| Home screen | PASS 01-home SelfArk Capture a conversation |
| Fictional demo | PASS 03-demo Fictional demo |
| April as-known view | PASS 07-april-as-known Adopted V2 Planning |
| April looking-back view | PASS 13-april-looking-back Adopted V2 Trial |
| Force-stop and relaunch | PASS 14-relaunch SelfArk Capture a conversation |
| Workflow final result | PASS: candidate APK install, launch, dual-time demo, relaunch |

The runner produced [SelfArk-candidate-api33-pixel_7](https://github.com/GoodWhite1234/SelfArk/actions/runs/52245163336/artifacts/18029662119), reported size 27.2 KB and SHA-256 `8df8b8079a5a06f3d76112f9f890cf847a960c02c567e25f5c0db304460f5930`. The browser download timed out; its contents, digest, and the recorded CI APK hash have not been independently inspected. The observed evidence is from the Actions job log. The test demonstrates runtime operation on a Google API 33 reference AVD and does not certify Android 13 phones, other versions, or data persistence across reboot. The local candidate's malformed UTF-16 rejection regression passed host tests; it was not specifically exercised by this smoke test. No candidate APK was published or merged into the default branch.

### Run 6: successful Android 14 compatibility candidate smoke test

[Run 6](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250340414) used the same isolated candidate branch and source commit [3493f10](https://github.com/GoodWhite1234/SelfArk/commit/3493f10586128e8188b430194c88a1eb325948db). It completed **Success** in 2m 56s (emulator job 2m 52s). [Build and static checks](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250340414/job/161579924185#step:5:24) passed in 9 s with a freshly generated 2048-bit RSA self-signed test certificate, verified APK Signature Scheme v3, one signer, package `app.selfark.compat`, version code 5, version `0.3.2-compat-test`, minimum API 33 and target/compile API 35. No permission requests; APK alignment, backup flags and launcher checks passed. The compiler emitted a deprecation note.

The [runtime job log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250340414/job/161579924185#step:6:109) records:

| Property | Observed value |
|---|---|
| Intended AVD profile | Pixel 6 |
| Manufacturer / reported model | Google / sdk_gphone64_x86_64 |
| Android release / API | 14 / 34 |
| Security patch | 2023-09-05 |
| Build fingerprint | google/sdk_gphone64_x86_64/emu64xa:14/UE1A.230829.050/12077443:userdebug/dev-keys |
| ABI | x86_64 |
| Display | 1080 x 2400, density 420 dpi |

| Test | Result |
|---|---|
| SDK image and AVD boot, ADB/API verification | Pass |
| Candidate build and static/signing checks | Pass, v3 signature |
| APK streamed install | Pass: Success |
| Cold start | Pass: Status ok, TotalTime 2410 ms |
| Home screen | PASS 01-home SelfArk Capture a conversation |
| Fictional demo | PASS 03-demo Fictional demo |
| April as-known view | PASS 07-april-as-known Adopted V2 Planning |
| April looking-back view | PASS 13-april-looking-back Adopted V2 Trial |
| Force-stop and relaunch | PASS 14-relaunch SelfArk Capture a conversation |
| Final result | PASS: candidate APK install, launch, dual-time demo, relaunch |

The [diagnostic artifact](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250340414/artifacts/18032575337) is listed as 26.7 KB, SHA-256 `3653884472c653dbef385c7038fd8a706b51ba64babddf54e652991626590d6c`. The download did not complete within the review timeout; the contents and APK hash were not independently inspected. The CI-built candidate, not the separately signed local assembly, was tested.

### Run 7: Android 16 AVD profile selection failed before app build

[Run 7](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250370028), same candidate commit 3493f10, completed **Failure** in 1m 14s (job 1m 9s). The intended device was Android 16/API 36, Pixel 8 profile. [The SDK preparation log](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250370028/job/161580018538#step:4:139) reported emulator version 37.3.10.0 (build 16970787), usable KVM (version 12), auto-selected x86_64 ABI, then `Error: No device found matching --device pixel_8.` The job exited with code 1. The candidate build/sign and boot/install/UI/relaunch steps were skipped (0 s). No measured device properties or app-runtime results exist for this run. This is a test-infrastructure/profile selection failure, not an observed app failure. Before attempting Android 16 again, enumerate device IDs supported by the installed avdmanager and select an existing reference profile; preserve the actual reported OS and device properties.

The [diagnostic artifact](https://github.com/GoodWhite1234/SelfArk/actions/runs/52250370028/artifacts/18031336975) is listed as 2.51 KB, SHA-256 `fe2f31d076f74c9abee28e09222058147adcf66980f3e82b3957c21b740a8f07`. The browser download timed out. The artifact contents and digest were not independently verified. Both runs reported a Node.js 20 deprecation warning for the checkout/upload-artifact actions forced to Node.js 24; this was not the Run 7 failure cause.

## Test scope and outstanding checks

The checked-in [workflow](https://github.com/GoodWhite1234/SelfArk/blob/main/.github/workflows/android-emulator.yml) is intended to record model, Android release, API, build fingerprint, security patch, CPU ABI, screen dimensions and density. Run 4 confirmed the release checksum, installation, UI launch, fictional stargazing dual-time demo (April Planning versus Trial), and force-stop/relaunch; the workflow produced a diagnostic artifact. The release evidence is scoped to one API 35 Google AVD. Independent CI-built candidate smoke tests have since passed on API 33 and 34; Run 7 did not reach Android 16 boot. On API 33 and 34 the current release should reject installation due to its minimum API 35, but this rejection has not yet been observed in an emulator.

Previous Java unit/integration tests, host-side storage and backup/migration checks, and APK signing and static checks passed; those checks are separate from Android runtime validation. Android Keystore persistence, system file-picker export/import, reboot, deletion, offline fallback, OEM storage behavior, and physical-device acceptance still require tests.

## Version coverage and manufacturer scope

[Statcounter worldwide Android mobile OS-version web-usage share, November 2026](https://gs.statcounter.com/os-version-market-share/android/mobile/worldwide) reported Android 13 (10.61%), 14 (11.02%), 15 (16.24%), 16 (32.04%), and 17 (11.17%). Android 15–17 account for 59.45% and Android 13–17 for 81.08% of that sample. These are theoretical eligible version shares, not measured installation coverage, device market share, or test pass rates.

A separate unpublished Android 13+ compatibility candidate (v0.3.2-compat-test, minimum API 33) replaces API-34-only Stream.toList calls with compatible collection operations. Host tests, build, signing and static checks passed. The CI-built candidate passed API 33 (Run 5) and API 34 (Run 6) reference AVD smoke tests. The Android 16 attempt stopped before app build; API 35/36/37 and physical devices remain unverified for the candidate, which is not released. The OS versions with any successful reference test (13/14 candidate and 15 release) sum to 37.87% of this web-usage sample, not real-world coverage or a single-version compatibility claim. The public release remains Android 15+.

Google AVDs do not emulate Samsung One UI, Xiaomi HyperOS, OPPO ColorOS, vivo firmware, or HONOR MagicOS. Manufacturer-specific compatibility must be established separately with actual manufacturer devices or authorized remote-device labs, such as [Samsung Remote Test Lab](https://developer.samsung.com/remote-test-lab) and [Xiaomi cloud testing](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1523). No OEM-specific pass is claimed.

## Next steps

1. Completed for the API 35 reference: Linux runtime dependencies, executable, KVM, explicit AVD registry, and bounded diagnostics.
2. Verify available SDK image packages rather than assuming the requested API 37 image exists.
3. Completed: Android 15 reference install and UI smoke test. Expand in small batches to avoid unnecessary resource use.
4. Completed for API 33 and 34 references: CI-built candidate install and UI smoke tests. Next validate the same source on API 35 and resolve the API 36 profile mismatch using an available device ID. Confirm API 37 image availability separately. Use actual devices or approved remote labs for vendor firmware validation before broad compatibility claims.

This report documents observed evidence and remaining work only. It does not certify device compatibility or replace physical-device testing.
