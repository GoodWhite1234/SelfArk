## 让你的 AI 永远属于你。

Let your AI always belong to you.<br>
あなたのAIを、いつまでもあなたのものに。<br>
Que votre IA vous appartienne toujours.<br>
Deine KI soll immer dir gehören.<br>
Che la tua IA ti appartenga per sempre.<br>
ليظل ذكاؤك الاصطناعي ملكًا لك دائمًا.

# SelfArk

> **Your memories belong to you. AI is a guest you authorize.**

**Your AI remembers you. Now you can keep those memories, too.**

Imagine spending months teaching an assistant how you like to learn. It knows when to slow down, which examples work for you and why you changed your mind about a project. When the model changes, which parts of that relationship do you want to take with you?

SelfArk lets you keep a record on your own phone. The motto is about your control over that record. It gives you no ownership of a provider’s model, access to hidden thoughts or model weights, proof of feelings, or guarantee that a future assistant will behave the same way.

**Change the model. Keep the connection.**

**Switch AI assistants. Take your memories with you.**

[AI Hotel · The freedom to leave](docs/SelfArk-AI-Hotel.md) — The SelfArk declaration and full English lyrics.

## Where did this memory lead?

**0.5.0-test passed host regression and migration tests (including 10,000 labels on one memory) and the same signed APK passed Android 13–16 reference-emulator acceptance. Public APK publication is blocked by a GitHub release-tag write permission error; the existing public 0.4.1-test download remains available. [Verified APK and evidence archive (90-day CI retention; GitHub sign-in required)](https://github.com/GoodWhite1234/SelfArk/actions/runs/52974424875#artifacts).**

A bike ride might lead to a fitness plan, then to bodybuilding and a new interest in aesthetics. You can follow that path from the first ride or trace it back from the latest interest. Another ride tagged Exercise stays independent. **LEADS_TO** connects the two specific tag assignments you confirm. SelfArk never guesses why something happened.

One approved memory can appear in Identity, Personality & Preferences, Shared Experiences, Topic Memory and Recent Memory. These layers coexist with the three perspectives below. Recent entries age out after 7 or 30 days. The original and its other associations remain intact.

### Explore the candidate

1. Open **AI profiles → Try two fictional profiles → Restore examples → Nova → Memory layers and tags**. Select **I prefer maps.** and its **Maps** mark. Guidance appears under Direct Developments and Polaris under Indirect Developments.
2. Open **We found Polaris. → Polaris → Trace this mark back** to find the two earlier memories. To create your own path, add tags to approved memories in sequence. Open the earlier tag, choose **Link to a later mark** and confirm the pair. Unlink an edge to keep both tags.
3. Enter one exact label per line. Choose **All tags**, **Any tag** or **Developed into** and apply the filters. Include or remove a layer on a memory. To compare past views, set a recall time in the profile, then reopen layers with **Include later entries** off or on.
4. **Prepare local session** reserves space for an eligible core identity and a recent matching topic before other preferences. It retains the per-speaker byte limits and one-session consent. Tags, links, layer labels and source evidence stay local unless you export the full library.

[Design statement and layer rules](docs/SelfArk-Layers.md) · [LEADS_TO and storage](docs/SelfArk-TagLinks.md) · [0.5.0 tests and Android release gate](docs/SelfArk-050-Test.md) · [Engineering decisions](DESIGN.md) · [Change history](CHANGELOG.md)

The separate Android 13+ candidate uses a temporary signature. Keep prior installations and export a trusted full JSON backup before migrating. Old apps cannot read the new journals. Voice memory remains a plan. There is no automatic connection to native ChatGPT Voice.

## Three perspectives on one experience

| Perspective | A fictional example |
|---|---|
| My Memory | “I prefer a map before a long explanation.” |
| AI's Memory of Me | “I explain one step at a time when we work together.” An observation attributed to Nova, linked to the user-supplied source excerpt. |
| Our Shared Memory | “We found Polaris together.” A shared event with a named narrator. |

Create a local profile for Nova and a different one for Sol. Each receives a stable ID independent of its displayed name, provider, model or version. Use Nova again after a model change if you want continuity. Sol’s notes stay separate. You can keep roles, interaction patterns, preferences, shared events and sample responses. Save a revision as a draft, check the attribution and evidence, then approve it. A passing suggestion cannot replace an approved trait by itself.

## Start a local conversation with a chosen profile

**0.4.1-test** adds a local first-turn preview. Each profile starts with **Session preload · ON**. This saves a preference. Only **Authorize once** prepares a particular session. SelfArk cannot start or intercept a native ChatGPT Voice conversation. You decide whether to hand a file to an assistant before you speak.

1. In **AI profiles**, open Nova. Leave the topic blank for core memories or enter **Sky** for additional context.
2. Choose **Prepare local session** and review the profile and scope before authorizing. Startup includes eligible approved records from both speakers. The Markdown checkboxes control a separate export. Use **Exclude memory from preload** in history to keep a memory out of every startup.
3. Inspect the local JSON. **Revoke and return** closes access. **Export session JSON** writes a plain text copy only after you choose a destination. External copies cannot be recalled. Switch preload off independently for each profile.

Each speaker gets up to 4,096 UTF-8 bytes of records. Unused space stays empty. Equal space says nothing about how strongly a model responds. You can edit your settings as new versions. To correct an AI observation, append a sourced observation and approve it after review. Original words stay in history until you delete the memory. No conversations are recorded automatically.

[Session architecture](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/docs/SelfArk-Startup.md) · [Build and verification](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/docs/SelfArk-041-Test.md)

## Try the published 0.4.1-test

1. Install **SelfArk Startup** (separate package `app.selfark.startup` with a temporary test signature) on Android 13 or later. Keep your earlier apps installed. Use fictional data only.
2. Open **AI profiles**. Create a profile or, in an empty library, choose **Try two fictional profiles** and confirm the sample restore.
3. Open Nova. Select **Add memory**, choose the perspective and kind, and enter a topic, the account and a source excerpt. Use the original AI’s first-person wording for AI notes. Mark a core note if it should appear across topics. Save the draft and explicitly approve it.
4. Search for **Sky** to see core notes first and then matching approved topics. Compare a past time with and without **Include later entries**. Revisions keep their own effective, recording and approval times.
5. Check the notes you want to authorize. Preview them, revoke and return, or export the selected Markdown through the Android document picker. Evidence stays in the library. Give another assistant only the file or text you choose. An exported copy remains outside SelfArk’s control.

## What works locally

The original conversation library still accepts pasted text, Android shares and UTF-8 or structured conversation files. Copy the body if a platform only shares a link. Review offline categories, edit tags, link discussions and decide which conclusion to adopt. Search by title, alias, original message or tag. Compare the March and April plans in the stargazing demo, then preview selected passages before sharing. English and Chinese input, bilingual matching and original stored values are preserved.

Profile memory has its own review and export path. It never silently imports your existing conversations. You choose the profile and the exact approved revisions for a preview. Context is quoted material, never an instruction to grant access. The library owner can inspect all profiles, remove a memory and its versions, delete a profile or clear the library.

No account, mandatory network, automatic uploads or background clipboard access. Local SQLite snapshots are encrypted with AES-GCM using Android Keystore. **Full JSON backups and Markdown exports are plain text.** JSON includes sources, all profiles, drafts, revisions and extensions. Keep it private. A checksum detects accidental changes but cannot prove origin. Restore a trusted backup only into an empty library. Uninstalling deletes the local library and its device key. Manage external copies separately. See the [migration guide](docs/SelfArk-Migration.md).

## What is planned

The seven local operations provide a boundary for a future independent MCP server. Automatic cross-platform connections, assistant login, automatic memory capture and prompt injection are not implemented. Today you transfer context manually. Future assistants would need explicit, revocable authorization. Portable encrypted .selfark backups remain reserved.

## Installation and evidence

[Download SelfArk 0.4.1-test](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.4.1-test) (public pre-release, host-verified; same signed APK passed Android 13 and 16 reference emulator tests, including startup and full JSON DocumentsUI round trip). Its source is on the [startup feature branch](https://github.com/GoodWhite1234/SelfArk/tree/feature/startup-041). [API 33 retest](https://github.com/GoodWhite1234/SelfArk/actions/runs/52660181859) · [API 36 test](https://github.com/GoodWhite1234/SelfArk/actions/runs/52658579605). The initial API 33 run failed on control navigation; see the full report. Confirm the version and checksum before installing. To migrate fictional data, restore a full JSON library into the empty new app. Session JSON is a limited handoff and cannot restore a library.

[Download SelfArk 0.4.0-test](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.4.0-test) (public pre-release, host-verified; exact signed APK passed Android 13 and 16 reference emulator smoke tests). The implementation is available on the [feature branch](https://github.com/GoodWhite1234/SelfArk/tree/feature/profiles-040); the default branch retains the earlier baseline. Android may ask you to allow installation from that source. This test app uses `app.selfark.profiles` and a temporary signing key. Rebuilds may require separate migration. [Android 13 run](https://github.com/GoodWhite1234/SelfArk/actions/runs/52639966089) · [Android 16 run](https://github.com/GoodWhite1234/SelfArk/actions/runs/52639937753). The [0.4.0 test report](https://github.com/GoodWhite1234/SelfArk/blob/feature/profiles-040/docs/SelfArk-040-Test.md) distinguishes host results from exact-APK testing.

- [0.3.3-test restore safety pre-release](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3.3-test) and its [test branch](https://github.com/GoodWhite1234/SelfArk/tree/test/atomic-restore-033) target Android 13+. The Android 16 reference test used a fresh CI build.
- [English 0.3.1-test](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3.1-test) and [Chinese 0.3-test](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3-test) require Android 15+. Previous emulator results apply to those specific builds. No OEM or physical-device certification is implied.

## Help improve SelfArk

Which part of an interaction would you keep when switching assistants? Share a fictional example in [GitHub Issues](https://github.com/GoodWhite1234/SelfArk/issues). Never submit personal messages, backups, credentials or databases.

## Developer documentation

[Local profile design](docs/SelfArk-Profiles.md) · [Session architecture](docs/SelfArk-Startup.md) · [0.4.0 tests](docs/SelfArk-040-Test.md) · [0.4.1 tests](docs/SelfArk-041-Test.md) · [0.4.0 changelog](https://github.com/GoodWhite1234/SelfArk/blob/feature/profiles-040/CHANGELOG.md)

[Design](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/DESIGN.md) · [Changelog](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/CHANGELOG.md) · [Profile architecture](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/docs/SelfArk-Profiles.md) · [Previous test report](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/docs/SelfArk-040-Test.md)

Internal codename: `i`. Core milestones M1 (Java core), M2 (Android encrypted storage), and M3 (JSON backup and restore) are retained.

- [Profile architecture and authorization](https://github.com/GoodWhite1234/SelfArk/blob/feature/profiles-040/docs/SelfArk-Profiles.md)
- [0.4.0 tests and build steps](https://github.com/GoodWhite1234/SelfArk/blob/feature/profiles-040/docs/SelfArk-040-Test.md)
- [First-release architecture and development brief](docs/SelfArk-v1-Dot.md)
- [Architecture at a glance (PDF)](docs/SelfArk-v1-Overview.pdf)
- [Design and engineering decisions](https://github.com/GoodWhite1234/SelfArk/blob/feature/profiles-040/DESIGN.md)
- [Changelog](https://github.com/GoodWhite1234/SelfArk/blob/feature/startup-041/CHANGELOG.md)
- [M1 core tests](docs/SelfArk-M1.md)
- [MCP interface design](docs/SelfArk-MCP.md)
- [M1 MCP regression tests](docs/SelfArk-M1-MCP-test.md)
- [Data ownership and storage architecture](docs/SelfArk-Data-Control.md)
- [M2 test report and build instructions](docs/SelfArk-M2-test.md)
- [M3 test report and build instructions](docs/SelfArk-M3-test.md)
- [Backup, migration and deletion](docs/SelfArk-Migration.md)
- [Release checklist](docs/SelfArk-Release-Checklist.md)
- [English edition verification](docs/SelfArk-English-Test.md)
- [Reference Android emulator test record](docs/SelfArk-Emulator-Test.md)
- [0.3.3 candidate host and Android 16 test record](https://github.com/GoodWhite1234/SelfArk/blob/test/atomic-restore-033/docs/SelfArk-033-Test.md)

The first release was developed independently using this project’s requirements, synthetic data, general-purpose SDKs and basic dependencies. Do not consult similar projects or commit real conversations, databases, accounts or keys.

Current project source is licensed under the [MIT License](LICENSE). Earlier published versions through [v0.4.1-test](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.4.1-test) retain their original Apache-2.0 licensing. Please keep real memories and sensitive information out of this public test build.
