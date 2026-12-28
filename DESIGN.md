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
