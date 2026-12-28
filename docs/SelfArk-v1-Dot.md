# SelfArk

**First-release architecture and development brief for Dot · 2026-12-27**

Use the English name SelfArk. “Ark” refers to a vessel that carries and preserves what matters. Internal codename `i`. Suggested repository name `SelfArk`. This brief defines development and acceptance for the first release.

> **Instructions for Dot at kickoff**
>
> Build SelfArk from scratch in an independent workspace using this document. Keep the project moving, break the work down, assign coding tasks to Codex when available, run tests, check deliverables and fix problems. I will make product decisions, try the software and provide feedback. Begin with M1 in section 8. Once it works, proceed through M2 and M3 and deliver an Android build I can try. If a project already has the same name, verify its identity before touching it. Never overwrite unrelated work. Deliver working software alongside the design. This brief stands alone. You do not need my other conversations, private files or accounts.

## 1. What we want to build

I have discussed the same question with different AI assistants. I want to keep those conversations on my phone. When I return to the question, I want to see the conclusion I currently accept first. Then I want to explore my earlier thinking, revisions and original words, one layer at a time. If I turn back the clock, I want to see what I already knew and how I thought about it that day.

**The first release must demonstrate a complete look back.** Link two conversations to the same knowledge item. In the second, I change my mind. A month later, I record something that happened earlier. Choose a day in the past and answer two questions separately. “What was in my library at the time?” and “Looking back today, what happened that day?” Hand the selected result to another AI without including anything else.

### Independent development agreement for the first release

1. Use only the founder’s requirements and the design in this brief. Give the coding task a clean context with this document, SelfArk’s own project files and synthetic examples. Before the first release, do not search for, browse or compare similar products. Do not use their source code, screens, prompts, data structures, icons or copy.
2. General-purpose languages, platform documentation, SDKs and basic libraries are allowed. Write the application logic, interface and tests independently. Record dependencies, versions, purposes, licenses and design trade-offs. Maintain a concise DESIGN.md and commit history distinguishing original requirements from engineering decisions.
3. Finish and release our first version first. The founder will decide at that point whether to research other implementations for the second release. Keep competitive research off the first-release backlog.
4. Source, portable formats and fictional examples are intended for publication. Users always control their actual memories. This original brief authorizes development and release preparation only. Public pushes, starting services and spending money require separate authorization. Once explicit publication approval exists, use the specified repository and license.

## 2. First-release boundaries

| Product decision | Required outcome |
|---|---|
| One object, many routes | Each knowledge item has one stable ID. Find it by title, aliases or several tags. Changing a tag never moves the original text. |
| Separate original words and interpretation | Keep original text. Follow a conclusion back to its source sentence. Preserve suggestions, adopted conclusions and reasons for revisions. |
| Time-aware tags and versions | Default to the present. Trace changes backward, follow development forward or revisit a year, month or day. Record older events later without losing earlier records. |
| Several AI assistants, one library | One local write entry point, one conversation exchange format and one user-controlled reading path. |
| Start with knowledge and allow other domains | Make knowledge classification work first. Represent skills, memories, feelings and relationships as configurable types or tags. |
| Portable data | Work offline, export readable text and complete backups, and restore without loss into an empty library. |

**Defer judgments about authorship.** Do not decide whether an idea is original, borrowed or adapted. Record only the source and speaker actually supplied. Leave unknown values empty. Defer personality imitation, emotion inference, importance scoring, relationship graphs, vector services, cloud sync and a dynamic plug-in marketplace. A digital counterpart is a long-term aspiration.

**Start with Android.** The original first-release plan specified a Chinese interface, Java, XML and a private local SQLite database. The English edition translates the interface. Keep the core in plain Java so tests run independently on the JVM. Use a modular single application and add adapters as needed. Engineering choices may change if data meaning and acceptance outcomes remain intact. Document the reasoning.

## 3. From a conversation to a traceable memory

```mermaid
flowchart TD
    A[Paste text or use system sharing] --> C[Unified import and duplicate checks]
    B[Conversation exchange file] --> C
    C --> D[Save the source and suggest categories]
    D --> E[Review objects and suggested conclusions]
    E --> F[Local memory library]
    F --> G[Read under time and permission limits]
    G --> H[Search and timeline]
    G --> I[Preview and share with another AI]
```

| Module | Responsibilities | Boundary |
|---|---|---|
| Import adapter | Accept pasted text, text shared through Android, UTF-8 text or agreed JSON. | Identify links and ask for the body. Never imply that the full text was retrieved. |
| Classifier | Identify themes, match existing objects and suggest titles, summaries and tags. | It cannot decide what users believe or overwrite confirmed content. |
| Memory core | Create objects, append versions, toggle tags, detect duplicates and run time queries. | Centralize read and write rules independently of any AI provider. |
| Local repository | Transactional writes, indexes, migrations, full import and export. | Search indexes can be rebuilt. External programs must not manipulate the database file directly. |
| Reading and sharing | Current view, backward tracing, forward development, historical views and selected previews. | Apply the same time conditions and access scope at every exit. |

