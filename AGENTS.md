# AGENTS.md

This file provides guidance to AI coding agents (Claude Code, Codex, Cursor and others) working with code in this repository. `CLAUDE.md` only imports it.

## Game API

No game memory reading, no process injection. All game data comes from the journal file (officially documented third-party API), EDSM/Spansh, or the EDDN relay. This is a hard architectural constraint - do not introduce any mechanism that bypasses it.

**EDDN is subscribe-only.** `EddnListener` (`gameapi.eddn`) reads the public relay of other commanders' journal
events - the gateway has already stripped the personal fields - and nothing of ours is ever uploaded. It runs
silently on one daemon thread from app start, feeds only the hunting-ground and conflict-zone ledgers
(`EddnSightings`), and announces nothing. Resource sites are permanent; conflict zones expire a week after
their last sighting (`ConflictZoneManager.WAR_LIFETIME`) because the background simulation redraws the wars
weekly. If the listener dies, the app is whole without it and just learns more slowly.

## API Keys

API keys are encrypted at rest via `Cypher` and read through `SystemSession` (`getAiApiKey`, `getTtsApiKey`).
Never log or transmit them.

## Branching Model

`master` is **not** trunk. The model is release-train style:

- `master` = the current **production** release. **V2.0 shipped on 2026-12-17** (tag `v-2.0.0000`), so `master` is now V2.0. Do not target it directly.
- The **maintenance branch** = where updates to the shipped release land. **Currently `V2.0`**. It takes **bug fixes and small features that need no major refactor and no new UI panel**: an optional checkbox, a new command, a new search, a small UI fix. Its migrations stay in the `20XXX` band.
- The **integration branch** = where the next version is built and where its feature branches merge. **Currently `V2.1`**, opened from the V2.0 release. It takes **large features**: anything that needs refactoring, changes how a major module operates, or adds a new UI screen or panel, and the integration with FrameShift Command 2.1.0. Its migrations number from `21000`.
- Small-change branches branch off and merge back into the maintenance branch (e.g. `V2.0-<topic>`); large-feature branches branch off and merge back into the integration branch (e.g. `V2.1-<topic>`). Merge the maintenance branch into the integration branch regularly so V2.1 carries every V2.0 fix.
- On release, the integration branch merges into `master` (becoming production), it becomes the maintenance branch, and the next integration branch opens after that.
- **Outside contributors** (`CONTRIBUTING.md`) open feature PRs against `V2.1`, and a PR for a small bug they found themselves against `V2.0`. They do not take on reported bugs: those come with support bundles, which only the maintainers (Krondor and Alan) can open, so the maintainers fix them.

**V1.1 and V1.2 are end of life.** `V1.1-Release`, `V1.2` and every `V1.1-*` and `V1.2-*` branch are dead history: no fixes, no backports. Do not branch from them, merge them, or diff against them.

**V3.0 is under discussion, with no roadmap and no branch.** Tentatively it is the integration with the Elite Vault data server, if that goes ahead at all, and that is subject to change. Do not plan or build V3.0 work, or design for it, unless asked.

Practical consequences: decide by size. A bug fix or a small feature goes to `V2.0`; a large one goes to `V2.1`. Diff/review a change against the branch it will merge into (`V2.0` or `V2.1`), not against `master`; only a release-promotion review uses `master` as the base. **When the train rolls — a new maintenance or integration branch opens — update the branch names above, the PR target in `CONTRIBUTING.md` and `README.md`, and the push branch lists in `.github/workflows/tests.yml`, `.github/workflows/overlay.yml` and `.github/workflows/android.yml`.**

## Build Commands

```bash
./gradlew clean build          # Full build (both modules)
./gradlew app:build            # Build main app only
./gradlew shadowJar            # Create fat JAR → distribution/elite_intel.jar
java -Djava.library.path=~/.var/app/elite.intel.app/native/sherpa-onnx -jar distribution/elite_intel.jar  # Run the application
```

## Tests

```bash
./gradlew app:test                 # JUnit 5 suite (under app/src/test, mirrors source packages)
./gradlew localIntegrationTest     # Live-LLM routing checks (tag: local-integration; needs an LLM running)
```

