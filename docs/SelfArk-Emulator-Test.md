# Android virtual-device compatibility: test attempt record

**Last updated:** 2026-12-28 06:25 UTC (14:25 China Standard Time)  
**Status:** Blocked before device boot. No Android runtime compatibility pass has been demonstrated.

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

## Test scope and outstanding checks

The checked-in [workflow](https://github.com/GoodWhite1234/SelfArk/blob/main/.github/workflows/android-emulator.yml) is intended to record model, Android release, API, build fingerprint, security patch, CPU ABI, screen dimensions and density. On a successful boot it will verify the released APK checksum, install it, launch the UI, exercise the fictional stargazing dual-time demo (April Planning versus Trial), force-stop and relaunch, and collect logs and UI XML. On API 33 and 34 the current release should reject installation due to its minimum API 35, but this rejection has not yet been observed in an emulator.

Previous Java unit/integration tests, host-side storage and backup/migration checks, and APK signing and static checks passed; those checks are separate from Android runtime validation. Android Keystore persistence, system file-picker export/import, reboot, deletion, offline fallback, OEM storage behavior, and physical-device acceptance still require tests.

## Version coverage and manufacturer scope

[Statcounter worldwide Android mobile OS-version web-usage share, November 2026](https://gs.statcounter.com/os-version-market-share/android/mobile/worldwide) reported Android 13 (10.61%), 14 (11.02%), 15 (16.24%), 16 (32.04%), and 17 (11.17%). Android 15–17 account for 59.45% and Android 13–17 for 81.08% of that sample. These are theoretical eligible version shares, not measured installation coverage, device market share, or test pass rates.

A separate unpublished Android 13+ compatibility candidate (v0.3.2-compat-test, minimum API 33) replaces API-34-only Stream.toList calls with compatible collection operations. Host tests, build, signing and static checks passed. It has not been verified on an Android emulator or physical device and is not released. The public release remains Android 15+.

Google AVDs do not emulate Samsung One UI, Xiaomi HyperOS, OPPO ColorOS, vivo firmware, or HONOR MagicOS. Manufacturer-specific compatibility must be established separately with actual manufacturer devices or authorized remote-device labs, such as [Samsung Remote Test Lab](https://developer.samsung.com/remote-test-lab) and [Xiaomi cloud testing](https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1523). No OEM-specific pass is claimed.

## Next steps

1. Install the Linux emulator runtime dependencies (including libpulse), verify the executable and KVM access, and bound log-capture commands with explicit timeouts so setup errors do not stall the job.
2. Verify available SDK image packages rather than assuming the requested API 37 image exists.
3. Run one Android 15 reference profile first, then expand the matrix once its full install and UI test succeeds.
4. Test the Android 13+ candidate on supported profiles before publishing it; use actual devices or approved remote labs for vendor firmware validation.

This report documents observed evidence and remaining work only. It does not certify device compatibility or replace physical-device testing.
