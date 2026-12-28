# SelfArk backup, migration and deletion

## Move a fictional sample between Android builds

1. Keep the original app and its data. In M2 or M3, open **My library → Export full library as JSON** (labels translated here). Choose a trusted independent local directory and retain the original file. A third-party cloud document provider may upload it.
2. Install SelfArk English (app.selfark.en, Android 15+) separately. The older M3 package is app.selfark.m3. Leave both earlier apps installed. In the new empty library choose **My library → Restore JSON to empty library** and select the backup in the system picker. This preview rejects files over 8 MiB. Do not erase existing data to make room for an import.
3. M2 files lack a checksum. Confirm a legacy restore only for a trusted original you controlled. The M3 checksum cannot prove provenance. Keep it intact. Conversation files are ineligible for restore.
4. Compare IDs, original messages, tags and historical results, then export a fresh JSON copy. Restoring preserves Chinese text and other stored values. Uninstallation removes that app’s key and local library. Move data through exports. Copying the encrypted database does not transfer the key. You manage external files separately.
5. In **Find memories → a memory → View sources and select excerpts**, check the messages to include, set a character limit and preview. UTF-8 Markdown contains exactly the preview, truncated to the total limit. It includes the chosen title, T/K, adopted version number, conclusion, selected source IDs and messages. Use a safe plain text viewer for untrusted input. Markdown is for reading. Full JSON includes suggestions and all original messages.

## Read the format independently

The UTF-8 JSON root requires schema `selfark.archive/1`. Collections are arrays. Field names are case sensitive. IDs are locally generated UUIDs. References use IDs. The global write sequence has a high-water mark in the root seq field. Deletion can leave gaps. Instant timestamps are ISO 8601 UTC. Source occurredAt is a ZonedDateTime with offset and optional bracketed zone, or null when unknown. This format is separate from `selfark.conversation/1`.

| Collection | Fields per record |
|---|---|
| objects | id, kind, createdAt, seq |
| sources | id, provider, requestId, messageId, speaker, rawText, occurredAt, recordedAt, seq |
| versions | id, objectId, seq, number, action, targetId, title, aliases, text, reason, sourceRefs, effectiveAt, recordedAt |
| tags | id, group, name, parentId |
| events | id, objectId, tagId, on, effectiveAt, recordedAt, seq, sourceRef |

- aliases and sourceRefs are arrays of strings. ADOPT numbers begin at 1 per object. PROPOSE and DISMISS use 0. targetId can be null. A dismissal must identify an existing suggestion on the same object. The on field is boolean. Keep optional source metadata, parent tag and event source fields with null when absent. Each original is stored as a message without splitting sentences.
- Filter versions and tag events by effectiveAt ≤ T and recordedAt ≤ K, then take the last adoption or operation in effectiveAt, recordedAt, seq order. Use occurredAt for sources, falling back to recordedAt when unknown. Current restrictions still apply to historical reads.
- extensions is an object. Preserve unknown namespaces and their JSON values, including decimals, nested objects, arrays and nulls. Treat them as opaque. Whitespace and escape spelling can change. Parsing allows depth 0 at the root through 16. Reject duplicate keys and invalid surrogate pairs.
- M3 adds sha256. Omit that field, use compact JSON in the original key and array order, compute SHA-256 over UTF-8 bytes, then use standard padded Base64. The encoder in core/Json.java backslash-escapes double quotes and backslashes. Control characters and surrogate pairs use lowercase four-digit Unicode escapes per UTF-16 unit. Reordering keys may invalidate a checksum. The check detects accidental changes and provides no authenticity guarantee. M2 recovery validates structure and relationships but cannot detect every change to a valid value.
- Validate a complete temporary library before copying records into an empty one. Check collections, fields, unique IDs, sequence, references, version numbers, suggestion state and tag cycles. Android re-encrypts under the destination key inside a transaction. No source device key is imported. Merging into a nonempty library is forbidden. Standard JSON readers can inspect the plaintext independently.
- Deleting one object removes its versions, tag events, exclusive messages and unused direct tags. Keep shared messages and required parents. Unknown extensions might contain copies. Cancel or explicitly consent to erase all extension data before deleting. Clearing the entire library requires separate confirmation and also removes orphan sources and extensions. Deletion or restore invalidates existing MemoryTools grants on that Ark instance. A host replacing the instance must revoke old sessions and discard old views. External copies and shares survive. Physical media erasure has not been verified.
- The .selfark extension remains reserved. Future portable recovery credentials should be user-controlled and independent of the device key. Current plaintext backups contain neither passwords nor device keys.
