# SelfArk · i · M1 acceptance record

Based on sections 4, 7 and 8 of the brief and all four overview pages. The original delivery contained only additions. Private HTTPS access required authentication, so the developer used the independent m1 branch without cloning or pushing. Synchronization reference e6db12975090ea8d9db35b395af176bd37b28205. Run `sh core/test.sh` from the extracted root. Failed assertions exit nonzero. The original audit package supported `git clone history.bundle audit`. The initial integration included core/Ark.java, core/ArkTest.java, core/test.sh and this report. Preserve existing files and keep history bundles out of the repository.

## Implementation

The plain Java in-memory repository owns the clock and uses UUIDs. Each source is one message with ZonedDateTime. Unknown occurrence time falls back to recording time. Validate whole tag batches and commit under lock. Titles and aliases come from the selected adoption. Filter by both clocks, then sort by effective time, recording time and sequence. The last history entry is current. Suggestions are separate. Calendar selections end one nanosecond before the next local period and stop at now. No cache. E1 links both topics explicitly. Both E4 changes are hidden in April’s contemporary view and visible in hindsight. Every T01–T08 row asserts both topics remain active.

Debian OpenJDK 21.0.13.1 (GPL-2.0 plus Classpath Exception) supplied java.base and jdk.compiler. No third-party runtime dependencies. Git 2.56.1 (GPL-2.0) recorded and packaged changes. Licensing was undecided during M1. Android API 35 android.jar and Build Tools 35.0.0 aapt2 were present but neither linked nor redistributed. No javac, Gradle, Maven, sdkmanager, adb or emulator on PATH. No /dev/kvm. Android builds, installation, emulation, physical devices and a Java 17 runtime were unverified.

## Failures and retest

Ark.java was missing in the first test-first run. The compiler lacked ct.sym, so --release 17 failed. Switching to -source 17 -target 17 left the Java 17 API set unverified. The unknown test added in b64cd22 looked for the April backfill V6 in June’s current V4. Commit a5b623e corrected the assertion to find the version in history without changing core logic.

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
```

At M1 only the in-memory core and fictional data were verified. UI, persistence, import deduplication, automatic classification, share output, restore and deletion were still pending. A01–A06 had no end-to-end acceptance. No release at that point.
