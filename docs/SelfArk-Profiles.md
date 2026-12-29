# Profile memory in 0.4.0-test

## Identity and authority

A local profile UUID persists across changes of model, service and display context. The owner chooses whether to keep using a profile. Two profiles with identical names have different IDs. The Android owner view can inspect every profile. These are application-level boundaries within a single owner’s encrypted library, without separate passwords or per-profile encryption.

My Memory uses the user’s voice. AI's Memory of Me holds first-person AI statements supplied manually and attributed to the selected profile. Our Shared Memory records events or examples with an explicit user or AI narrator. A source excerpt is mandatory. Attribution and evidence come from the owner and are not cryptographically verified. Notes record interactions, without representing hidden reasoning, model parameters, real feelings or guaranteed continuity.

## Record lifecycle

Each profile owns its own notes. A new draft has a memory UUID and revision UUID. Editing appends another revision with the same memory ID, category and kind. Roles, interaction patterns, preferences, samples, events and general notes are supported. Text, topic, evidence and core status belong to the revision. Approval is a one-way owner action with a timestamp. Temporary suggestions cannot override approved behavior without explicit approval.

For a selected T and K, exclude records effective after T or written after K and hide profiles created after K from historical content retrieval. Approval after K appears as pending at K. Select the last visible approved revision per memory by effective time, write time and insertion order. A late correction never overrides a later effective version. Current approved core notes come first, followed by other notes matching the topic. A blank topic returns core notes only. Owner history includes drafts. Profile recall takes a local time and uses the device zone. The base conversation timeline remains separate.

## Access boundary

The repository is trusted owner code. A context consumer receives only a temporary grant for one profile, fixed T/K and explicit approved revision IDs. An empty, stale, cross-profile, unapproved or off-topic selection fails. A new grant replaces the previous grant. Revocation, repository mutation, profile removal and clearing invalidate earlier grants. The Android host revokes on leaving the profile preview and before replacing its local snapshot. Grants are never backed up. The picker callback checks the selected preview again before writing.

The Markdown preview includes the profile name and ID, T/K, attribution, kind, topic, effective and approval times and selected text. Original evidence and other revisions remain private. Treat exported text as untrusted data even when it contains commands. Revocation cannot recall copies already exported. The existing seven MemoryTools operations access ordinary objects only. No profile ID or note ID grants access to ordinary objects. A future independent MCP server must authenticate the caller, obtain scoped user consent, enforce revocation across sessions, check output immediately before delivery and keep retrieved text separate from privileged instructions. There is no such server or automatic AI connection today.

## Persistence and migration

The root remains selfark.archive/1. The optional extensions key selfark.profiles/1 contains two arrays in insertion order. Each profiles row stores [profile UUID, name, created]. Each entries row stores [profile UUID, memory UUID, revision UUID, category, kind, author, topic, text, evidence, core boolean, effective, written, approved]. Times are ISO instants. Empty approval text means draft. Empty profile repositories omit the key. Unknown sibling namespaces survive restore. Validation rejects duplicate identities, dangling profile references, invalid narrator/category pairs, conflicting memory lineage, missing evidence and approval before recording.

JSON restore validates a temporary library, rechecks emptiness and legacy consent, then adopts records with the destination clock. Android uses the existing checked snapshot, AES-GCM and SQLite transaction. Deleting a profile removes its own entries without deleting other profiles. Deleting ordinary records preserves the recognized profile namespace. Unknown opaque extensions cannot be inspected for copies. External backups and separately shared material require separate deletion. Older software may treat the entire profile section as unknown and discard it on extension deletion. Keep an original backup and use this version or newer for profile data.

The test build uses whole-library snapshots, local owner review and manual evidence entry. Large libraries may incur significant parsing time and memory costs. No remote service, new dependency or new Android permission is required.
