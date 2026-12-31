# Changelog

## 0.5.0-test · acceptance complete; publication pending · 2026-12-31

- Add five owner-controlled memory layers, recent windows, exact multi-tag filters and historical views.
- Connect specific tag assignments with LEADS_TO. Inspect direct and indirect paths, trace them backwards and withdraw links.
- Reserve startup capacity for eligible identity and topic records. Keep graph metadata out of session handoffs.
- Add a separate Android application and a tested-artifact workflow. The same signed APK passed Android 13–16 reference-emulator acceptance, including the system picker backup/restore round trip. API 35 first-run UI assertion failed but an identical rerun passed; API 37 image was unavailable. See the verification report. Public APK publication was blocked at release-tag creation by GitHub HTTP 403; the tested artifact remains in CI.

## Licensing update · 2026-12-30

- The project founder approved the MIT License for the current development source and future SelfArk releases. Previously published versions through v0.4.1-test remain under their original Apache-2.0 terms; their tags and license notices are unchanged.


## 0.4.2 (Unreleased) — AI Voice Memory

Planned next milestone: voice is a central part of how people recognize a familiar AI before mature virtual avatars are available. Preserve short, user-authorized voice samples from the AI itself, preferably lossless PCM/WAV, with optional MP3 or other interoperable formats; use only recordings the user has rights to retain. Keep samples private, encrypted locally, associated with a stable AI profile, and record source, time and version. The owner controls review, deletion and selective export. Add descriptive tags for speaking rate, pitch, timbre, intonation, pauses, language, and expression style to support future voice continuity and comparison. No automatic recording, upload, paid service, or guarantee of exact voice reproduction; implementation and validation remain pending. Virtual avatar memory will be a later milestone.


## 0.4.1-test

- Add local session preparation with per-profile opt-out, per-session consent and separate AI and human budgets.
- Preserve AI wording through append-only observations. Allow approval, exclusion, manual JSON handoff and deletion.
- Read older profile backups with default settings. Add a separate Android package and pinned emulator workflow.

## 0.4.0-test · 2026-12-30

- Add independent profiles, three memory categories, attributed drafts and explicit approval.
- Preserve revisions and compare past knowledge with later entries. Select approved core and topic notes for revocable local preview and Markdown export.
- Store profile records in a validated archive extension. Preserve legacy restore and existing tool scope.
- Separate Android 13+ package with a two-profile fictional restore exercise and a pinned APK workflow option.

## 0.3.1-test · English edition

- English interface, samples, documentation, architecture overview and test messages. Chinese input and offline classification remain available. Matching vocabulary supports bilingual search.
- The separate Android 15+ test package app.selfark.en leaves M2 and M3 installed. No archive schema change. Device acceptance remains open.

## v0.3-test · Public preview

- M1–M3 host tests and APK static checks passed. The early preview is open for feedback using fictional data. Physical-device testing remains incomplete.
- The project founder approved the Apache License 2.0.

## 2026-12-28 · M3 testing milestone

- Added full JSON backup, restore to an empty library, M2 migration, unknown extension preservation, deletion and reset. Regression tests covered atomic rejection, expired grants and shared messages.
- The standalone Android 15+ 0.3-test APK (app.selfark.m3) passed compilation, signing and static checks. Device acceptance and stable release were pending.
- Updated the migration and deletion design and release checklist. Portable encrypted .selfark backups remain reserved.

## 2026-12-28 · M1 and M2 testing milestones

- M1 passed tests for five record types, dual-time queries, T01–T08 and seven MCP access boundaries. Rollback point 938af47.
- M2 introduced four Android entry points, AES-256-GCM with Android Keystore, offline classification, excerpt sharing and export. Independent JVM and desktop SQLite regressions passed. A signed Android 15+ APK was delivered for testing. Device startup, system sharing, encrypted Android storage and backup behavior remained unverified. No stable release.
- See [data ownership](docs/SelfArk-Data-Control.md) and [MCP](docs/SelfArk-MCP.md).

## 2026-12-27 · Initial development

- Established M1–M3 acceptance milestones and privacy boundaries. Core, APK and release acceptance were pending.
