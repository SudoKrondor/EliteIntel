# Elite-Intel Platform Map

**Replaces:** the entire `01-core-platform/` section of the EDO StellarCore documentation
(`platform-overview.md`, `services.md`, `plugin-system.md`, `shell-ui.md`, `lifecycle.md`,
`out-of-process-plugin-contract.md`, `application-folder-structure.md`).

Those documents specified a host shell that had to be built. Elite-Intel is a host that already exists. This
document maps every service and platform concept the BindForge and StarVizion specs depend on onto what
Elite-Intel actually provides today — with the gaps called out honestly rather than assumed away.

Every cross-reference in the ported feature specs that used to point into `01-core-platform/` now points at a
section of this document.

> **Verified against:** `SudoKrondor/EliteIntel` @ `8a4f535` (`v-1.1.0009`, master).
> Package paths and class names below were read from that tree, not inferred.

---

## Service Map

| StellarCore service | Elite-Intel equivalent | State |
|---|---|---|
| Device Service | `elite.intel.devices.DeviceService` + `eventbus.DeviceBus` | **Exists, complete** |
| File Service | `java.nio` directly, plus the `bindforge.io.Bindings*Service` classes | **Partial** — no central broker |
| Path Service | `elite.intel.util.AppPaths` | **Exists, narrower** |
| Settings Service | `db.dao.GlobalSettingsDao` / `GlobalSettingsManager` (SQLite) | **Exists, different shape** |
| Theme Service | `ui.theme.AppTheme`, `HudPalette`, `HudGlyphs`, `HudForms` | **Exists, not a service** |
| Logging Service | SLF4J/logback as used throughout the app | **Exists** |
| Network Service | per-caller HTTP (EDSM / Spansh integrations) | **Exists, unbrokered** |
| Game Detection Service | — | **Absent — and no longer needed** |

---

## In-Process, Not Out-of-Process

The single most consequential difference.

StellarCore specified isolated plugins that could not touch the filesystem, could not see each other, and
talked to the shell only through declared service interfaces — an arrangement designed to let strangers ship
plugins safely, and the reason `out-of-process-plugin-contract.md` existed at all.

**None of that applies here.** BindForge and StarVizion become packages inside the Elite-Intel application,
compiled into the same JAR, running on the same JVM, free to call any class in the codebase and publish on any
of the six event buses in `elite.intel.eventbus`.

What this deletes outright:

- The plugin manifest, discovery, query, and staged-load protocol.
- The allowed-domains network sandbox.
- The prohibition on direct filesystem access.
- Plugin-to-plugin isolation — and therefore the entire obstacle
  [telemetry.md](../03-data-models/telemetry.md) was originally written to work around.

What this costs: the isolation was also a *discipline*. Nothing now structurally prevents BindForge from
reaching into StarVizion's internals, or from writing a file without going through a backup path. That
discipline has to be maintained by convention and code review instead of by architecture — see
[Data Integrity Principle](#data-integrity-principle), which is now a rule rather than a guarantee.

Elite-Intel's contribution rules also forbid PRs that require users to set up external dependencies, that add
JNI to unsigned libraries unavailable on both Windows and Linux, or that read or modify in-game memory. Any
BindForge or StarVizion design that assumed a free hand with native code must be checked against those rules.

---

## Feature Registration

Elite-Intel has no manifest. A feature is a Swing tab registered in the UI layer alongside the existing ones —
`ui.screen.BindingsTabPanel`, `ActionsTabPanel`, `CommanderTabPanel`, `ServicesTabPanel`, and so on.

BindForge and StarVizion each become a top-level tab. There is no versioned self-description, no declared
service list, and no required-services negotiation. The nav-order and settings-tab-ordering rules in the
StellarCore specs have no equivalent and can be dropped.

---

## Feature Lifecycle

There is no staged plugin load (Stage 1/2/3), no unload, and no dirty-state gate blocking shutdown.
Tabs are constructed with the UI and live for the process lifetime.

**Consequence for the ported specs:** BindForge's *Unsaved Work on Exit* dialog (**Go back / Discard / Apply**,
2026-10-24) does not get invoked by a host lifecycle hook,
because there is not one. It has to be wired to application shutdown — and to tab-switch away from
BindForge — by BindForge itself.

Two triggers, not one, and they are not equally trustworthy. A tab switch is an ordinary UI event
BindForge controls. Application shutdown is not: a crash, a kill, or a Windows session ending runs no
handler at all.

**A crash loses edits not applied, and that is accepted** (2026-10-24, Alan): *"we cannot, and should not, cover
the possibility that the user's computer crashes and loses unapplied edits."* There is no draft copy and no saving
as the user goes — edits stay on screen until APPLY ([storage.md](../02-features/bindforge/storage.md) rule 6). The
game's files and the working copy are untouched by a crash; only the unapplied work is lost. *Until 2026-10-24 this
section argued for writing a draft eagerly so a crash lost nothing.*

---

## Status Badges

StellarCore gave each plugin a nav badge (None / Running / Warning / Error) that it set on its own left-nav
button. Elite-Intel's tabbed UI has no such affordance today.

