# SelfArk M2 test delivery

Historical report. Source and APK awaited acceptance. No phone result was claimed. Remote M1 reference 938af47c7859989cbe0cb85bdc97edeaf510a20a was for coordination only. Local m2 inherited 7249367 and retained m1 and m1-mcp. The task did not log in, push, overwrite the homepage or start M3.

## Reproduce at M2

Run at the project root with ANDROID_HOME pointing to the SDK. The offline build produced SelfArk-M2.apk. A temporary signing key existed only in the build directory. Different signatures prevent guaranteed in-place updates. No production signature was used.

```sh
sh core/test.sh
bash android/build.sh
bash android/check.sh
```

Debian OpenJDK 21.0.13.1 supplied the compiler module, runtime and keytool (GPL-2.0 plus Classpath Exception), targeting Java 17. Android SDK Platform 35 and Build Tools 35.0.0 supplied the API, aapt2, D8, zipalign, apksigner and aapt under SDK terms and notices. Tools were excluded from distribution. Python 3.12.16 (PSF-2.0) and SQLite 3.55.0 (public domain) were host-only. Info-ZIP 3.0 packaged the files under its own license. No new service or third-party app dependency.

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
Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): false
Verified using v3 scheme (APK Signature Scheme v3): true
Verified using v3.1 scheme (APK Signature Scheme v3.1): false
Verified using v4 scheme (APK Signature Scheme v4): false
Verified for SourceStamp: false
Number of signers: 1
      A: android:allowBackup(0x01010280)=(type 0x12)0x0
      A: android:fullBackupContent(0x010104eb)=(type 0x12)0x0
      A: android:usesCleartextTraffic(0x010104ec)=(type 0x12)0x0
      A: android:dataExtractionRules(0x0101063e)=@0x7f030000
        A: android:name(0x01010003)="selfark.Main" (Raw: "selfark.Main")
Lselfark/Main;
PASS APK signature, alignment, no permission requests, backup flags, launcher
c33588bacadc77c0a9345a7b36713390a4adb404f08d3808ce8f728a7c6ef9fd  SelfArk-M2.apk
```

- A01 inherited name collision, alias, source and topic tests. The UI supports term intersections and selection from one object. Taps remained unverified.
- A02 recognized both E1 topics, lunar phases, database indexes, poetry and unclassified input. Reclassification is pure and manual choices persist independently. Sixteen domains and ten content types ship locally. Custom tags are supported. The full vocabulary editor, linking multiple objects per import and automatic sentence splitting were pending.
- A03 passed T01–T08 and the Android demo Sample after desktop SQLite reopen. JVM tests covered March isolation, suggestions, dismissal, ordering and corrections. No search cache. History is read-only.
- A04 used the shared parser and writer for E1 structured data and E2 text. A local Java receiver checked a 300-character March preview and zero deliveries on cancellation. Android receiving, document picker, share sheet and recipient apps were unverified.
- A05 checked stable requests, conflicts, blanks, bare links, damage, unknown roles, ties, time zones, authentication failures and SQLite rollback. A pipe carried a random temporary key. Only ciphertext persisted between JVMs. Five plaintext probes were absent from the database. No Android Keystore or SQLiteOpenHelper ran. Device restart, system backup, keyboards and logs remained unchecked. A06 and production release were pending.
- Ark.java gained internal snapshots and tag access. Existing regressions, MobileTest and RestartTest covered these changes. core/test.sh ran tests sequentially. The two new tests and restart.py covered Flow, Json, Seal and Sample. MemoryTools and original tests were unchanged.

## Build issues

D8 8.6.2-dev warned about --min-api 35. DEX generation used 34 and the manifest still required and targeted 35. Record rewriting removed expected reflection metadata, so explicit field encoding replaced reflection and passed retests. javac --system none could not locate java.lang. JDK compilation resumed with android.jar on the classpath. SDK checks covered Stream.toList, readNBytes, strip and isBlank. Legacy Activity callbacks produced a warning. No adb, emulator or /dev/kvm. Signing and static checks could not establish startup, installation, screenshots, recording, touch behavior, SAF round trips or device privacy.

## Device steps still required

1. On Android 15+, try the stargazing demo. In Timeline compare April 2026 with hindsight off and on. Check V2, Planning versus Trial and the Polaris suggestion. Go to March, check only V1’s message, cancel once and then confirm to a local receiver.
2. Exit the demo. Import android/samples/sky-001.json. Check both topics and enter “How to teach a stargazing lesson,” alias “Star chart class” and “Explain the star chart first, then find the Big Dipper.” Explicitly adopt it. Paste sky-002.txt, link the original ID and adopt the revision. Normal imports use the real write time. The demo has an independent simulated clock.
3. Find the memory. Add, adopt or dismiss suggestions. Uncheck Planning and add Trial, checking the late-entry marker. Restart and compare records. Export plaintext JSON through My library and preview Markdown from selected passages. Choose a local destination. M2 did not support external restore.