### Four entry points users see

- **Capture a conversation.** Accept a conversation, save the source automatically and suggest classifications. Clearly matched topics may be filed directly, with user correction or undo. One import can link to several objects while storing the original text once.
- **Find memories.** Search titles, aliases, keywords or tag intersections. Opening an object first shows the adopted conclusion, active tags and last change at the selected instant. Suggestions appear separately. Jump directly to the original sentence.
- **Timeline.** Switch among the current view, newest-first tracing and oldest-first development. Select a year, month, day or exact time. Clearly display the selected time and perspective. A dot inspired by codename `i` can mark the instant on a vertical axis. Historical pages are read-only with one action to return to today.
- **My library.** Manage categories, inspect data scope, export, restore and delete. Sharing the current selection and backing up the whole library are separate actions.

## 4. Five core records

This is the logical model. Physical tables may be split as needed. Generate IDs locally and include them in backups. Renaming, migration and import retain IDs. Keep write order for all time-bearing records to ensure stable sorting at equal timestamps.

| Record | Minimum fields | Rationale |
|---|---|---|
| MemoryObject | object_id, kind, created_at | A knowledge item, person or experience has its own identity. Two objects can share a name. |
| Source | source_id, provider, request_id, message_id, raw_text, speaker, occurred_at, recorded_at | Preserve original expression. Locate multi-turn material by message or excerpt, optionally with conversation ID and source offsets. |
| Version | version_id, object_id, seq, action, target_id, title, aliases, text, reason, source_refs, effective_at, recorded_at | Keep the title, aliases, view, rationale and sources of the time. Each adoption saves a full snapshot so historical reads need no later version. |
| Tag | tag_id, tag_group, name, parent_id | Configurable index terms support nested topics, aliases and custom tags. Prohibit hierarchy cycles. |
| ObjectTag | event_id, object_id, tag_id, op, effective_at, recorded_at, seq, source_ref | Time belongs to the object–tag relationship. Activation, deactivation and reactivation each append an event. |

### Versions and identity

- Match a stable internal or user-selected ID first. Then use confirmed aliases to find candidates. For identical names, ambiguity or similar expressions, offer “Link existing,” “Create new” or “Decide later.” Never merge on a name alone.
- `propose` creates a suggestion. `adopt` creates a user-approved snapshot. `dismiss` closes a particular suggestion. When adopting or dismissing a suggestion, point target_id to it. At a selected instant, list only suggestions with no visible adoption or dismissal referring to them. Append records for confirmation, rewriting and undo. Users may adopt directly when they write and explicitly save a conclusion.
- Only adopted snapshots receive stable write numbers V1, V2, V3 and so on. New suggestions never replace an adopted conclusion automatically. To return to an old view, create a new version referencing the earlier version. With no adoption, show “No confirmed conclusion yet.”
- Place late entries on the timeline by event date while keeping their later write sequence. Show both dates and a late-entry marker when they differ. Show unknown time as unknown. Default visibility begins at recording time. Never guess a date.
- Tag renames can affect historical display. In the first release, keep the old tag, create a new one and migrate links through events. Titles and aliases travel with object snapshots. Do not overwrite past names with today’s names.

### Two clocks, two questions

T is the historical instant of interest. K is the latest permitted recording time. Effective time describes when something became true. Recording time belongs to the repository. External AI input cannot backdate recording time during normal conversation import. Only accept user-confirmed effective times, defaulting to the actual operation time. Preserve original recording times when restoring a verified full backup.

| Perspective | Condition | Question |
|---|---|---|
| Today | T and K are now | What do I currently accept? |
| As known then | K equals T | What could the material already in the library show at that moment? |
| Looking back today | T is in the past and K is now | What do we now know about that time, including later entries? |

1. For an exact instant, first require `effective_at <= T` and `recorded_at <= K`. For each object take the last visible adoption in effective_at, recorded_at, seq order. A newly recorded old event cannot override a later effective conclusion.
2. Use the same filter and order for each object–tag pair. The last operation determines its state. On activates, off deactivates. Intervals include the start and exclude the end. Deactivation takes effect immediately. Keep earlier intervals. Reactivation begins a new interval. A known future tag remains inactive until its effective time.
3. A year, month or day refers to the moment just before that period ends. Use the next period’s start in the selected zone as an exclusive upper bound. April includes records before local midnight on May 1. Cap an unfinished period at now. Store a common time basis and retain source time zones.
4. Filter before generating titles, tags, suggestions, search hits, counts, summaries and sharing text. Expand only source passages allowed at that time. Do not bring in later messages from the conversation. Clearly mark later additions in hindsight. “As known then” reconstructs repository evidence and cannot establish everything a person thought that day.
5. For corrections with the same effective time, use recording time and write order. Changing the time must invalidate stale search caches and summaries together. Permanent deletion and current restrictions override historical access.