The ported specs rely on this in a few places — most importantly BindForge raising an **Error** badge on
destructive-change detection. Some visible equivalent is needed; a badge on the tab title is the obvious
candidate, but it does not exist yet and would be new UI work. **Flagged as an open item.**

*Updated 2026-09-20:* `HudTabbedPane` has no badge. The app's existing workaround is the count in the tab
title — *USED BINDINGS (252)* — which serves the Anomalies count outright; a destructive-change **Error** state
is the case a count cannot carry. See [the UI component map](../02-features/bindforge/ui-component-map.md#4-a-badge-on-a-tab).

---

## Device Input

**This is the strongest part of the port.** `elite.intel.devices` is, in substance, the Device Service the
StellarCore spec described — already built, and already in the tree.

From `elite.intel.devices.PACKAGE.md`:

- SDL3 (via LWJGL3) polled on a dedicated platform thread, `POLL_INTERVAL_MS = 16` (~60 Hz).
- Publishes on `DeviceBus`: `DeviceConnectedEvent`, `DeviceDisconnectedEvent`, `DeviceAxisEvent`,
  `DeviceButtonEvent`, `DeviceServiceStateEvent`, `DeviceDuplicateWarningEvent`.
- **Axis range is normalised to [−1.0, +1.0]** — exactly the range the StarVizion spec assumes.
- Delta-only publication: axes on value change, buttons on press/release transition only.
- `model/DeviceIdentity` carries VID/PID and a `bindsHexId` that matches the `Device=` attribute in
  `.binds` axis XML. **Corrected 2026-10-02: it does not *resolve* anything** — it is a bare record with no
  factory, nothing in the tree constructed one, and `DeviceService` reads VID/PID from SDL only for its own
  duplicate check, into a private map it never publishes. So the correlation was *described* rather than
  solved, and a consumer derives it from `Device.guid`, which is what `PACKAGE.md` says to do. BindForge's
  `DeviceIdentities` does it, confirmed against four real controllers — see
  [the device list](../02-features/bindforge/alias-designer.md#my-devices).
- `model/ButtonInputMapper` translates SDL3 indices to `.binds` tokens (`Joy_N`, `Joy_XAxis` … `Joy_RZAxis`).
- **Which axes and hats a controller has — added 2026-10-10 (A8b).** `DeviceService.description(deviceId)`
  names each controller's axes by the game slot they take, read from its HID description, and its hat count —
  what SDL's counts alone cannot say. See
  [the Alias Designer spec](../02-features/bindforge/alias-designer.md#which-axes-and-hats-a-controller-has--2026-10-10-alan).
- Duplicate VID/PID devices are detected and warned about, with `usbPath` available to tell two identical
  units apart — which is precisely the open question the StellarCore conflict notes raised.
- Explicitly read-only: the package never writes to the game or to `.binds`.

**Divergences the ported specs must absorb:**

1. **Push, not snapshot.** StellarCore specified axis values held in a current-state snapshot that StarVizion
   would read at render frame rate. `DeviceService` *pushes* delta events instead and keeps no queryable axis
   snapshot. StarVizion must maintain its own current-value cache fed from `DeviceAxisEvent`. This is a small
   piece of work, but the spec's wording ("it just reads the current value") is no longer literally true.
2. **Hat switches — hardware behaviour confirmed 2026-09-06.** A hat reports **one 4-bit value**, logical
   `0–7` for 0°–315°, plus a null state for centred. It is not a set of booleans, so the boolean-per-direction
   model is a translation the input layer has to perform rather than a reading it can take. Confirmed on two
   DualShock 4 controllers; `PACKAGE.md` still documents no hat handling, so **where that translation happens
   is still unverified in code.**
3. **Axis ceiling.** `axisToBindsToken` throws for index ≥ 6. Devices with more than six axes — plausible on a
   Virpil or VKB setup — have no `.binds` token mapping. Affects BindForge more than StarVizion. *A
   DualShock 4 reports exactly six, so the ceiling is reached by an ordinary gamepad, not only by exotic
   hardware.*
4. **Keyboard and mouse — corrected 2026-09-07; this entry was half wrong.** `DeviceService` covers
   joysticks, HOTAS, gamepads and pedals, and does not enumerate keyboard or mouse. But **BindForge's
   keyboard capture is already solved elsewhere in the tree**: `util.KeyCaptureMapper` turns a Swing
   `KeyEvent` straight into an Elite token, driven through a `KeyEventDispatcher` by
   `ui.dialog.AssignKeyboardBindingDialog`. On Windows it maps **PS/2 scan codes** rather than characters,
   so it captures physical key position and is layout-independent by construction — which is exactly what
   the [non-ASCII layout problem](../02-features/bindforge/domain-knowledge/EliteDangerous-BindsFileFormat.md#55-keyboard-codes)
   needs. Linux falls back to VK codes assuming QWERTY positions.

   **Mouse has no capture path, and does not need one** — see
   [Bind Editor](../02-features/bindforge/bind-editor.md#mouse-inputs-are-chosen-not-captured).

   **What remains genuinely absent is focus-independent capture for StarVizion.** BindForge's dialog has
   focus while it listens, so Swing-level events are enough. A HUD that shows keys pressed *while the game
   has focus* is a different problem, needs a platform hook, and is constrained by Elite-Intel's rules on
   native code. `ui.inputmonitor.overlay.KeyboardReadout` is the place to look first.

**Prior art already in the tree:** `elite.intel.ui.inputmonitor` — `InputMonitorTabPanel`,
`InputMonitorPalette`, `model/DeviceAxis`, `model/DeviceButton`, and an `overlay/` package containing
`ReadoutWindow`, `AxesReadout`, `ButtonReadout`, `CounterReadout`, `KeyboardReadout` and their settings
dialogs. This is a working, small-scale ancestor of StarVizion. It should be read closely before any
StarVizion implementation begins — it is the most direct evidence of what the host will comfortably support.

---

## File Access

Elite-Intel has **no central file broker**. There is no Controlled Replace pattern, no shared backup-then-write
service, no archive/restore service, and no Watch Path facility available generically. *`elite.intel.io.FilePoller`
(2026-10-11) said which files changed; it was removed with its one caller in Storage S4a (2026-10-26).*

What exists instead is BindForge-shaped already, and since 2026-10-03 it lives under `elite.intel.bindforge`
(it moved out of `elite.intel.ai.hands`, which now only presses keys):

| Class | Role |
|---|---|
| `io.BindingsLoader`, `io.KeyBindingsParser` | read and parse `.binds` |
| `io.BindingsWriter` | edit a `.binds` held in memory - reads and writes no file since Storage S5 (2026-10-28) |
| ~~`io.BindingsWorkingCopyRepository`~~ | ~~the working copy concept~~ — removed in Storage S5 (2026-10-28): the working copy is `bindforge.storage.WorkingCopy`, and the edits not applied are `bindforge.storage.Edits` |
| ~~`elite.intel.io.TimestampedBackups`~~ | ~~timestamped backups~~ — removed in Storage S6 (2026-10-28) with its last caller, the preset file's own history: every backup is `bindforge.storage.Backups`' |
| `elite.intel.io.AtomicFiles` | safe replace: temp file, flush, rename over the target |
| ~~`io.BindingsApplyService`, `io.BindingsApplyException`~~ | ~~apply-to-game with typed failure~~ — removed in Storage S5 (2026-10-28): APPLY is `bindforge.storage.Apply`, through `WritePath` |
| `io.BindingSaveResult`, `io.EditedBinds` | the outcome of one binding edit, and the file's bytes after it |
| `io.BindingsMonitor` | external-change detection for the bindings folder (`WatchService`) |
| ~~`elite.intel.io.FilePoller`~~ | ~~polled change detection for files another process writes~~ — removed in Storage S4a (2026-10-26) with its one caller, `devicefiles.DeviceFilesMonitor`: BindForge does not watch the files ([overview](../02-features/bindforge/overview.md#external-change-detection--2026-10-23)) |
| `rules.BindingConflictScanner`, `rules.BindingConflictRules` | conflict detection |
| `model.BindingSection`, `model.BindingDisplayNames` | in-game section, group and row label for a `.binds` tag |
| `db.dao.BindingConflictDao`, `db.managers.BindingConflictManager` | conflict persistence |

This is a substantial head start and a substantial constraint: BindForge is not being written on a blank page,
it is being grown out of an existing implementation whose choices it must either adopt or deliberately replace. **The
single most important next task is a detailed read of `elite.intel.bindforge.io`/`.rules` against the ported
[BindForge specs](../02-features/bindforge/overview.md)**, to determine what is reusable, what conflicts, and
what must be rewritten.

**Gaps against the ported specs:** the Backup and Restore operations (a backup is a dated zip, of one of four kinds, since 2026-10-24) that BindForge's
File Manager is built on have no equivalent and must be written. ~~`DeviceMappings.xml` and `.buttonMap` handling
appears absent entirely — BindForge's Device Identity and Button Map domains are greenfield.~~ Built since, in
`elite.intel.bindforge.devicefiles` (Core C1–C3 and C5, 2026-10-04 to 2026-10-11).

---

## Game Detection

**Absent, and nothing needs it.**

A search of the tree for process detection (`ProcessHandle`, `tasklist`, `pgrep`) finds only
`WindowsNativeKeyInput` and `Updater` — neither detects Elite Dangerous running. Elite-Intel cannot tell you
whether the game is up.

This was the port's single blocking dependency, because BindForge's **Dormant Mode** hard-blocked writes for the
whole time the game was running. **Dormant Mode was removed in August 2026**, and with it the only consumer of
game-process detection. See
[BindForge — Writing While the Game Is Running](../02-features/bindforge/overview.md#writing-while-the-game-is-running).

Note that StarVizion's mode-based visibility is **unaffected**: it keys off journal *events*, which
`gameapi.JournalParser` already delivers, not off whether the game process exists.

If a future feature does need it, the options remain: infer from journal activity (cheap, cross-platform, but
stop-detection is a timeout inference), or poll `ProcessHandle.allProcesses()` for the known executable names
(more code, unambiguous both ways).

---

## Path Resolution

`elite.intel.util.AppPaths` already provides, under the OS application-data base:

```
elite-intel/db                       getDatabasePath()
elite-intel/working-copy             getWorkingCopyDir()
elite-intel/custom-commands          getLegacyCustomCommandsFilePath() (V1.2's file, moved into the database)
elite-intel/custom-commands/backups  getCustomCommandsBackupDir()
elite-intel/playerbackups            getPlayerBackupsDir()
elite-intel/diagnostics              getDiagnosticsDir()
```

Note that `getWorkingCopyDir()` already exists — the working-copy location BindForge's specs describe is
provisioned. *It was `elite-intel/bindings` and `getBindingsWorkingDir()` until Storage S8R4 (2026-10-31).* *`getBindingsBackupDir()` was removed in Storage S6 (2026-10-28): backups go where
`bindforge.storage.BackupDestination` says.*

**Gap:** `AppPaths` resolves Elite-Intel's *own* folders. It does not do game-installation discovery across
storefronts (Steam / Epic / Frontier / Oculus), which the StellarCore Path Service did and which BindForge
genuinely needs for the `DeviceMappings.xml` and `.buttonMap` domains that live inside the game install.
`gameapi.DataDirectoryValidator` is the nearest existing thing and should be examined first. The confirmed
real-world paths are preserved in
[domain-knowledge/EliteDangerous-InstallPaths.md](domain-knowledge/EliteDangerous-InstallPaths.md).

### On Linux the game folders arrive as symlinks - recorded 2026-09-26

`Installer.install4j`'s launcher fragment runs on **every** Linux start, finds the Steam Proton prefix, and
creates two symlinks inside the app's own install directory (`~/.var/app/elite.intel.app`):

| Symlink | Points at |
|---|---|
| `ed-bindings` | the prefix's `Options/Bindings` folder |
| `ed-journal` | the prefix's `Saved Games/.../Elite Dangerous` folder |

**Two consequences for BindForge.**

**The path is not computed at runtime on Linux** - it is a symlink the launcher already resolved. Anything
BindForge writes there arrives through that indirection, and a freshness check or file watcher has to cope
with a path whose target can be replaced between launches.

**That script finds at most one Steam installation**, first match wins, and there are
[four candidate roots on Linux](domain-knowledge/EliteDangerous-InstallPaths.md#5a-linux-has-several-steam-roots-not-one---confirmed-2026-09-26).
It is right for Elite-Intel, which needs one journal to watch. It is not a discovery mechanism BindForge can
reuse, because BindForge needs every installation - and on Linux each Steam root carries its own bindings
folder, not just its own `DeviceMappings.xml`.

**Observed on Krondor's machine, 2026-09-26.** `ls -l ~/.var/app/elite.intel.app` shows both links present
and pointing at **absolute** paths:

```
ed-bindings -> /home/alex/.steam/steam/steamapps/compatdata/359320/pfx/drive_c/users/steamuser/AppData/Local/Frontier Developments/Elite Dangerous/Options/Bindings
ed-journal  -> /home/alex/.steam/steam/steamapps/compatdata/359320/pfx/drive_c/users/steamuser/Saved Games/Frontier Developments/Elite Dangerous
```

Absolute, not relative, and resolved at launch - so the link target is a complete answer on its own, and the
`Frontier Developments` spacing survives into the prefix exactly as on Windows.

### `GameInstallationProvider` - Krondor's proposal, 2026-09-26

**One interface, one implementation per OS.** Krondor: *"if and when we change this for Linux the blast radius
will be only the LinuxGameInstallationProviderImpl class and not all over the code in a bunch of IF/ELSE
mess."* Everything that needs a game file asks the provider; nothing else in BindForge branches on operating
system.

| Implementation | How it finds installations |
|---|---|
| Windows | the storefront discovery in [InstallPaths](domain-knowledge/EliteDangerous-InstallPaths.md) - registry, `libraryfolders.vdf`, Epic manifests and the new launcher's install log, the Frontier default locations |
| Linux | enumerate the [four Steam roots](domain-knowledge/EliteDangerous-InstallPaths.md#5a-linux-has-several-steam-roots-not-one---confirmed-2026-09-26), resolving symlinks and de-duplicating by real path |

**"Primary" on Linux is a narrow, local thing — and it is not a primary install.** Krondor's
[proposal §2](../multi-install-proposal.md#2-installations-your-side-elite-intel-keeps-the-master-copy) is
flat about the general case: *"No install is primary... it lives in a game folder, so a patch can wipe it
too. No file inside a game install can be the source of truth."* Naming one install primary would rebuild the
thing the master replaced.

**What Linux actually needs a name for is different:** which installation's Proton prefix Elite-Intel is
currently reading, because on Linux the bindings folder lives inside one. It has an exact definition and it is
already on disk — the installation `~/.var/app/elite.intel.app/ed-bindings` resolves to (Krondor,
2026-09-26). Worth more than a heuristic: the launcher already picked one and Elite-Intel is already watching
its journal, so agreeing with it costs nothing and disagreeing would be confusing. On Krondor's machine that
is `.steam/steam`, the native install.

**Windows has no equivalent and must not pretend to.** One shared bindings folder, no launcher symlink,
nothing to point at — so a `primary` flag there would be false everywhere, or true on whichever installation
detection happened to return first. When the Linux provider is built, the concept gets named for what it is
(the installation Elite-Intel is reading) rather than a general "primary" that invites a caller to treat it as
authoritative.

**The contract must not assume one bindings folder.** This is the trap the interface exists to avoid, and the
easiest one to design straight into it. If the provider exposes a single `getBindingsFolder()`, it has baked
in the Windows model, and Linux - where the folder lives inside each Steam installation's Proton prefix -
cannot be expressed without the if/else the interface was meant to remove. **Hang the bindings folder off the
installation, not off the provider.** Windows then returns the same shared folder for every installation it
reports, which is true, and Linux returns a different one per installation, which is also true. Callers write
one loop either way, and Windows becomes the special case internally rather than in every caller.

So an installation should be able to answer, at minimum: where its `DeviceMappings.xml` is, where its
`DeviceButtonMaps` folder is, where its bindings folder is, and which storefront it came from. **No `primary`
flag**, for the reason above. Whether `StartPreset.4.start` hangs off the installation or the provider follows the
same rule as `.binds`, because they live together.

**Where it goes:** `elite.intel.bindforge.install`, per the package decision, beside the `.binds` code in
`bindforge.io` and `bindforge.rules` and **not** in `elite.intel.ai.hands`, which only presses keys.

**The arrangement it isolates is not final.** Krondor is weighing inverting the Linux symlinks - real
bindings and journal folders in the app's install directory, each Steam prefix linking to them, so all three
installations share one set. Under that, every Linux installation reports the **same** bindings folder, which
is what Windows does today. A provider whose installations each carry their own folder handles both without a
line changing; a provider with one `getBindingsFolder()` has to be rewritten for whichever arrangement it did
not assume. *"As long as windows vs linux coupling is isolated we will not have to re-do code in BindForge
when/if that change comes."*

**One side-effect worth weighing before inverting them.** The game validates **every** `.binds` in the
bindings folder, not only the active one, and rejects the whole binds file when one names a device the
install's `DeviceMappings.xml` does not define -
[measured 2026-09-22](../02-features/bindforge/domain-knowledge/EliteDangerous-DeviceMappings-ButtonMap.md#12b-what-happens-when-a-device-name-has-no-entry--measured-2026-09-22).
On Windows, where the folder is already shared, that is exactly how one install ended up falling back to
KEYBOARD & MOUSE while its neighbour was fine. Linux is immune to that today **because** the folders are
separate. Sharing them would import the failure onto Linux, where `DeviceMappings.xml` still differs per
installation.

**Status: accepted in principle, not yet designed.** No code exists. The Linux half also rests on a
consequence nobody has observed yet - see
[testing-required item 8](../00-overview/testing-required.md#core-platform).

---

## Settings Storage

Settings live in SQLite via `db.dao.GlobalSettingsDao` / `db.managers.GlobalSettingsManager`, with
`ShipSettingsDao` for per-ship values — not per-plugin isolated files.

The StellarCore isolation guarantee ("a plugin's settings physically cannot collide with another's, since they
are different files in different folders") does not hold. ~~BindForge and StarVizion settings live in the same
store as everything else and must be namespaced by key convention.~~

**Corrected 2026-09-20: there are no keys to namespace.** That sentence assumed a key–value store, and
Elite-Intel does not have one. Read from the tree:

| Table | Shape | Holds |
|---|---|---|
| `game_session` | one row, one typed column per setting | most app-wide settings — API keys, audio, LLM, push-to-talk, overlay, `keyInputDelayMs` |
| `global_settings` | one row (`id = 1`, seeded by its migration), one typed column per setting | the automation toggles |
| `ship_settings` | one row per ship | per-ship values |
| `player` | one row | user details, and `bindings_dir` |

**A setting is a column**, added by a numbered migration with a comment saying why, and a default chosen so
existing installations keep their behaviour. Names are camelCase, and related settings already share an
informal prefix — `lmStudio*`, `pushToTalk*`, `localLlm*`, `noiseReduction*`. So the question was never
*"which key prefix"* but **"which table, and what column names."**

### A `bindforge_settings` table — built 2026-09-28

**Proposed 2026-09-20, approved by Krondor 2026-09-22, built 2026-09-28** —
`12000__bindforge_settings.sql`, `elite.intel.db.dao.BindForgeSettingsDao` and
`elite.intel.db.managers.BindForgeSettingsManager`, with `BindForgeSettingsManagerTest` pinning the round
trip. **The settings are stored but nothing reads them yet**: the launch trigger and the destination
lookup in `PlayerBackupService` are still to build. *(2026-10-24: the auto-backup switch and Edit History retention
were removed — the startup backup cannot be switched off, and Edit History was folded into backups; see
[File Manager — Settings](../02-features/bindforge/file-manager.md#settings).)* He set the shape:

> *"We are NOT using .INI files for settings. we are using SQLite same as Google Chrome, Mozilla Firefox and
> others. This provides us a way to version and modify things with new releases without messing with ugly
> REGEX. Do settings go to Database, never in to .INI or .JSON files. Exception is Custom Commands, because
> they can be shared between users."*
>
> *"For bind-forge settings create a singleton manager, DAO and database SQL table/column. Sounds like there
> going to be a lot of very bind specific settings that are not directly related to game session or app
> settings. Follow the same pattern as SystemSession singleton. Call it BindForgeSettings or something that
> describes what it is at a glance."*

**The Custom Commands exception is repealed (Krondor, 2026-12-18).** Since V2.0, custom commands live in the
shared database like every other setting ([Custom Commands in the Database](../CUSTOM_COMMANDS_STORAGE.md)). Kept as a
JSON file, they gave swallowed entries, duplicates and overrides on import. Sharing never needed the file anyway:
commands are shared through export and import. **The rule now has no exceptions: settings and user data go to the
database, never to an `.ini` or `.json` file.**

**So the shape is settled:** a `BindForgeSettings` singleton in front of its own DAO and its own table,
following `SystemSession`'s pattern — not columns bolted onto `game_session`. He also confirmed the general
rule this sits under: **editing existing classes is fine** *"as long as it does not break existing
functionality or create duplicate code. In case where you see potential code duplication consider
refactoring."*

**BindForge's own settings get a table of their own**, modelled exactly on `global_settings`: one row
(`id = 1`) inserted by the same migration that creates it, one typed column per setting, each with a default.
StarVizion, when it comes, does the same as `starvizion_settings`.

**Why not add columns to `game_session`, which is what most settings do.** Because of who else is in that
file. Over the last 90 days `GameSessionDao` changed in **19** commits and `SystemSession` in **32** — two of
the busiest files in the codebase, and nearly all of it Krondor's. Every BindForge setting added there edits the
same DAO, the same session class and the same long SQL statement he is editing that week. That is precisely the merging trouble the [merge rule](../00-overview/v1.2-scope.md#the-bindings-code-moved-once-to-eliteintelbindforge--2026-10-03)
exists to prevent. A table of its own touches none of his files: the migration, DAO and manager are all new, and
*"new code is free."* `GlobalSettingsDao`, the model being copied, changed in **3**.

**Why not a key–value table.** It would be a second way of storing a setting beside the one the codebase
already uses everywhere — which `CODING_STANDARD.md` names as a design anti-pattern — and it would give up
what columns provide for free: a type, a default, and a migration that says why the value exists.

**The conventions:**

- **The table is the namespace, so columns carry no prefix.** `editHistoryRetention`, not
  `bindForgeEditHistoryRetention` — just as `global_settings` does not prefix its columns with `global`.
- **Table names take `bindforge_`**, in the snake_case every existing table uses. That covers BindForge's data
  tables too, which are records rather than settings: `bindforge_edit_history`, the detected installations,
  and later the deferred Action Groups' user groups.
- **Migrations in the `12000–12499` range** — BindForge's half of V1.2's band, set by Krondor's
  [proposal §4](../multi-install-proposal.md#4-migrations-one-tree-per-file) and accepted 2026-09-24. The first two digits are the
  version, so `11XXX` = V1.1 and `12XXX` = V1.2; V1.2's shared band is split because it has two writers, with
  commander and galaxy work taking `12500–12999`. Files already written keep their old numbers and are never <!-- terminology-ok: names the real db-migration/commander/ tree and Krondor's per-commander work -->
  renamed. An applied migration is never edited.
- **Save every column, and prove it.** `global_settings` saves with `INSERT OR REPLACE`, which resets any
  column the statement does not list to its default. Two of its columns are missing from its save today —
  harmless, since nothing reads either, but it shows how easily a column falls out. BindForge's save lists every
  column, and a round-trip test pins it.

**What does not move.** Settings BindForge inherits by upgrading the editor in place stay exactly where they
are: `game_session.keyInputDelayMs` and `player.bindings_dir`. Moving them would migrate every user's
stored values for no change in behaviour, through the busiest files in the tree. The line is **settings
BindForge introduces**, not *every setting on a BindForge screen*.

**What goes in it** — the three settings [File Manager](../02-features/bindforge/file-manager.md#settings)
specifies:

| Column | Type | Default | |
|---|---|---|---|
| `autoBackupOnLaunch` | boolean | `true` | Player Backups on Elite-Intel launch |
| `backupDirectory` | text | `null`, meaning Elite-Intel's default backup path | where Player Backup archives are written |
| `editHistoryRetention` | integer | `10` | versions kept per file, 1–30 |

`backupDirectory` defaults to `null` rather than a stored path, so the default follows `AppPaths` if it
ever changes instead of freezing whatever path it was on the day the row was written.

**Two questions this raises, both in the spec rather than the schema:**

- **Is Player Backups' age limit a setting?** File Manager's [Retention](../02-features/bindforge/file-manager.md#retention)
  gives *"keep backups for N days," default 30*, but the Settings table does not list it. Either it is a
  fourth column or it is fixed at 30 — the spec should say which.
- **"Settings" means two things in BindForge.** The Bind Editor's
  [Settings mode](../02-features/bindforge/bind-editor.md#settings--settled-2026-09-19) edits the game's own
  settings entries, which live in the `.binds` file and never touch SQLite. File Manager's *"BindForge's settings
  tab"* means BindForge's own preferences, stored here. Per the paragraph below, those preferences belong as a panel on Elite-Intel's Services screen, not a tab inside BindForge — which also keeps the two apart.

The Services UI is `ui.screen.ServicesTabPanel` with panels under `ui.screen.services/`
(`AiServicesPanel`, `AudioServicesPanel`, …). BindForge and StarVizion settings become additional
panels there, following the existing pattern.

---

## Theming

There is no Theme Service and no theme-changed notification. `ui.theme` provides `AppTheme`, `HudPalette`,
`HudGlyphs`, and `HudForms` — a fixed visual language rather than a swappable runtime theme.

**That language is written down**, in [`ED_HUD_REFERENCE.md`](../ED_HUD_REFERENCE.md) — *"the single source of
truth for HUD component design"*, which every UI change is checked against. It names the component for each
job, and it requires any component added to the HUD layer to update the matching section of that file in the
same commit. How BindForge's screens map onto it, and what it lacks, is in the
[BindForge UI Component Map](../02-features/bindforge/ui-component-map.md). *Added 2026-09-20; this section
previously did not mention the canon at all.*

The specs' rule "plugins use theme values and never hardcode colours" still applies as good practice, and
`InputMonitorPalette` shows the established pattern for a feature-local palette: the feature's own names, each
pointing at a `HudPalette` role and never at a literal colour, so the feature follows the user's colour
theme ([COLOR_THEMES.md](../COLOR_THEMES.md)). But live theme switching is not a capability to design against:
a theme takes effect on restart.

**This directly affects the mockups**, which were drawn in StellarCore's own visual language. See
[PORTING-NOTES.md](../PORTING-NOTES.md).

---

## Host UI

Elite-Intel is a **Swing** application (`elite.intel.ui`, MVC per `CONTRIBUTING.md`) using a **tabbed** layout —
not StellarCore's left-nav shell. Every ported reference to left-nav buttons, nav badges, the gear icon at the
bottom of the nav, or a plugin content area has been reworded or flagged.

StarVizion's Vizlets are unaffected: they are frameless always-on-top windows floating outside the host window,
which is orthogonal to how the host arranges itself.

**Relevant precedent for overlays:** Elite-Intel already ships a native overlay. The `overlay/` module is a C
program (`hud_render.c`, `hud_model.c`, `platform_win32.c`, `platform_x11.c`, `platform_openvr.c`) spawned as a
child process and driven over stdin by a tab-separated line protocol — see `overlay/PROTOCOL.md` and
`ui.overlay.NativeHudOverlay` / `OverlayProtocol`. **It includes an OpenVR backend**
(`overlay/third_party/openvr`), which means StarVizion's VR requirement has a real, existing, shipping
implementation path in this codebase rather than a green field. See
[StarVizion — VR Overlay](../02-features/starvizion/vr-overlay.md).

Whether StarVizion should render through that native overlay, through Swing windows like
`ui.inputmonitor.overlay.ReadoutWindow`, or both, is an open architectural decision — and the single biggest
one StarVizion faces in this port.

---

## Default Window Size — Needs Changing

**Raised 2026-09-06. Note only; no code change made.** The symptom is that content is clipped at the
bottom of panels — the Shortcuts panel on the VEGA tab cuts off the credit balance under the date, and
BindForge's pane would be shorter than its mockups assume.

### Measured, not estimated

| | |
|---|---|
| Set in code | `ui.screen.AppView` — `setSize(new Dimension(1200, 920))`, minimum `600 x 500` |
| Actual outer window | 1200 x 920 |
| Actual client area | 1184 x **911** |
| Developer's primary display | 1920 x 1080, **working area 1920 x 1032** (48px taskbar) |

**Only 9px of that is operating-system chrome.** Elite-Intel draws its own title bar, so the title bar,
the ELITE INTEL header and the tab row all come out of the 911. Reading them off a screenshot at that
size: roughly 44 + 48 + 50 ≈ **150px of chrome above the content**, leaving a usable pane around **760px**.

### The target, and why it is tighter than it looks

A usable pane of **850px** is wanted — enough to stop the clipping and to give BindForge's four sections
room. That needs roughly **1010px of window height**.

**A bare bump of the constant to 1010 breaks on the machine that reported the problem.** The window opens
at y=56; at 1010 tall its bottom lands at 1066, past the 1032px working area, so the bottom of the window
— including whatever was being clipped — would sit under the taskbar or off-screen entirely. 1080p is also
the most common gaming resolution, and Elite players frequently run the game on the same monitor.

### Two ways to get the room, and they are not exclusive

**1. Size against the working area rather than a constant.** Something to the effect of *"the smaller of
the desired height and the screen's usable height, less a margin,"* then centre it. That fixes the
off-screen risk on every display, and on a 1080p screen it yields about 1000px — essentially the whole
working area, which means the window is near full-height and must be positioned at the top to fit.
`Screen.WorkingArea` already excludes the taskbar, so this is arithmetic rather than guesswork.

**2. Take it out of the chrome instead.** 150px above the content is a lot for a title bar, a header and a
tab row, and every pixel trimmed there is a pixel the pane gains **without growing the window at all** —
which is the only version of this that helps someone already at full height on 1080p. Worth measuring the
three bands properly before deciding, rather than trusting the screenshot arithmetic above.

The honest summary: **on a 1080p display you cannot have both the current chrome and an 850px pane.**
Growing the window buys some of it; the rest has to come from the chrome.

### Knock-on: the mockups assume 940px

`EliteIntel_Shell_Mockup.html` sets `--view-h: 940px` for the pane under the tabs. The real figure today is
about 760, and about 850 if this is fixed as intended. **The mockups are being reviewed against roughly
180px of vertical room that does not exist**, so any BindForge screen that looks like it just fits does not.
Left as-is pending the decision above, since the right number depends on which of the two routes is taken.

---

## Logging

Standard SLF4J/logback as used throughout the codebase. Features log directly; there is no brokered submission
step. The StellarCore requirement that plugins never write log files themselves is satisfied trivially.

---

## Network Access

No brokered Network Service and no allowed-domains sandbox. Elite-Intel makes its own outbound calls (EDSM,
Spansh) from the code that needs them.

Neither BindForge nor StarVizion requires network access in v1 — both are local-file and local-device tools —
so this gap costs the port nothing.

---

## Configuration Store

The StellarCore "Configuration Store" concept maps onto the SQLite database under `elite.intel.db`. See
[Settings Storage](#settings-storage).

---

## Application Folder Structure

Superseded by [Path Resolution](#path-resolution). Elite-Intel's on-disk layout is whatever `AppPaths`
provides; there is no plugin-subfolder convention because there are no plugins.

---

## Data Integrity Principle

**Carried over, unchanged in intent, weakened in enforcement.**

The rule stands: no write may leave a corrupt, incomplete, or partially-written file. Every operation either
completes fully or rolls back cleanly, leaving existing files untouched and reporting the reason.

What changes is that StellarCore enforced this *structurally* — plugins could not write files, so routing
through Controlled Replace was unavoidable. Elite-Intel has no such chokepoint. BindForge can call
`java.nio.file.Files.write` directly, and nothing stops it.

The principle therefore has to be upheld by the code itself: backup-then-temp-then-atomic-replace, applied
without exception.

### The shared write path is `elite.intel.io` — built 2026-10-03

**One class, and nothing above it knows what a `.binds` file is** (*`TimestampedBackups` was removed in Storage
S6, 2026-10-28, with its last caller*):

| Class | What it does |
|---|---|
| `io.AtomicFiles` | `write(target, bytes)` and `copy(source, target)`. The content goes to a uniquely named hidden temp file beside the target, is flushed to disk, then renamed over it. The temp file is removed if any step fails. |
| ~~`io.TimestampedBackups`~~ | ~~Keeps `<name>.<yyyyMMdd-HHmmss>.bak` copies before a file is replaced, with `-1`, `-2`… when two land in the same second, and pruning to a kept count~~ — removed in Storage S6 (2026-10-28) with its last caller |

*This replaces an earlier note here saying "there is one write path, not a BindForge one — `BindingsBackupService`
and `BindingsWriter` are already it". Neither was: the same temp-then-rename was written out by hand in six
places, and `BindingsBackupService` has since been folded into `TimestampedBackups`.*

**What the six copies disagreed about.** `BindingsWriter` and `BindingsApplyService` used a unique temp name
and deleted it on failure. `BindingsWorkingCopyRepository` (three sites) and `CustomCommandRepository` used a
fixed `<name>.tmp` and never cleaned it up — so two writers on one file collided, and a failed write left a
stray file beside the real one. All six now call `AtomicFiles`, which fixed that in production.

**It also flushes before the rename, which none of the six did.** Without it, a power loss *after* the rename
can leave the target empty on file systems that reorder the rename ahead of the data — the rename trick
quietly stops working. Opening for `WRITE` and writing nothing leaves the timestamps alone, so it is free.

**Why it is not under `bindforge`.** StarVizion will want the same four behaviours, and any later module will
too. Under `bindforge` it would have to either depend on BindForge or copy it — and copying it is how six
versions of four lines came about. Deliberately not named `filemanager`, which would read as BindForge's
[File Manager](../02-features/bindforge/file-manager.md) screen.

**Changes to it are made on `V1.2-BindForge` like any V1.2 code (Krondor, 2026-10-20).** His 2026-10-03 rule
that it was changed only on `V1.1-Release` and merged up, and the 2026-10-12 foundation branch for V1.2's changes
to it and to `bindforge.io` and `.rules`, are both repealed - [AGENTS.md](../../AGENTS.md#branching-model).

**Watching: `io.FilePoller` — built 2026-10-11 (C5), removed 2026-10-26 (Storage S4a)** with `DeviceFilesMonitor`, its
only caller, since BindForge no longer watches the files. Kept as history: it said which of a set of files changed since the last look,
by last-modified plus size, and holds no thread. It polls rather than using `WatchService`, as
`AuxiliaryFilesMonitor` does, because notifications for files another process writes arrive late, get merged, or
never arrive, and a missed one is never recovered. Its first caller is BindForge's `DeviceFilesMonitor`, for the
game-written `DeviceMappings.xml` and `.buttonMap` files.

---

## Lightweight by Default

Partially applicable. Elite-Intel is a continuously-running voice assistant that already polls the journal and
runs STT/TTS — it is not a shell that idles until a plugin wakes it.

The useful residue of this principle: `DeviceService` should not be started unless something needs it, and
StarVizion should not keep Vizlet windows rendering when none are active. The original framing — one plugin's
cost never paid by a user of another — has no meaning in a single always-on application.
