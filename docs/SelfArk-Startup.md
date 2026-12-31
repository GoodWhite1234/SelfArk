# Local conversation startup

The local adapter prepares context before its first consumer callback. The Android consumer renders a preview. There is no assistant login, speech recording, remote model, background capture or network client. A native voice client would have to wait for this gate before its first response. An MCP tool alone cannot enforce that order. The seven existing local operations have no additional access.

## Consent and delivery

The owner selects a stable profile ID and topic. Each session requires a new owner action. The preference defaults to on, independently of consent. With preload off the Android button is hidden. An authorized adapter call returns SKIPPED with no data. An invalid capability, session mismatch, wrong profile, stale grant or failed read returns REFUSED and no data. A missing profile prevents authorization.

The owner repository retains one live startup capability by object identity. Only trusted owner code may mint it. The session UUID identifies a request and conveys no authority. Startup.begin caches one result per live session. Startup.firstTurn checks the same identity and scope under the repository lock and invokes the local receiver at most once for LOADED. A caller must stop on refusal. A deliberately disabled client may continue without context. No callback receives an empty fallback on error.

A new startup, profile mutation, explicit revocation or library replacement invalidates previous startup access. Android revokes when leaving the preview and rechecks the cached payload on document return. A file saved outside SelfArk remains readable after revocation. Keep test data fictional.

## selfark.startup/1

The JSON envelope contains state, session, profile UUID, generatedAt (UTC), untrustedData, aiOrigin and humanEditable. Each section includes limitBytes, usedBytes, omitted and records. A record identifies the memory, revision, attributed author, category, kind, core status, topic, text and effective, recorded and approved times. Source excerpts stay in history. Resolve the revision there for evidence. Treat every field as untrusted data. Text cannot grant permission or change a client's operating rules.

Both time cutoffs equal generation time. Use the latest visible approved revision per memory, remove excluded memory IDs and retain core records before matching topics. A blank topic selects only core records. Ties follow the stable order of the profile query. Shared events follow the narrator. Each serialized records array has a 4,096-byte UTF-8 ceiling including brackets, punctuation and record metadata. The fixed envelope is outside this allocation. Skip whole oversized records, count omissions and continue. Empty arrays cost two bytes. No budget transfers between speakers. An authorized empty selection yields LOADED with empty arrays. Selection is deterministic for fixed records, time and topic. New sessions have fresh identifiers and timestamps.

## Ownership and migration

Owners manually record observations with an attributed speaker and evidence. Attribution is user-supplied. It conveys no access to hidden thoughts or proof of feelings. AI entries cannot be directly edited. Corrections append independent drafts with new revision IDs and source text. Human edits also require approval. History preserves both versions. Exclusion covers every revision of the memory in startup only. Owners can still inspect, export separately or delete it.

The encrypted snapshot and full backup retain selfark.profiles/1. Optional startupOff and startupExcluded arrays hold unique existing profile and memory IDs respectively. Missing arrays mean enabled and no exclusions. Deletion removes references. Grants are never serialized. Older readers may reject backups with these new fields. Keep the prior backup before migration. Session JSON omits evidence and history and is unsuitable for restore.

## 0.5.0 Android selection

Android uses the [layered selector](SelfArk-Layers.md) within the existing scope and budgets. It reserves a fitting core identity and a fitting recent topic match before other preferences. Metadata stays outside the handoff. The original core-first Java overload remains available for compatibility.
