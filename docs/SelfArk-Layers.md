# Five ways to find a profile memory

## Design statement

Memories are organic.
They accumulate, connect and evolve over time.

Every memory preserves its original meaning.
New attributes enrich its context.
New experiences reveal where it led.

SelfArk preserves both the moments of our lives
and the paths that connect them.

记忆是有机的。
它随着时间不断积累、关联和成长。

每一条记忆都保留其最初的意义。
新的属性不断丰富它的内涵。
新的经历让我们看见它后来走向了哪里。

SelfArk 保存人生中的每一个瞬间，
也保存连接这些瞬间的成长轨迹。

## Membership

```mermaid
flowchart LR
    M[Stable memory ID] --> V[Approved revision at T and K]
    V --> D[Default memberships]
    O[Owner changes through min of T and K] --> R[Resolved view]
    D --> R
    R --> L1[L1 Identity]
    R --> L2[L2 Personality and Preferences]
    R --> L3[L3 Shared Experiences]
    R --> L4[L4 Topic Memory]
    R --> W{Inside recent window?}
    W -->|yes and included| L5[L5 Recent Memory]
```

The defaults below can be overridden independently. The optional layerJournalV1 array in selfark.profiles/1 records each change as [profile UUID, memory UUID, layer enum, inclusion boolean, UTC instant]. Replay through the earlier of T and K. The last choice for each memory and layer wins, with journal order breaking ties. An inclusion cannot extend the Recent window. A memory with no memberships remains in the unfiltered list. Changing a layer neither edits a revision nor changes its speaker, topic, core flag or authorization. Deleting a memory or profile purges its overrides.

The same approved event can appear in a shared history, under its topic and in a recent list. After a week it can leave a seven-day recent list without losing its place in the other two. The event keeps its memory ID and its revision ID.

## Local owner view

Call `profiles.browseLayers(profile, t, k, topic, window)` on the owner side. It returns a read-only list of hits, each with one entry and an immutable set of memberships. For example, a caller can show a shared timeline using the following code.

```java
var hits = profiles.browseLayers(profile, t, k, "stargazing", Duration.ofDays(7));
for (var hit : hits) {
    if (hit.layers().contains(Profiles.Layer.SHARED)) {
        showOnce(hit.entry().id(), hit.entry().text(), hit.layers());
    }
}
```

Here `showOnce` represents the caller's local renderer. One row can carry several labels. The existing category and speaker still identify whose account it is. Core status remains the owner's independent choice.

| View | Rule |
| --- | --- |
| Identity | The owner selected ROLE. |
| Style and preferences | INTERACTION, PREFERENCE or SAMPLE. A sample remains an example. |
| Shared experience | The owner selected SHARED, with the existing narrator. |
| Topic | Every profile entry has a topic. An optional search narrows the list using existing bilingual matching. |
| Recent | The effective time is within the chosen duration of the observation time. Exactly at the boundary the entry leaves this view. Zero disables this view. |

A blank local search covers all topics within one profile. A blank session request still permits only core entries. Browsing does not issue a grant. Never forward owner hits to an assistant. They include local evidence and may contain records excluded from startup.

Resolve revisions before filtering a topic. T limits when a record was effective. K limits what had been written and approved. Both are capped at the current clock. Sort the results by effective time and then recording time, newest first. A later approval never exposes a draft at an earlier K. A correction retains its lineage. An older version can be found through history. Refresh the view on changes to the library, profile, time or window. Discard old views on deletion or profile change. Reading a view leaves the archive unchanged.

## Android startup selection

The existing two-argument call keeps the original order. Android selects the layered policy for each authorized local session.

```java
var grant = profiles.authorizeStartup(profile, topic, Startup.Policy.LAYERED);
var result = Startup.begin(grant, profile, grant.session());
```

Use the existing session lifecycle for any handoff. The policy changes selection only within the approved, current and non-excluded scope. It never grants access based on recency, authorship, or a layer label.

For each speaker first reserve the first fitting eligible core identity. Then try the newest matching non-core entry that fits, using effective time followed by recording time and reverse query order on ties. Offer remaining core identities, then fill remaining space in the previous order. Emit each selected revision once in the original order and count omissions. A recent list and the latest entry for a requested topic are independent. A conversation may resume after a long pause.

This tradeoff may displace other core preferences. An oversized entry or a large identity can still prevent a topic from fitting. Both 4,096-byte limits, per-session consent, exclusions and revocation remain in force. No automatic summarization, trait inference, or cross-profile sharing are included.

## Reproduce

From the matching source root run `sh core/test.sh`. The synthetic layer test uses a clock it controls. It covers multiple memberships, time cutoffs, a revised topic, restoration, deletion, scope, speaker isolation, byte counts, overflow, opt-out and revocation. In its capacity example the original selector fits ten preferences and misses the requested event. The layered selector fits nine preferences and that event. Counts depend on the size of the serialized records.
