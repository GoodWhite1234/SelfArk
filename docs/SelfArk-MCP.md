# SelfArk and MCP

Model Context Protocol is the preferred standard for future cross-platform integration. The first release stays local. MemoryTools is a plain Java boundary with no network, vendor SDK, server or added service cost. A separate SelfArk MCP Server could eventually connect to ChatGPT and other compatible assistants with user authorization. There is no handshake, tool registration, remote authentication or external connection today.

## Seven reserved tool names

| Call | Local result |
|---|---|
| save_memory(id, title, text) | Append a suggestion to an authorized existing object and return its version ID. |
| update_memory(id, title, replacement) | Append a complete proposed revision and return its ID. Retain original messages and every earlier version. |
| search_memory(keyword, at) | Return authorized object IDs whose visible adopted title or text matches the term. |
| read_memory(id, at) | Return the adopted summary at the selected time, or an empty result. |
| get_history(id, at) | Return visible adopted summaries in ascending effective time, recording time and write order. |
| recall_at_time(id, at) | Read the adopted summary with a separate recall permission. |
| list_tags(id, at) | Return active tag IDs, groups and names for that object at the selected time. |

Summaries contain the object and version IDs, title, complete adopted text and both timestamps. These calls omit sources, suggestions and conversations. Tool search excludes aliases, tags and original messages. Both write operations use the repository clock. Neither can create an object, choose recording time, adopt or delete. Adoption requires a separate trusted local confirmation. That screen was added after M1.

## Authorization and time

The trusted host constructs MemoryTools and freezes the user-selected set of object IDs. Each call consults current policy for the requested operation and object. The host must check the user, session expiry, revocation, deletion and current restrictions. Deny by default and abort on policy failure. Direct violations throw SecurityException. Search omits unauthorized objects. Never accept policy callbacks, expanded scope, adoption instructions or raw Ark access from a request.

All reads take At(T,K) with nanosecond Instant precision. Effective time must be at or before T and recording time at or before K. Both are capped at now. For the contemporary view use K=T. To look back from today use K=now. Current restrictions take precedence. Each read grant covers its output at any time for the authorized object. read_memory and recall_at_time can return the same content. Do not grant read_memory for today-only access. Refuse any request requiring finer time, version or excerpt limits than the current object-level model supports.

Deleting or restoring data invalidates prior grants on the same Ark instance. A host replacing an instance must revoke old sessions. Before exposing remote tools, implement finer grants, concurrent revocation handling across calls and a final authorization check before delivery.
