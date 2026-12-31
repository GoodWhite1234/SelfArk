# Memory tags and LEADS_TO

The 0.5.0 candidate adds local owner controls in Android. The seven external tool contracts and manual handoff formats are unchanged. Ordinary conversations retain their existing object tags. Each profile has a separate label dictionary and event journal.

## What a link means

A memory can carry any number of owner-supplied labels, and many memories may use one label. A mark identifies a particular time a label was attached to one memory. Following a label across every memory with the same name would connect unrelated experiences. Link the marks instead.

Suppose memory A carries Exercise and Daily life. Memory B carries Fitness, explicitly linked from Exercise on A. On memory C, the owner links Bodybuilding and Aesthetics from Fitness on B. A now shows one direct development and two more through B. Daily life and another memory about Exercise have no links. Nothing in the original text or revision changes. A link records a development identified by the owner. It makes no prediction or claim of physical causation.

```mermaid
flowchart LR
    A1["M01 · Exercise"] -->|LEADS_TO| B1["M02 · Fitness"]
    B1 -->|LEADS_TO| C1["M03 · Bodybuilding"]
    B1 -->|LEADS_TO| C2["M03 · Aesthetics"]
    A2["M01 · Daily life"]
    D1["M04 · Exercise"]
```

The Android owner chooses one origin mark. Original Tags belong to the selected memory. Direct Developments are one hop away. Indirect Developments take two or more hops. A direct edge takes display priority over a longer route to the same mark. With hindsight, later confirmed paths are visible from the historical roots. A subsequent unlink also takes effect at the later knowledge cutoff. As Known Then uses the same timestamp for both cutoffs.

Use linkMarks to confirm a concrete pair. The Android trace calls fromMark for only the chosen origin and leadingToMark for only the chosen destination. The separate reverse label filter combines origins across matching destination marks. These operations never write an inferred edge. Journal order is a strict topological order. A back edge is rejected even when it would not yet close a cycle. Reattach an intentionally new occurrence on the later memory when appropriate.

## Write and read

All methods below run under the Profiles lock. p is the profile ID. Pass stable memory IDs to changeTags, develop and outcomes. Only approve takes a revision ID. A predecessor is the ID of an active Mark, never the ID of a label. One set of selected source marks is applied to every label in the same develop request. Submit independent labels separately.

```java
repo.approve(p, revisionA, List.of("Exercise", "Daily life"), List.of());
var rows = repo.browseTagged(p, t, k, "", Duration.ofDays(7),
                             List.of("Exercise"), ProfileTags.Match.ALL);
var exercise = rows.stream()
    .filter(row -> row.hit().entry().id().equals(memoryA))
    .flatMap(row -> row.marks().stream())
    .filter(mark -> mark.label().name().equals("Exercise"))
    .findFirst().orElseThrow();
repo.approve(p, revisionB, List.of("Fitness"), List.of(exercise.id()));
// Obtain fitnessOnB from a fresh selection for memoryB.
repo.develop(p, memoryC, List.of("Bodybuilding", "Aesthetics"), List.of(fitnessOnB.id()));
var paths = repo.outcomes(p, memoryA, earlier, now);
var origins = repo.leadingTo(p, "Bodybuilding", earlier, now);
```

- approve can accept direct labels at approval time for an already effective revision. For future records use regular approval, then tag once visible.
- changeTags adds or withdraws labels on the approved memory. Overlapping additions and removals are rejected as one batch. Repeated operations are idempotent. Unrelated content revisions preserve the stable memory ID.
- Labels are free text. The first display spelling wins after trimming outer whitespace. Matching uses locale-independent lowercase and Unicode NFC. C# and C++ stay distinct. Empty strings, internal ISO controls and invalid Unicode are rejected. No inference or synonym expansion occurs.
- develop creates missing labels and marks, then records the confirmed links in one locked change. Edges point from earlier to later marks in journal order, including time ties. Cycles, self-links and foreign marks fail validation. Existing marks may be linked later if they meet this ordering rule. A backwards clock must catch up with the last event in the profile before another write.
- browseTagged combines layer hits with direct marks only. ALL means intersection and ANY means union. An empty query lists all visible approved memories in the profile once. A tag is orthogonal to the speaker, layer, core flag and topic.
- outcomes returns a shortest confirmed trail per origin and destination mark. hops distinguishes direct and indirect developments. path() materializes the marks. linkedAt is the latest edge confirmation on that path. T selects origin marks. K selects developments known at the time of review. Use T = K to reconstruct the view then, or set K later for hindsight. Upper bounds are capped at the device clock.
- leadingTo walks the reverse graph and deduplicates qualifying memory IDs. Direct label search remains separate. tagHistory returns journal entries touching the chosen memory through the earlier cutoff.
- unlink withdraws a direct link only. Other paths survive. A withdrawn mark stops all paths through it. Reapplying the same word creates a fresh mark without restoring old links. Deleting a memory removes its journal entries, incident edges and unused labels. Removing a profile drops its journal.
- Tags never expand access. Successful edits revoke active grants. Labels, edges and evidence stay out of the startup payload and the selected Markdown handoff. A complete backup contains them in plain text.

## Archive and scaling

The optional field under extensions / selfark.profiles/1 is tagJournalV1. Keys are profile UUIDs. Each value holds labels and events arrays. A label row is [label UUID, display name]. Event rows follow this layout.

| Operation | UTC instant | a | b | c |
| --- | --- | --- | --- | --- |
| ADD | assignment time | new mark UUID | memory UUID | label UUID |
| REMOVE | withdrawal time | mark UUID | empty string | empty string |
| LEADS_TO | confirmation time | earlier mark UUID | later mark UUID | empty string |
| UNLINK | withdrawal time | earlier mark UUID | later mark UUID | empty string |

Journal order resolves equal timestamps. The reader replays each profile into temporary state and verifies references, visibility, operations and order before adoption. No derived label or path is persisted. Older profiles with no journal retain the original encoding. A 0.4.1 reader without this extension rejects tagged archives. Keep the original backup for rollback.

The current state uses lookup maps per memory and normalized spelling. Earlier reads replay a journal prefix. A breadth-first traversal costs O(V + E) per selected root over the active graph, plus history replay when requested. Reverse lookup is a multi-source traversal. This traversal avoids materializing transitive links or every possible path. The UI pages results in groups of 12. Each label is limited to 512 UTF-16 units after trimming to bound normalization work. There is no fixed tag count. RAM, storage and the Android test app's 8 MiB restore limit still apply.

## Verification

Run `sh core/test.sh` at the source root with OpenJDK 21 and Python 3 with SQLite. The source and bytecode target is Java 17. The synthetic ProfileTagsTest covers branching, convergence, history, unrelated marks, withdrawals, rejected batches, archival validation and a 10,000-label round trip. Android SDK, emulator and device tests are outside these JVM results.
