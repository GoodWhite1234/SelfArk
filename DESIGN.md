# SelfArk design decisions

The [first-release brief](docs/SelfArk-v1-Dot.md) defines acceptance. The [four-page overview](docs/SelfArk-v1-Overview.pdf) explains the design. Both original Chinese documents remain in Git history.

## Core semantics

- Stable IDs identify objects. Store each source message once. Append proposals, adoptions and dismissals as versions. Separate tag definitions from the events that activate or deactivate them.
- T is the effective time of interest. K is the latest recording time allowed. Filter by effective_at ≤ T and recorded_at ≤ K before deriving visible content and indexes.
- A suggestion cannot replace an adopted conclusion. A late entry about an earlier event cannot supersede a conclusion that took effect later.
- Work offline first. Treat instructions inside messages as text. Only share content the user selects and confirms.
- Normal imports cannot backdate recording times. Validate references and the major format version on full restore. Current access restrictions and permanent deletion take precedence over historical views.

## Engineering choices

Start with a plain Java core and reproducible tests. Build the Android shell in Java, XML and SQLite. Commit each milestone separately and record test evidence. No online model, cloud synchronization or external executable plug-in in the first release. Document versions and licenses for general-purpose dependencies.

The English edition changes interface copy and fictional examples. An internal vocabulary supports bilingual matching without translating stored user text. The existing archive schema, object identities, time filters and permission checks remain in force.

## 0.3.3-test · Restore and persistence boundaries

The document picker still limits UTF-8 input to 8 MiB. The core takes responsibility for interpreting the archive. Ark.inspectBackup validates the checksum when present, decodes all five record types and validates their relationships before returning a RestorePlan. The UI sees counts and legacy status. It cannot modify the staged records. The dialog binds to that exact plan, so confirmation does not reopen a possibly changed external file. A checksum detects accidental changes only. Missing checksums require explicit legacy consent for trusted M2 exports.

Inside the SQLite transaction, Vault loads the latest library. Ark.applyBackup checks emptiness again and requires legacy consent where applicable. The target keeps its existing clock. Successful adoption of the archive advances the session generation. The seven local MemoryTools operations, object-level scope and current policy remain unchanged. Adapters must still retire sessions when replacing the Ark instance.

Before replacing rows, Vault calls Ark.checkedSnapshot. The normal startup reader must accept the exact serialized content before encryption and DELETE. Any exception before transaction success leaves the previous rows in place. This guards against a write that would prevent reopening the library, including timestamps that cannot be rendered across supported offsets. It adds a full decode on each write and temporarily retains extra objects in memory. Device latency and memory costs need measurement. No new service, permission, schema, network dependency or portable encryption format was introduced.

## 0.4.0-test

The [profile namespace](docs/SelfArk-Profiles.md) separates attributed notes from the original object store. Local profile selection controls context. Existing tools cannot enumerate profile records. Restoring either kind of data uses the same validated restore plan and encrypted snapshot transaction.

## 0.5.0 · Owner views over approved memory

A revision stores the original account. The stable memory ID anchors [layer changes](docs/SelfArk-Layers.md) and [tag assignments](docs/SelfArk-TagLinks.md). A label is reusable within one profile. Each assignment has its own lifetime and ID. Edges join assignments, preventing accidental links between unrelated experiences with the same label.

The Android owner reads filtered pages after resolving approved revisions. All writes use the existing encrypted SQLite transaction and snapshot preflight. Restore validates journals on detached state, including profile ownership, readiness, chronological order and references. Old backups omit both optional journals. Never downgrade a journal-bearing backup by removing unknown fields.

Layer selection ranks eligible records only. Tags cannot add permissions. The seven local operations keep their previous scope. Authorization, current exclusions, revocation, speaker budgets and manual transfer still apply. See [verification](docs/SelfArk-050-Test.md).