The default `test` task runs against an in-memory SQLite DB via the `elite.intel.db.url` system
property (set in `app/build.gradle`), so subscriber/DAO tests exercise real migrations without a
file DB. `local-integration` tests are excluded from the default run.

`local-integration` suites run from the IDE, never in CI, against a snapshot of the real databases taken when the
test JVM starts (`LiveTestDatabase`, `VACUUM INTO` a temp folder, deleted at exit): the real settings and the saved
model, while nothing a run writes - the language, push-to-talk, the game state, a staged world - reaches the
commander's own files. A running Elite Intel no longer disturbs a run, but quitting it stops an LM Studio it
installed. With the app's model (`gemma-4-e4b`) on this PC's LM Studio, the harness starts LM Studio and loads it with
VEGA's 8192 context (`LiveTestLmStudio`), and stops it when the test JVM exits if it started it; any other model you
start yourself. The routing harness turns push-to-talk off (wake and sleep are hidden from the LLM under it) and
stages per test the world a command needs to be offered (`RoutingWorld`: FrameShift connected, a list on the overlay,
a construction site, a catalogued Exo-Mastery body, a fuel detour); a command no state can offer fails the test.

Run the full `app:test` suite after changing shared code (subscribers, session, DAOs), not just the tests you added.

## Coding Standard

Follow `CODING_STANDARD.md` (Java 21 edition) for design, robustness, structure, error handling,
and testing conventions. Use the `/check-code-integrity` command to review a change set against it.

## Architecture

EliteIntel is a Java 21 Gradle multi-module desktop app (Swing + FlatLaf) that provides real-time AI voice interaction for the game *Elite Dangerous*. It is **entirely event-driven** using **Guava EventBus** - modules have no direct dependencies on each other.

### Modules
- `app/` - Main application (`elite.intel.*`)
- `updater/` - Lightweight auto-updater (`elite.intel.updater.*`)
- `android/` - V2.0's phone HUD app (Kotlin, Compose, `elite.intel.hud`), **its own Gradle build** with its own
  wrapper, not in the root `settings.gradle`: build it from `android/` (`./gradlew testDebugUnitTest assembleDebug`),
  open that folder in Android Studio. Its tests read the same protocol fixtures as the desktop's. `./gradlew
  mobileHudDemo` (root) serves it made-up cards without the game - see `docs/MOBILE_HUD.md`

### Data Flow
```
Microphone → STT (Parakeet / Google) → UserInputEvent
  ↓
VegaSubsystemGate → NormalizedUserInputEvent
  ↓
Reflex (deterministic) ─or─ semantic reducer → LLM tool-call → execution gateway
  ↓
Keystroke / query handler / API call
  ↓
VocalisationRequestEvent → TTS (Supertonic / Google) → Speaker
                                    ↓ VoiceLevelTap (RMS, post-volume)
                            MusicDucker → jukebox playback line