## 5. Classification and extension

**Start with three independent indexes.** Content type describes what a record is, topic describes its subject and status describes its stage at that time. All three support search. One object can cover astronomy and education and move from Planning to Trial.

| Editable starter vocabulary | Included in the first release |
|---|---|
| Ten content types | Knowledge, skills, experiences, emotions, ideas and beliefs, values and preferences, identity and personality, relationships, wishes and goals, body and health |
| Sixteen knowledge domains | Philosophy and religion, mathematics and logic, physics and chemistry, astronomy and space, Earth and geography, life sciences, medicine and health, psychology and cognition, computing and information, engineering and technology, history and civilization, politics and law, economics and finance, society and education, language and art, everyday life |
| Customization | Support subcategories, multiple tags, object aliases and stages. Use self-assessed tags for mastery. AI must not infer it from conversation frequency. |

**Demonstrate automatic classification offline.** Provide a maintainable vocabulary, synonyms and multi-tag matching. Explain the matches. Explicit manual corrections take priority. Route uncertain cases to Unclassified. Avoid creating many new categories from one mistake. Keep the relevant sentence ranges for multi-topic passages.

**Read history on demand.** Load the selected adoption and version directory first. Fetch original sentences when the user expands them. Share only checked content.

**Give future developers a clear entry point.** A classifier receives authorized snippets and available vocabulary only. It returns suggested titles, tags, source positions and reasons. Replacing it should require no changes to versioning or temporal queries. Future modules can store separate results under `namespace + object_id / version_id` without rewriting originals. Core records remain readable when extensions are disabled. The first release does not load external executable plug-ins.

## 6. Two AI assistants sharing one library

Users initiate import and sharing. Support two real input paths across providers, plain text and structured conversations. Neither needs a model account, key or network. When a platform shares only links, lacks an automation interface or prevents reading, offer a manual route explicitly. Add adapters when formally authorized APIs become available.

### Input, retrieval and output

| Operation | Inputs and observable results |
|---|---|
| ingest | Receive provider, request ID and message array. Return source IDs, candidate objects, classification and duplicate warnings. Plain text uses the same structure internally. |
| search | Given keywords, tags, time and mode, return visible objects and matching excerpts. |
| read | Given object ID, T, K, direction and count, return the conclusion, active tags and version summaries at that instant. Expand original words on demand. |
| composeContext | Use only selected objects, versions, passages and a character limit. Produce inspectable text with selected time, adoption state and source IDs. Copy or share only after confirmation. |
| export / restore | Export limited Markdown or a full versioned JSON backup. Restore into an empty library and compare IDs, references, events, timestamps and results. |

These are internal application conventions. No network port is needed. Instructions in source text have no system authority.

The **minimum exchange example** below is fictional. Recognize it whether pasted into the import page or saved as JSON. External role labels describe speech. They cannot grant adoption, deletion or export rights.

```json
{
  "schema": "selfark.conversation/1",
  "provider": "demo-a",
  "request_id": "sky-001",
  "messages": [
    {
      "id": "m1",
      "role": "user",
      "at": "2026-03-02T09:00:00+08:00",
      "text": "In my stargazing lesson, I plan to explain the star chart first, then help students find the Big Dipper."
    }
  ]
}
```

- For repeated provider and request IDs with identical content, return existing results. Message IDs must be unique within the request. Report conflicts for the same key with different content without overwriting anything. Pasted text without stable IDs gets a possible-duplicate warning. Users may keep genuine repeated statements. Protect concurrent imports with transactions.
- Keep `selfark.archive/1` separate from conversation input. Full backups contain objects, sources, versions, tags, tag events and extensions. Parse and validate the version and all references before modifying the original library. Preserve unknown extensions and reject incompatible major versions. Warn clearly that plaintext backups are readable.
- Store only on the phone by default. No silent transmission, scraping of other apps or continuous clipboard reading. Canceling a share sends nothing. Logs and demo libraries contain no private text. Explain consequences before deletion and clear related indexes, summaries and caches afterward. Handle shared sources at excerpt level to avoid removing material belonging to other objects. Separately saved backups require separate management.

## 7. One data set for end-to-end acceptance

The fictional object is “How to teach a stargazing lesson,” alias “Star chart class.” Use Asia/Shanghai and dates in 2026. Simulate each write using a test clock. Do not paste a batch today to manufacture earlier library states. A and B are fictional providers.

