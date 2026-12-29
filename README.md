# SelfArk

> **Your memories belong to you. AI is a guest you authorize.**

**Switch AI assistants. Take your memories with you.**

SelfArk is a personal memory library for anyone who uses AI. Keep the knowledge, preferences, experiences and decisions that emerge in your conversations on your own phone. **You control the library independently of any AI provider, and you can make your own copy.**

Our goal is simple. Once you connect a compatible SelfArk plug-in to your preferred assistant, you should be able to say “Remember this.” You could also give it permission to save specific kinds of information automatically during a conversation.

**Every AI assistant you authorize could share the same memory library.** Ask one assistant to remember a decision today and pick up where you left off with another tomorrow. Even if you stop using AI, you can export your memories as notes and read them whenever you like.

> **First release** · On Android, you import conversations yourself, review automatic suggestions and preview what you share. Automatic plug-in access is planned. Here’s how the first release is designed to work.

## One memory, different assistants

Imagine you’re preparing a stargazing lesson.

- **In March, you talk to Assistant A.** You decide to explain the star chart first, then help everyone find the Big Dipper. You save the conversation in SelfArk as “Stargazing lesson.”
- **In April, you change your mind.** You want everyone to find the Big Dipper first, then check the chart. SelfArk keeps the new plan under the same topic, along with your original words from March.
- **In May, you switch to Assistant B.** You share the latest plan and ask, “With that sequence, how should I open the first five minutes?” The assistant sees your April decision. Your other conversations stay with you.

If Assistant B suggests adding a section on Polaris, that suggestion stays separate until you adopt it. Go back to March on the timeline and you can still read your first idea.

## Using SelfArk

1. **Capture a conversation.** Share text from a chat app, paste it or import a conversation file. If the app only shares a link, copy the conversation text instead.
2. **Organize your memories.** SelfArk suggests categories and tags on your phone. Edit them, link several discussions to one topic and decide which statements reflect your views.
3. **Look back.** Find a topic by keyword, alias or tag. Start with your current conclusion, then open past versions and original messages as needed.
4. **Switch assistants.** Select the passages you want the next assistant to see. Preview them before sharing or copying them through the system share sheet. The full library stays with you.

## Who can see what?

You might let a tutor see your progress in English, give a travel assistant access to your travel preferences and keep a journal private. **One library can support different access limits for each assistant.**

In the first release, you control access by selecting what to share each time. With future plug-ins, the goal is to let you choose what each assistant can read or write and when its access ends.

## Taking your memories with you

| What you want to do | How it works |
| --- | --- |
| Keep notes you can read anywhere | Export selected content as Markdown and open it in a text editor. |
| Move to another phone or keep a full copy | Export a complete JSON backup with original text, versions, tags and timestamps. Restore it into an empty library on the new device. |
| Continue a topic with another assistant | Share only the relevant excerpts. Keep the full backup private. |

JSON and Markdown exports are **plain text**. Store them carefully. Manage copies and information already sent to other services separately.

## Help improve SelfArk

When you switch assistants, what would you most like the next one to remember? Tell us which AI you’d like to connect and describe a use case in [GitHub Issues](https://github.com/GoodWhite1234/SelfArk/issues). Use fictional examples to protect everyone’s privacy.

## Development status and installation

Internal codename `i`. The English **0.3.1-test** build requires Android 15 or later. This is an early public test. Use fictional data only. Physical-device acceptance is pending.

[Download the English 0.3.1-test APK](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3.1-test) from GitHub Releases. Android may ask you to allow installation from the selected source. The [earlier 0.3-test release](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3-test) has a Chinese interface.

The English build uses a separate application ID (`app.selfark.en`). **Keep M2 and M3 installed.** Test builds use temporary signatures and may not install over a previous build. Use the [migration guide](docs/SelfArk-Migration.md) to move a trusted test backup into an empty library.

**New experimental pre-release:** [SelfArk 0.3.3-test — Restore Safety Candidate](https://github.com/GoodWhite1234/SelfArk/releases/tag/v0.3.3-test) strengthens restore validation and encrypted snapshot preflight on a [separate test branch](https://github.com/GoodWhite1234/SelfArk/tree/test/atomic-restore-033). It targets Android 13+ (minimum API 33); a fresh CI build passed installation, fictional dual-time demo and relaunch on an Android 16 reference emulator. Actual OEM devices, on-device restore, Keystore and full acceptance remain unverified. The separately signed release APK is not identical to the CI binary; use fictional data only.

Reference emulator results: [Android 15 public beta and Android 13/14 compatibility candidate](docs/SelfArk-Emulator-Test.md) · [Android 16 restore candidate](https://github.com/GoodWhite1234/SelfArk/blob/test/atomic-restore-033/docs/SelfArk-033-Test.md). These are distinct builds, not proof of coverage across all versions or manufacturers.

The English edition still accepts Chinese text. Offline classification recognizes English and Chinese terms. Search supports stored text, bilingual aliases and matching vocabulary across both languages. It does not translate your conversations. Existing Chinese values, stable IDs and timestamps remain intact when you restore a backup.

- **M1** · Plain Java core, controllable clock, five record types, two time dimensions and automated T01–T08 tests.
- **M2** · Android interface in Java and XML, SQLite storage, import, offline classification, review, search, history and sharing.
- **M3** · Full JSON backup, empty-library restore, safe handling of shared messages during deletion, atomic rejection of invalid input and access-control regression tests. Host tests passed.

The design and roadmap go beyond what has been verified. Physical-device installation, startup, restart, Keystore, system sharing, file selection and backup exclusions still need testing; reference emulator smoke tests are not physical-device acceptance. Portable encrypted `.selfark` backups and external AI access through MCP are future work. Never post personal data, databases, actual chats or account details in an issue.

## Developer documentation

- [First-release architecture and development brief](docs/SelfArk-v1-Dot.md)
- [Architecture at a glance (PDF)](docs/SelfArk-v1-Overview.pdf)
- [Design and engineering decisions](DESIGN.md)
- [Changelog](CHANGELOG.md)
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

Licensed under the [Apache License 2.0](LICENSE). Please keep real memories and sensitive information out of this public test build.