```

Each stage runs on an independent thread. The LLM is offered only the tools visible in the current game
context (see `GameToolCandidates`) and only the session state relevant to the turn, to keep the prompt small.

A deterministic **reflex** resolves a training phrase before the LLM is consulted at all - word for word, or as a
damaged transcript of one - so a weak local model is never asked to pick a tool the resolver already found. It fires
only when the phrase names exactly one safe command and supplies every argument that command needs. The reflex is an
optimization, never a feature commanders count on: with no LLM set up (`SetupCheck.llmGapSpeechKey`, a setting and not
a connection) `VegaSubsystemGate` drops all input and says what is missing, while a model that is set up but not
answering leaves it running.

### Core Packages

| Package | Purpose |
|---|---|
| `elite.intel.eventbus` | The buses: `GameEventBus` (game/AI), `UiBus` (Swing), plus audio/device buses |
| `elite.intel.gameapi` | Journal parsing/events, pre-scan, the EDSM/Spansh clients (`gameapi.search`), the EDDN relay listener (`gameapi.eddn`), and the import of journal backups - folders, zip, 7z, tar (`gameapi.journalimport`) |
| `elite.intel.ai.brain` | LLM layer; the VEGA pipeline lives in `ai.brain.vega` |
| `elite.intel.ai.ears` | STT backends (Parakeet local, Google Cloud) + audio calibration |
| `elite.intel.ai.mouth` | TTS backends (Supertonic 3 local, Google Cloud) |
| `elite.intel.ai.hands` | Keyboard simulation and game control dispatch: presses what the bindings say, never reads or writes the file |
| `elite.intel.bindforge` | The `.binds` file and its rules: `io` (find, parse, watch and edit `.binds` bytes, `SafeXml`, `FileNames`; it writes no game file), `model` (shared binding vocabulary), `rules` (conflicts, reserved chords, auto-assign, the startup check). V1.2 adds `storage` (every write to the game's files: the one backup system, the working copy and the one write path, the edits not applied, APPLY, RESTORE, first-time startup, the check of what changed outside BindForge, read-only mode), `devicefiles` (reading and making each installation's `DeviceMappings.xml`/`.buttonMap` as bytes, and first setup's decision; it writes no game file), `devices` (the user's controllers as BindForge lists them, naming them, onboarding), `install` (finding game installations, Windows and Linux, and which one is being played: on Linux each has its own bindings and journal folders, and Elite-Intel follows the game to whichever it starts in - `docs/02-features/bindforge/linux-several-installations.md`) and `preseteditor` (what a line of `StartPreset.4.start` can hold; editing it is `storage`'s) - see its `PACKAGE.md` |
| `elite.intel.appdata` | Backup Settings and Data (the Services footer): one zip of the databases (`VACUUM INTO` snapshots, which since V2.0 hold the custom commands too - `docs/CUSTOM_COMMANDS_STORAGE.md`), the custom commands' backups folder, player backups and colour themes, with `secret.key` locked by the commander's password (`SealedKey`) or left out. Restore checks and stages it (`AppDataRestore`: refuses a newer version's migrations, forgets the old computer's folders and any LM Studio install record whose folder here lacks its `InstallMarker`, clears API keys this key cannot read, keeps this computer's BindForge installations and first-time-startup flag), then relaunches; the next start swaps it in before the key or database opens (`PendingRestore`), adding BindForge's backups to this computer's rather than replacing them (`MERGED_FOLDERS`). A new data folder in `AppPaths` must join `AppDataArchive.FOLDERS` - except BindForge's working copy, which is BindForge's master and is never backed up or restored over |
| `elite.intel.integration` | The local integration socket (`IntegrationSocket`, `ws://127.0.0.1:7497`, loopback only, typed messages only; the V1.0 debug dumps are gone) and FrameShift Command's link to it (`FrameShiftLink`: registration, page list, `tool_call`/`tool_result` matched by id, 5 s timeout, nothing queued; `announce` lines spoken in the ship's voice in the language they name, length-capped, rate-capped (ordinary and critical apart), ordinary ones cancellable (`announce_cancel`), critical ones mission-critical, each with an id reported `announce_finished` (`MouthSpeech`); V2.0's HGE search, 30 s, its candidate systems numbered on `HgeCandidatesCard`; V2.0's ship builds, `frameshift_list_builds`/`frameshift_build_parts`, shopped for by `BuildPartsShops` and listed on `ShipBuildsCard`/`BuildPartsCard`; V2.0's build engineering, `frameshift_build_engineering`, flown to the first unlocked engineer and kept on `BuildEngineeringCard`, ticked off by `EngineerCraft`; V2.0's engineer search, `frameshift_find_engineer`, for a fitted module matched by `FittedModuleMatch`, numbered on `EngineersCard`; V2.0's "take me there", `alert_destination`, the system of FrameShift's last market alert held two minutes for `navigate_to_frameshift_destination`; V2.0's Powerplay targets, `frameshift_list_power_targets`, numbered on `PowerTargetsCard` while pledged; V2.0's Tactical HUD switch, `frameshift_tactical_hud`, which turns FrameShift's whole HUD on or off through its Enable Tactical HUD setting, and its layouts, `frameshift_set_hud_mode`, saved or for FrameShift's one minute; V2.1's VR cockpit mirror, `frameshift_mirror`, declared only while the user has it enabled, and `frameshift_capture_seat_position`, the seat position its VR panels are placed from; `frameshift_scroll`, its open page scrolled by voice, which a numbered list on the overlay or a connected phone outranks unless FrameShift is named) - see `docs/integration/FrameShiftIntegration.md`, where every partner integration's spec lives |
| `elite.intel.mobilehud` | V2.0's phone HUD server (`MobileHudServer`): the overlay's cards, colours and conversation sent to paired phones on the LAN, `wss://` port 7498, only while the commander's switch is on (overlay settings → Mobile App) and the services run (it is the `MOBILE_HUD` service), display only except VEGA's ears - a phone can pair, say hello, answer a ping, and work the one voice button the commander's mode gives it (Sleep/Wake hands-free, push-to-talk held under PTT; `MobileHudVoice`, a 2.5 s lease on a press), never the game. Self-signed certificate pinned by the phone (`MobileHudIdentity`, BouncyCastle builder, JDK signing), one-time pairing code shown as a QR code, per-phone tokens stored hashed, all in the shared DB (`20003__mobile_hud.sql`). Feeds from `HudFeed`, never the overlay. Advertised over mDNS while on (`MobileHudAdvertiser`, JmDNS, fingerprint in the TXT record), so a paired phone finds a PC whose address changed. Spec `docs/MOBILE_HUD.md`, wire format `docs/integration/MobileHudProtocol.md` with its fixtures |
| `elite.intel.announcements` | V2.1's announcement switches: `Announcement` names each kind of line the app speaks unasked, `AnnouncementGroup` the group it sits in on Commander → Announcements (Combat, Exploration, Navigation, Trade and mining, General), crew or not. A subscriber asks `AnnouncementManager.allows(...)`, which answers for the line and its group together, just before it speaks and never before it records. A new unasked line takes one of these or a new constant, which needs a case in both switches of `AnnouncementManager`, a line in `CommanderTabPanel.announcementToggles` (`AnnouncementTogglesTest` fails without it), a label in every `gui*.properties`, and no migration (`announcement_switch`, no row = on). A line whose words are fixed goes through `Announcer` (`say`/`critical`/`announce`), never straight to `EventNarrator` or `VegaNarrator.announce`: while the commander has "Vary the wording with AI" on (above the groups, off by default, with a token warning when the AI is not local; `AnnouncementManager.isWordingVaried`), VEGA rewords it in the speaker's personality and the commander's language (`RephraseThought`), and it is spoken as written when the model fails, takes over 6 s (`VegaConfig.rephrasePatience`) or fails `RewordingCheck` (a figure or a name changed, or a story added). Pass the proper names in the line to `Announcer`: only those are checked. A prompt change is measured with `RephraseBenchmarkLiveTest` on the local model. A narration with a set format passes the format to `Announcer.wordingOf`, which swaps it for a random `WordingCue`. Always word for word, so not through `Announcer`: the never-switched-off lines below, the neutron boost countdown and the running landing guidance. Never switched off: low fuel, oxygen and health, refuel warnings, reminders, setup and binding warnings, answers to the commander. Switched elsewhere, and so not silenced by "all announcements off": the high grade emissions alert (a setting of each ship), the crew's Remarks (the crew editor), FrameShift's `announce` lines (FrameShift itself). The overlay's Discovery and Exobiology cards follow the discoveries switch alone, not its group |
| `elite.intel.io` | Generic file mechanics, knowing no file format: `AtomicFiles` (replace a file safely) and `FileTrees` (delete a folder with everything in it). Use these, never a private temp-and-rename or folder delete. (`TimestampedBackups` and `FilePoller` were removed with their last callers in BindForge Storage S6 and S4a, 2026-10) |
| `elite.intel.ai.embed` | Shared ONNX embedding model (the alias reflex and the semantic action reducer) |
| `elite.intel.ui` | Swing MVC (`AppView`, `AppController`), the native HUD overlay (`ui.overlay`), and the colour themes (`ui.theme`: `HudPalette` reads the active theme at startup and again when the commander applies one, live - `ActiveTheme.switchTo`, then `AppView` rebuilds the window, so never copy a palette colour into a static; `HudLookAndFeel` is the one look-and-feel setup; the theme editor's preview, `ui.theme.preview`, shows the real components in the draft theme by putting it in place only while they are built and painted - `ActiveTheme.buildIn`/`paintIn`) - see `docs/COLOR_THEMES.md` |
| `elite.intel.db` | SQLite via JDBI 3 + HikariCP (no JPA); DAOs plus managers |
| `elite.intel.session` | In-memory game/app state (`PlayerSession`, `SystemSession`, `Status`) |
| `elite.intel.setup` | First-run configuration checks (LLM, journal folder, bindings folder), and the first-run setup wizard's screens (`FirstRunStep`; the window is `ui.firstrun`, its state `FirstRunWizardManager`) - see `docs/FIRST_RUN_WIZARD.md` |
| `elite.intel.i18n` | `Language`; the bundles live in `resources/i18n` |
| `elite.intel.devices` | Game controller / HOTAS polling (`DeviceService`: buttons, axes, hats) for push-to-talk and BindForge; `devices.hid` reads each controller's HID description to name its axes (Windows `hid.dll`, Linux `/sys`) |
| `elite.intel.diagnostics` | File-driven diagnostics harness (see the routing-diagnostic skill) |
| `elite.intel.jukebox` | The commander's own music: MP3 playback, the side-chain duck under speech, playlist scanning |
| `elite.intel.crew` | V2.0's crew stations (opt-in per ship): VEGA plus four AI officers named by role - science, navigation, tactical, logistics - each speaking for its part of the game in its own voice and personality. `CrewStation` (the stations), `SpeakingStation` (the station on the thread, a scope like `Database.inCommanderFile`), `Crew` (who speaks: off, every station is VEGA, prompts and voice unchanged). The brain stays one and `CommanderPrompt` stays VEGA's; only narration, query analysis and the fixed callouts (`EventNarrator.say(station, ...)`) speak as a station. `crew.remarks`: each officer's remarks, fixed lines said unasked only while its Remarks box is ticked and the crew is on - see `docs/CREW_STATIONS.md` |
| `elite.intel.community` | `CommunitySync` (V1.2): the daily anonymous stats ping and, while the commander shares (Commander → Massacre Sets, off by default), their massacre sets traded with other installs - an upload to Firebase over REST, and a download of the sets the private nightly job (`SudoKrondor/elite-intel-nightly`) checked and published on the website. See `docs/CROWDSOURCED_MASSACRE_SETS.md` |

### Extension Points

**Adding a new LLM provider**: Implement `LlmProviderAdapter` (request body + response parsing) in
`elite.intel.ai.brain.vega.llm/`, add the vendor to `ProviderEnum` with its display name (that is what the
settings dropdown lists), then fill in the three exhaustive switches that stop compiling without it:
`VegaLlmGatewayFactory.cloudGateway`, its `cloudModel` (what the support bundle reports) and `ApiFactory.getAnalysisEndpoint`. Adapters already exist for Anthropic,
OpenAI, Gemini, Grok, DeepSeek and Mistral (cloud), and LM Studio, which is the only local host.

**The cloud provider is a stored setting** (`game_session.llmProvider`, read through `LlmProviderResolver`),
picked by the commander - never detected from the key's format. `KeyDetector` is frozen and upgrade-only: it
exists so `LlmProviderUpgrade` can fill the provider in once for installs that predate the setting. Never add a
pattern to it for a new key format. A cloud setup with no provider runs on `UnselectedProviderGateway`, so the
services still start and `SetupCheck` can say what is missing.

**Adding a new STT backend**: Implement `EarsInterface`. Use `AudioCalibrator` for RMS thresholds and `AudioFormatDetector` for device detection.

**Adding a new TTS backend**: Implement `MouthInterface`. Run on a separate thread with an internal queue; subscribe via EventBus.

**Adding a journal event**: Extend `BaseEvent`, register in `EventRegistry`, add subscriber in `elite.intel.gameapi.journal.subscribers/`, annotate handler with `@Subscribe`.

**Adding commands/queries**: Add a class annotated `@RegisterCommand` under
`elite.intel.ai.brain.actions.handlers.commands/` (or `@RegisterQuery` under `.../queries/`). `CommandRegistry`
and `QueryRegistry` scan those packages reflectively; `CommandHandlerFactory`/`QueryHandlerFactory` map ids to
handlers for dispatch. The annotation's `station` names the crew station that voices the action's result (untagged
is VEGA; `docs/CREW_STATIONS.md`). Localized trigger phrases go in `ai_action_aliases*.properties`. Every command, query
and custom command is offered only while the commander is in the game (`Status.isInGame()`, any flag raised) **and
the game's window has the focus** (`GameWindowFocus`, in `session.window`, shared with the overlay's auto-hide; a
platform that cannot tell counts as focused). One rule the commander can count on, not a list of exceptions
(2026-12-03): `IntelAction.needsGameInFocus()` is true, and only VEGA's own controls - wake, sleep, interrupt -
override it, because a fresh install starts asleep at the main menu. For development only,
`-Delite.intel.dev.withoutGame=true` (`WithoutGame`) lifts the rule, and `KeyProcessor` then presses a key only while
the game is known to have the focus. A turn that is left with no tool to offer while the game is not ready never
reaches the LLM: VEGA says `handler.common.switchToGameFirst`. An action that wipes
state, or that shares its words with a neighbour ("scroll down", "show the mirror"), can demand a word in the
commander's sentence before it is offered at all: add its localized word stems
to `ai_action_cues*.properties` (`AiActionCues`); both reducers drop it when none of them was said. A command
that destroys stored state the commander cannot get back overrides `isDangerous()`: VEGA then asks "shall I
proceed?" (LLM-picked or reflex alike) and the next utterance decides it - a yes runs it, a no or anything else
drops it (`ConfirmationReplies`, `ai_confirmation_replies*.properties`).

