# SelfArk release readiness

## Changes

0.3-test added legacy JSON restore, checksums for new backups, preservation of unknown extensions, deletion and shared-source handling. M3 uses a separate application ID to protect M2 test data. The English edition adds a third independent ID. No accounts, network permissions, new runtime dependencies or MCP server. Test only with fictional data. Historical reports describe each milestone. See the migration guide and English report for current behavior.

## Dependencies and licensing

| Component and tested version | Use | License and distribution |
|---|---|---|
| Debian OpenJDK 21.0.13.1 | Java 17 source and target, JVM tests, keytool | GPL-2.0 with Classpath Exception. JDK excluded. |
| Android Platform API 35, Build Tools 35.0.0, D8 8.6.2-dev | SDK, resources, DEX, signing and verification | Android SDK terms and component notices. Tools excluded. Review generated code and notices before release. |
| Android SQLite, Keystore and JCA | Device storage and keys | Supplied by the OS. Versions vary. No separate library bundled. |
| CPython 3.12.16 and SQLite 3.55.0 | Host restart tests | PSF-2.0 and public domain, respectively. |
| Git 2.56.1 and Info-ZIP 3.0 | History audit and packaging | GPL-2.0 and Info-ZIP license. Tools excluded. |

The original evaluation favored Apache-2.0 for cross-platform integration and explicit patent terms, with MIT and GPL-3.0 considered for simplicity and reciprocal source availability respectively. On 2026-12-28 the founder approved Apache-2.0 and an early public preview. Physical-device acceptance remains outstanding.

## Checklist

- [x] Local history, synthetic samples, JVM regressions, cross-version migration and APK static checks.
- [x] Separate package IDs, automatic backup and cleartext traffic disabled, no INTERNET permission. Temporary signing material is removed at exit and excluded from Git and source archives.
- [ ] Test installation, startup, restart, screenshot protection, cloud exclusions and device transfer on Android 15+. Verify Keystore failures preserve the library.
- [ ] Verify both inputs, suggestions, corrections, sending and cancellation, SAF import and export, damaged and oversized files, full storage, forced termination, reopen after deletion and coexistence of M2, M3 and English builds. Preserve evidence using fictional data only.
- [ ] Measure main-thread time and peak memory on larger libraries. Replace legacy Activity callbacks and test device compatibility. Improve multi-object linking, vocabulary editing and sentence selection.
- [x] Public preview preflight checked repository files, README, release notes, third-party notices and known history. No personal chats, databases, backups, credentials, private keys, personal configuration or local history bundles were found in the release tree.
- [x] Founder approval for Apache-2.0 and the public preview.
- [ ] Final package ID, long-term signing and upgrade strategy. Never use test signatures in production. Device acceptance is incomplete. Use only fictional data.
