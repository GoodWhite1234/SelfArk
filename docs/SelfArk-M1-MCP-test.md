# M1 interface increment test report

The local m1-mcp branch inherited e99e8cc and retained the original m1 snapshot. OpenJDK 21.0.13.1 with Java 17 source and target. Dependencies and licenses were unchanged from [M1](SelfArk-M1.md). Running `sh core/test.sh` launched ArkTest and MemoryToolsTest in separate JVMs with synthetic data. T01–T08 ran in the core. Interface tests covered March, both April views and June. The first incremental run passed.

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
```

A simulated local policy exercised same-name objects outside scope, external scope mutation, independent grants, revocation, exclusion of suggestions and originals from tool search, and unchanged source and history records after proposals. Concurrent revocation, real identity, MCP servers and clients, Android, persistence and M2 were outside that test. Only core and docs changes were intended for synchronization. The historical bundle stayed local and the remote README remained untouched.