**Adding a HUD overlay card**: Implement `HudObjectiveSource` and register it in `HudFeed.defaultSources()`.
The renderer only understands `HudObjective`/`HudRow`, so no C change is needed. `HudFeed` polls the sources for
every HUD display (the overlay, and V2.0's phone app): all the cards, ranked, live card first. A list longer than the
overlay's 8 rows gives every row plus the page the commander turned to (`HudPage`); the overlay cuts the page out.

**Adding a VEGA grounding fact**: Implement `MemoryFactSource` and annotate it `@RegisterMemoryFactSource`
under `elite.intel.ai.brain.vega.memory.facts.sources/`; `MemoryFactSourceRegistry` scans that package reflectively.
The source decides its own relevance (`isRelevant`), and `isAmbient` marks the ones that speak on every commander
turn rather than in answer to a subject - ambient sources are gathered last, so a fact answering the commander's
actual question keeps its slot when the block fills. `MergedFactCandidates` caps the block at 6 facts total and 2
per source; pay for a new source by cutting an old one rather than raising the cap. Read live state from the
managers, keep each line one short English sentence, and stay silent when there is nothing to say.

### Event System

- Publish: `GameEventBus.publish(new SomeEvent(...))` for game/AI events, `UiBus.publish(...)` for Swing
- Subscribe: annotate methods with `@Subscribe` (e.g. `onUserInput`, `onStatusChanged`)
- Registration: `SubscriberRegistration.registerSubscribers()` scans `SCANNED_PACKAGES` at startup via
  reflection; singletons call `GameEventBus.register(this)` in their constructor. A class in a scanned package
  that must NOT be on the live bus is marked `@PreScanOnly`.

**Key events**: `UserInputEvent` (STT output), `NormalizedUserInputEvent` (cleaned commander phrase),
`VocalisationRequestEvent` (text to speak), `LoadSessionEvent` (session init), `IsSpeakingEvent` (mic gate),
`GameEvents.StatusEvent` (Status.json telemetry).

### Local LLM

**LM Studio** is the only local host. It stores its address and command model (`getLmStudioAddress` /
`getLmStudioCommandModel`); a fresh install ships with the model name **empty**, so nothing is configured
until the commander picks one.

Ollama was dropped in V1.1 maintenance (too slow for the VEGA pipeline; support for it amounted to
"use LM Studio"). Its client, adapter, analysis endpoint, settings and schema columns are gone, along with
the `localLlmProvider` selection that only ever chose between the two — do not reintroduce a local-provider
switch for a single host.

**Install assistance (V1.2)** - `ai.brain.inference.lmstudio.install`, spec in `docs/LM_STUDIO_INSTALL_ASSISTANCE.md`.
A button under the LMStudio Setup fields installs LM Studio (its official script; `~/.lmstudio-home-pointer` for a
chosen drive), downloads and loads the model, and saves Address and Model - shown only when NVIDIA cards of compute capability 8.6+ (each counted from 7,500 MiB) have 15,500 MiB+, on one card or
together (`GpuRequirement`: a 16 GB card holds the game and the model; lowered from 24 GB on 2026-11-28), or - as a
beta the install dialog warns about - AMD cards
meeting the same memory bar (`AmdCards`: sysfs on Linux, registry and the GPU
memory counter on Windows). An
install the app made is recorded (`lm_studio_install`, a shared table) and proven by an `InstallMarker` file in its
home; only such an install is started and stopped with the services (`LmStudioHost`, service `LOCAL_LLM_HOST`,
before `VEGA`) and offered for uninstall. An LM Studio the commander set up themselves is never managed.

V1.1 is built around **`gemma-4-e4b`**, because the VEGA pipeline needs tool calling. `LocalLlmModelCheck`
warns at startup when a local model other than that is configured, and `SetupCheck` warns when no model is
configured at all. `gemma-4-26b-a4b` is also accepted, silently (commanders with the hardware report it works;
it is untested here, so the warning does not name it).

**A model named `eibridge/...` is a bridge** (prefix agreed with its developer, 2026-12-20): a third-party program
posing as LM Studio that relays VEGA's requests to some other model, such as a prepaid subscription to a big cloud
one. In place of the Gemma warning it gets one notice (`speech.llmBridgeNotice`: behaviour cannot be predicted, and
the bridge is the commander's to sort out), said the first time a bridge is seen and stored in `quieted_notices`, so
only Reset warnings brings it back. The support bundle names it a bridge, and the app's own LM Studio is not
started for it (`LmStudioHost.brainIsLocal`). Never change the prefix: bridges in the field send it.

`qwen3.5-4b` was tried as a smaller alternative and rejected (2026-12-11): on the NaturalSpeech suites it routes
nearly as well, but it invents a required amount ("increase speed" ran with 10) instead of asking for it.

### Database

SQLite via JDBI 3 + HikariCP, with versioned migrations in `app/src/main/resources/db-migration/`. Never edit an
applied migration; add a new numbered one.

**Two databases, two migration trees.** The shared file (`database.db`: settings, user preferences, catalogues and
everything learned about the galaxy) is built by the top level of `db-migration/`. Each commander has a file of their
own, `cmdr_<FID>.db`, built by `db-migration/commander/` and attached as `cmdr` on every pooled connection, so DAOs
keep unqualified table names. A table lives in exactly one file (`MigrationLayoutTest` enforces it), and no shared
migration after `11000` may touch a commander table. `CommanderSplit` moved the commander tables out once, at
v1.1.0020, and its `COMMANDER_TABLES` list must match the commander tree. The commander comes from the newest journal
that names one (`JournalCommander`), or `pending` before any does. When the game loads a different commander,
`JournalParser` calls `CommanderSwitch` *before* publishing that `Commander`/`LoadGame` event, so the new file is open
before any subscriber writes; the first real commander adopts the `pending` file. Pre-scans read only the open
commander's journals (`JournalCommander.newestOfCurrentCommander`).
Work that must write another commander's file while the game runs one (the journal import) wraps itself in
`Database.inCommanderFile(fid, ...)`: every manager called on that thread lands its commander tables in that file,
other threads keep the open commander's. Never switch the app's file for it.

**Shared tables with a commander half.** `material_names` (inventory → `material_inventory`), `hunting_ground`
(forgotten → `hunting_ground_forgotten`), `exo_mastery_body`/`_species` (→ `exo_mastery_harvest`/`_sample`) and
`location` (discovered/mapped/bio-survey/partial-samples/home flags → `location_visit`) stay shared; what the
commander did lives in their file and the DAOs join it back. Location flags are split and merged in Java
(`LocationFlags`), never with SQLite's JSON functions, because location queries `LIKE`-match Gson's pretty-printed
text; `LocationDao` reads go through the `WITH_VISITS` CTE, which shadows `location`.

Migration numbers are banded by release, and the **first two digits are the version**: **`11XXX` = V1.1**,
**`12XXX` = V1.2**, **`20XXX` = V2.0**, **`21XXX` = V2.1**, which leaves 1000 numbers per release. A new V2.0
maintenance migration continues the `20XXX` band, and a new V2.1 one numbers from `21000`. Files written before this rule keep their numbers and are never renamed
(`000XX` = V1.0, `010XX` = early V1.1, ending at `01058`). They all sort before `11000`, so the order stays
correct. Files are applied in filename order (`DatabaseMigrator` sorts them into a `TreeSet`), and the bands
sort correctly as long as each stays inside its own range. `schema_migration` records each file by name, so a
`20XXX` file added in V2.0 maintenance after V2.1's `21XXX` files exist is still applied when the merge brings it
into V2.1. The rule runs out at V2.9 (`29XXX`): a V2.10 has no band and needs a decision first.

**No semicolon may appear inside a migration's comments.** `DatabaseMigrator` splits the file on a semicolon at
end of line *before* comments are stripped, so one in a comment cuts the file mid-sentence and hands SQLite a
statement with no SQL in it.

DAOs are JDBI SQL-object interfaces; callers go through a **manager** (`MaterialManager`, `TradeRouteManager`,
`ReminderManager`, ...) rather than touching a DAO directly.

**Material and commodity names are learned from the journal.** A symbol the seed does not know is registered
on sight (`MaterialManager.ensureKnown`, `CommodityCatalogue`) and its display name filed under the **game
client's** language (`GameLanguage`, via `NameColumns`) - never any other. A row learned on a non-English client
has no English name: the English column holds the symbol as a stand-in with `english_pending = 1`, and every
reader goes through the DAO's `ENGLISH_NAME`/`SPOKEN_NAME` expressions so the stand-in is never spoken or sent
to Spansh. **A curated migration that ships such a good must UPDATE by symbol and clear the flag, never INSERT
by name**, or the learned row and the curated one will coexist.

**EDDI's names are a fallback, never the name.** Where a language column is empty, readers fall back to EDDI's
community translation in `<column>_community` (migration `20005`, read through `NameColumns.commoditySpoken`/
`materialSpoken`), so a learned name, written into the real column, still wins once the game shows it. Never copy
EDDI's names into the real columns. Ship modules have only the `_community` columns, and they exist only to map
a module said in the commander's or the game client's language back to the English name Spansh matches
(`FuzzySearch.shipModuleSpellings`).

### IntelliJ IDEA Note

Classes discovered via reflection (event subscribers, auto-registered commands/queries) are flagged
as unused because nothing references them statically. Fix: mark their annotations as **entry points**
via Settings → Editor → Inspections → "Unused declaration" → Entry points → Annotations, adding
`@Subscribe`, `@RegisterQuery` (`elite.intel.ai.brain.actions.handlers.queries.RegisterQuery`), and
`@RegisterCommand` (`elite.intel.ai.brain.actions.handlers.commands.RegisterCommand`).

These entry-point annotations are stored in `.idea/misc.xml` under `EntryPointsManager` (not in the
inspection profile), which is checked in so everyone shares them — `.gitignore` ignores `.idea/*` but
re-includes `!.idea/misc.xml`. Add new reflection-marker annotations to that list and commit `misc.xml`.