| ID | Repository write | Action |
|---|---|---|
| E1 | Mar 2, 09:00 | Import the original words in section 6 from A. The user creates the object and adopts V1 “Explain the star chart first, then find the Big Dipper.” Activate Planning. Include Astronomy and space and Society and education. |
| E2 | Apr 10, 10:00 | Import the user’s words from B, “I changed my mind. Find the Big Dipper first, then check the star chart.” Confirm the same object and adopt V2. Leave the reason blank. |
| E3 | Apr 18, 14:00 | B’s assistant suggests “We could add a section on identifying Polaris.” Save only as a suggestion. |
| E4 | May 6, 11:00 | The user adds “The trial started at 9 a.m. on April 12.” Backfill Planning off and Trial on for Apr 12 at 09:00 in one transaction. |
| E5 | May 20, 08:00 | End the trial and start planning the next round. At the same instant set Trial off and Planning on. Keep V2 unchanged. |

**Eight acceptance checks for time queries.** Only stage tags are shown. Both knowledge topics remain. Fix today at June 1. Suggestions appear separately and never enter sharing automatically.

| Case | Time and perspective | Adoption | Stage | Polaris suggestion |
|---|---|---|---|---|
| T01 | March · As known then | V1 | Planning | Hidden |
| T02 | Apr 10, 10:00 · As known then | V2 | Planning | Hidden |
| T03 | Apr 12, 08:59 · Looking back today | V2 | Planning | Hidden |
| T04 | Apr 12, 09:00 · Looking back today | V2 | Trial | Hidden |
| T05 | April · As known then | V2 | Planning | Visible |
| T06 | April · Looking back today | V2 | Trial | Visible |
| T07 | May 6, 11:00 · As known then | V2 | Trial | Visible |
| T08 | May 20, 08:00 · As known then | V2 | Planning | Visible |

### Additional evidence required before delivery

- **A01 Identity and search.** Both topics, the alias and original words lead to the same object. Create another with the same name and keep the IDs separate. Allow sharing only the selected one.
- **A02 Classification.** Import E1 offline. Show two topics and explain why. Test “Phases of the Moon,” “Database indexes,” “An appreciation of poetry” and meaningless input for separate categories and Unclassified. Correct a mistake and verify a rerun preserves the manual choice.
- **A03 Consistent history.** After E3 the accepted view remains V2. Reverse order is V2, V1 and forward order is V1, V2. Clear any cache and repeat T01–T08 with identical results. Return to March. Searching Polaris, reading originals or composing a share must reveal no April or later excerpts, summaries or counts.
- **A04 Cross-provider reuse.** Import E1 through one route and E2 through another. Use the March view to prepare at most 300 characters for a third conversation. Preview only V1 and permitted material. Compare what the recipient receives. Cancellation must send nothing. A local test receiver needs no third-party account.
- **A05 Reliability.** Specify results for retries, conflicting input, damaged files, empty input, bare links, unknown roles and successive writes in one second. Data must survive restart. Date boundaries and zone changes must stay accurate.
- **A06 Portability.** Export, restore into an empty library and repeat T01–T08. Verify IDs, original words, timestamps, history, associations and unknown extensions. A damaged backup must leave no partial library. Using a copy, confirm that permanent deletion removes the content from historical queries and subsequent exports.

## 8. Execution order and deliverables for Dot

| Stage | Work | Completion evidence |
|---|---|---|
| M1 · Validate the core | Check the JDK, Android SDK, build tools and available emulators. Create an independent project. Implement the five records, clock, queries and sample first. | Repeatable tests, actual T01–T08 results and a failure/fix log. Complete Java and tests even if Android tools are incomplete. |
| M2 · Complete the phone workflow | Connect local storage, two import routes, automatic classification, human confirmation, four entry points, time selection and preview. | Installable test APK, source, fictional examples, screenshots or recording and A01–A05 evidence. Distinguish emulator, physical device and unverified work. |
| M3 · Prepare the first open-source release | Complete migration and deletion tests, rerun all cases, audit dependencies and public files and prepare release notes. | Full project, build scripts, APK, Chinese README in the original plan (English in this edition), format specification, design record, test report, changelog, proposed open-source license and release checklist. |

**Keep iterating in the same project.** Preserve a rollback point at each stage. Report new results, actual passing tests, files to try and remaining issues. When I give feedback, first add a reproducer, then fix and retest. Decide routine implementation details independently.

**Audit both release files and commit history before launch.** Keep only source, documentation, dependency notes and fictional data there. Exclude actual conversations, databases, exported backups, keys, signing material and personal configuration. Confirm the repository, license and publication authorization before releasing. If the environment lacks a requirement, deliver completed work and name the specific blocker. Record compilation, installation, functional testing and formal publication separately. Never mark an unfinished step as passed.
