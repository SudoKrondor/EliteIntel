# First-Run Setup Wizard

**Status:** V2.0, branch `V2.0-on-boarding-wizard`. Spec written 2026-12-03. All six slices built the same day
(the wizard window and all seven screens), and the gh-pages Installation page (six locales) describes it. Not yet
tried on a real fresh install, on Linux or Windows.

On a fresh install, Elite-Intel opens a short step-by-step wizard before the main window. It sets up only what the
app cannot work out on its own, ticks off everything it found by itself, and ends on one screen that tells the
commander how to talk to VEGA. VEGA does not speak during the wizard. The one sound is the test voice on the last
screen.

---

## Why this is needed

A fresh install today drops the commander on the main window with nothing guided. What is missing is spoken by
`SetupCheck` once the services start, which assumes the commander already knows what an LLM, a journal folder or a
binds file is. Casual players do not, and they report the app as broken:

- with no LLM set up, VEGA drops all input (`VegaSubsystemGate`), so "it doesn't hear me";
- a fresh install starts asleep (migration `12021`), so "it doesn't answer";
- since 2026-12-03 every command needs the game loaded and its window in focus, so talking to VEGA with the
  Elite-Intel window in front gets "switch to the game first";
- a commander on a stock preset has no `.binds` file of their own, so VEGA's controls are missing and every
  keystroke command fails silently in the game.

---

## Who it is for

Design for the least technical and least patient user possible: someone who has never heard of an LLM, does not read
paragraphs, and clicks **Next** until the window goes away. If it is easy for them, it is easy for everyone.

### Writing rules for every screen

- **One decision per screen.** A title, at most two short sentences, and the buttons.
- **The recommended choice is the highlighted button**, and it is the first one.
- **No jargon.** Never show "LLM", "STT", "TTS", "binds", "journal" or "inference" in wizard text. Say "AI", "your
  microphone", "your controls", "the game's files".
- **No paths unless something failed.** Detected things are a green tick and a plain-language name ("Elite
  Dangerous (Steam) ✓"). A folder path appears only on a screen that asks the commander to find it.
- **Never ask what can be detected.** A screen whose answer was found is shown as ticks the commander can pass with
  one click, or skipped outright when there is nothing to show.
- **Every string in every app language** (`gui*.properties`, keys `wizard.*`), except the language buttons, which
  are each in their own language.

---

## When it runs

### Fresh install only

The wizard runs only when **this start made the shared database**. Upgrades, reinstalls (the data folder survives an
uninstall) and restored backups always bring one with them, so they never see it. A commander who deletes the data
folder to start over gets the wizard, which is right.

- Migration `20001__first_run_wizard.sql` (shared database) creates a one-row table `first_run_wizard` with
  `needed BOOLEAN NOT NULL DEFAULT 0` and `step TEXT`. The `0` is what every existing install gets.
- `Database` notes, before it migrates the shared file, whether that file held no table at all
  (`Database.isNewThisStart()`). Asking the file rather than whether it exists on disk also covers an empty file left
  by a start that crashed before migrating. `App.main` then sets `needed = 1` (`FirstRunWizardManager.markNeeded`).
- `PendingRestore` runs before the database opens and swaps in an existing one, so a restore is never a fresh install.
- **To see the wizard on a development install**, set `needed` to 1 in `first_run_wizard`, or start with an empty
  data folder.

### What is stored, and what is not

Only two things are stored: whether the wizard is still needed, and the screen it reached (`step`). Leaving the
wizard on the last screen sets `needed = 0`.

**Skipped steps are not stored.** They are read from the real state, which is already kept: an LLM that is not set up
is `SetupCheck.llmGapSpeechKey()`, and controls not set up leave `FirstTimeStartup.needed()` true. The main window
already reminds the commander of both, so the wizard adds no second record that could drift.

### Moving around

- **Back** and **Next** move freely between screens. **Next** is disabled until the screen's requirement is met.
  While a screen has work that must end on it (a microphone calibration, which holds the device and writes its
  result when it ends), **Back** is disabled too (`FirstRunPage.busy`).
- A screen whose work is done shows its finished state when revisited ("LM Studio installed ✓", "Controls added ✓")
  and does not offer to do it again.
- **Resume:** `step` is saved on every move. The next start opens the wizard at that screen.
- **Closing the window** asks one question: *"Setup isn't finished. Quit now and continue next time?"* Yes quits
  the app, and the next start resumes. There is no way to reach the main window half set up, apart from the
  explicit skip buttons on the AI and controls screens.

### Hard stops

Three things stop the wizard for good, because the app is useless without them. Each such screen has only the way
forward and **Quit**:

1. no Elite Dangerous installation (screen 2);
2. no journal folder (screen 3), with a wait-and-recheck for a new player (see there);
3. no microphone (screen 4).

---

## Startup order

The wizard runs **before the main window exists and before any service starts**:

- `AppController`'s constructor starts the services (`ToggleServicesEvent(true)`), so it must not be built until the
  wizard is done.
- The language chosen on screen 1 must apply before `AppView` builds its strings.
- The journal pre-scan (`JournalPreScanner.scan`) reads the journal folder, which screen 3 may change. While the
  wizard is needed, `App.main` does not start the pre-scan. Leaving the wizard starts it.

So in `App.main`, inside the existing `SwingUtilities.invokeLater`: if `first_run_wizard.needed`, show the wizard,
and build `AppView` and `AppController` when it finishes (and start the pre-scan). Everything above that line runs as
today: the database, the colour theme, BindForge's startup backup, EDDN, `CommunitySync`, subscriber registration.

`GpuRequirement.forThisPc()` can take as long as `nvidia-smi`'s timeout, so the wizard starts it in the background
when it opens. The answer is ready long before screen 5.

---

## The screens

### 1. Language

**Shown:** always. It is one click.

Ten buttons, each labelled in its own language, never a dropdown: English, Deutsch, Français, Español, Português,
Português (Brasil), Italiano, Polski, Русский, Українська.

**Pre-selected from the operating system:** `Locale.getDefault(Locale.Category.DISPLAY)` maps to `Language`
(`pt_BR` to `PTBZ`, other `pt` to `PT`, `uk`, `ru`, `de`, `fr`, `es`, `it`, `pl`, anything else to `EN`). The screen's
one-line title is written in the pre-selected language. The screen is still shown, because the system language is
often not the one the commander wants (many Germans play in English, many Ukrainians run a Russian system).

**Saves:** `SystemSession.setLanguage`. Everything after this screen, including the wake phrase on the last one, is
in that language.

### 2. Elite Dangerous

**Shown:** always, as ticks when something was found.

Detection is `InstallationRegistry.rescan()`.

**Found one or more:**

> **Elite Dangerous found ✓**
> Elite Dangerous (Steam) ✓
>
> **[Next]**

The wizard does not ask about a second installation. Commanders with two are the technical ones, and BindForge's
Game Install Locations tab is where they add it.

**Found none (hard stop):**

> **We can't find Elite Dangerous on this computer.**
> Elite-Intel works only with the PC version of the game, installed on this computer.
>
> **[Find it myself]** [Quit]

- **Find it myself** opens a folder chooser. The folder picked need not be the installation's own: `GameRootSearch`
  looks three levels up from it and three down into it (breadth first, nearest wins, at most 5,000 folders, so a
  drive's root gives up rather than hangs) for a folder that `GameInstallation.confirmsAnInstall`. What it finds goes
  to `InstallationRegistry.addByHand`. If nothing is found, it says so in one line and stays on this screen.
- On Linux, `asksForWinePrefix()` leads to the same Wine prefix question as BindForge's Add missing
  (`GameInstallLocationsPanel.askForWinePrefix`).
- Consoles and cloud gaming (GeForce Now) cannot be supported, because the game's files are not on this computer. The
  line above says so without naming them.

### 3. Game files

**Shown:** only when something is missing. When both folders check out, this screen is passed over (Next goes
straight from 2 to 4, Back from 4 straight to 2).

The journal folder default is `DirectorySetting.defaultJournalPath()`; the bindings folder default is
`DirectorySetting.defaultBindingsPath()`. On Linux the installer already symlinks both, and there have been no
reports about them.

**The journal folder is good** when it holds any `Journal*.log` (`SetupCheck.hasJournalFiles`). The game writes the
first one the moment it starts, at the splash screen, before any other file (checked 2026-12-03). `Status.json` comes
later, so it is not required.
**The bindings folder is good when it exists**, even with no binds file in it.

**A new player who has not run the game yet** has neither folder. That is not a wrong folder, so the screen does not
send them browsing:

> **Start Elite Dangerous once.**
> As soon as it starts, come back here. This screen will notice by itself.
>
> [Quit and come back later]  *[The folder is somewhere else]*

The screen looks at both folders again every 2 seconds, off the EDT, while it is shown. When the game's first journal
appears and the bindings folder is there too, it moves on by itself. *The folder is somewhere else* is a small link to
a folder chooser for the journal folder, for the rare install with moved folders.

**A bindings folder that is still missing** after the journal folder is good is not a stop either. The screen ticks
the journal folder, notes the line below, and waits for Next:

> Your controls will be set up once the game has made its controls folder.

(Screen 6 then skips, and BindForge offers first-time startup later, as it does today.)

**Saves:** only a journal folder chosen by hand, through `PlayerSession.setJournalPath`, and only when it holds a
journal. Otherwise both stay unset and the defaults stand. The checks are `GameFiles`, which says nothing aloud,
unlike `DataDirectoryValidator`.

### 4. Microphone (hard stop)

**Shown:** always.

The input devices are listed, the system's usual one first and chosen until the commander picks another. The chosen
one has a **live level bar** under the list (`MicLevelProbe`, read straight from the device, because no speech
service runs yet):

> **Say something.**
> Pick the microphone you will talk to, then press Test my microphone.
>
> ◉ The system's usual microphone
> ○ Headset Microphone
> ○ Webcam
>
> ▮▮▮▮▮▯▯▯
>
> **[Test my microphone]**

One bar, for the chosen device only, not one per device: some systems will not open several microphones at once,
and a device busy with the meter could not be calibrated. Picking a device saves it
(`SystemSession.setAudioInputDevice`) and moves the bar to it.

**Test my microphone** runs the calibration on the chosen device. Its prompts replace the screen:

> **Stay quiet for 5 seconds…** then **Now count to 12 out loud.**

They are **shown, not spoken**: `AudioCalibrator.calibrateRMS` takes a `CalibrationPrompts`, which the main window
fills with the spoken one (`CalibrationPrompts.SPOKEN`) and the wizard with one that changes the heading. Each prompt
stays up 1.5 seconds before its recording starts. The outcome is one line under the button, which becomes
**[Test again]**:

- ✓ Your microphone is ready.
- Your room is noisy. It will work, but a quieter room works better.
- Your microphone is too quiet. Raise its level in your computer's sound settings, then test again.
- The test didn't finish. Check the microphone, then test again.

**Next** waits for a test that finished, on the device now chosen; the noisy and too-quiet outcomes still let the
commander on, since the calibration was stored. Picking another device asks for a new test, and forgets the stored
calibration, which belongs to the device it was made on: otherwise Back and Next, or a resume, would read it as done
for the new device. A resume whose saved device is unplugged falls back to the system's usual one, and forgets it the
same way. WHY a button and not
Next: an outcome must be seen before the commander leaves the screen, and a too-quiet microphone is worth a second
try.

**No devices at all:**

> **We can't find a microphone.**
> Elite-Intel needs one to hear you. Plug one in, then press Check again.
>
> **[Check again]** [Quit]

**A device that hears nothing.** When the bar has had nothing but digital silence for 6 seconds
(`MicLevelProbe.isSilence`, the support bundle's rule): a muted cable switch, Windows' *Let desktop apps access your
microphone* privacy setting, or the wrong sound source on Linux:

> This microphone hears nothing. Check its mute switch, and that your computer allows apps to use the microphone.

**A device that cannot be opened** (another program holds it): *This microphone can't be used right now. Pick
another, or close the program that is using it.*

### 5. AI

**Shown:** always. The screen depends on the computer, read from `GpuRequirement.forThisPc()` and
`LmStudioSetupOffer`.

Every variant explains the AI the same way, in one line:

> Elite-Intel needs an AI to understand what you say.

#### 5a. The computer can run the game and the AI together, no LM Studio found

> **Your computer can run Elite-Intel's AI itself.**
> We'll install LM Studio, a free program that runs the AI on your computer. It's a large download (several GB). You
> can carry on with setup while it downloads.
>
> **[Install it (recommended)]**
> [Use an AI online instead]
> *[I have my own AI server (advanced)]*
> *[Skip for now]*

**Install it** opens the install window the Services tab uses (`LmStudioInstallDialog.openAlongside`), but not
modal and with no owner, so it stays up beside the wizard and after it: its folder, free space, steps, download, Stop
and retry are all its own. Once it starts, Next is enabled and the screen says *"LM Studio is being set up in its own
window. You can carry on with setup."*, with a button that brings the window back. `WizardLmStudioRun` holds how it
stands, since the screen is built again each time the commander comes back to it. When the wizard ends with the
install still running, the window is brought in front of the main window. A finished install writes Address and Model
and restarts the brain (`RestartBrainEvent`), which does nothing until the services run. A failure or a stop leaves
one line on this screen, and `CONTINUE_SETUP` on the Services tab's button. The installer already refuses to start
without 10 GB free (`InstallFolder.REQUIRED_BYTES`).

An install of the app's own that stopped part-way (after a quit, say) is offered as *"The LM Studio install isn't
finished"* with **[Finish the install (recommended)]**, whatever the card.

With `MET_BY_AMD`, the screen adds the beta warning the install dialog already gives.

The progress is not repeated on the last screen: the install window shows it. Screen 7 says only that LM Studio is
still being set up, while it is.

#### 5b. The computer can run the AI, and an LM Studio is already installed

> **You already have LM Studio.**
> We'll add the AI model Elite-Intel needs to it. LM Studio must be running whenever you play.
>
> **[Set it up (recommended)]**
> [Use an AI online instead]
> *[Skip for now]*

**Set it up** is `SET_UP_EXISTING`: download and load `gemma-4-e4b`, fill in the Address and Model fields, and
nothing more. The app never starts or stops an LM Studio it did not install. If the model will not load, the likely
cause is an LM Studio too old for it, and the install window's result says so
(`LmStudioInstallDialog.tryAgainKey`): *"LM Studio could not load the model. It may be too old for it: update LM
Studio, then try again."*

#### 5c. The computer cannot run the AI

> **Your computer can't run the game and Elite-Intel's AI together.**
> Elite-Intel will use an AI online instead. We recommend **Claude**: about **$1–3 per 100 hours of play**.
>
> 1. **[Open the Claude Console]**: create an account and add a little credit.
> 2. Create an API key and paste it here: [________________] **[Test]**
>
> *A Claude.ai subscription (Pro or Max) does not work here. You need a key from the Console.*
>
> *[Use a different AI service]* · *[I have my own AI server (advanced)]* · *[Skip for now]*

- **Open the Claude Console** opens `https://platform.claude.com` in the browser.
- The cost is the gh-pages *Cloud LLM Options* page's figure for Claude Haiku ($0.60 to $2.70 per 100 hours),
  rounded for the screen. Keep the two in step when either changes.
- **Test** stores the provider and key, then makes one real call through them (`AiServiceCheck.live()`, VEGA's own
  connection check). Success is a green tick and enables **Next**. A refusal says only *"That key didn't work."*:
  provider error codes are not reliable enough to name a cause. Nothing answering at all is what the wire saw, so
  that one says *"We couldn't reach {provider}. Check your internet connection, then test again."*
- A key that does not test puts back the AI that was in effect before it, if there was one (already set up, a server
  the commander gave, or a key that tested): trying a service online must not cost a setup that worked, and Next
  stays enabled for it. With none before, the key stays stored, the commander's to fix in the Services tab later.
  Next follows the AI the stored settings hold, not which view last showed a tick.
- Choosing Claude stores the provider (`game_session.llmProvider`, Anthropic). It is never detected from the key.
- *Use a different AI service* shows the `ProviderEnum` list with the same key field and Test button, and *Use
  Claude* goes back.

5a and 5b also lead here through *Use an AI online instead*, with the first line replaced by
*"Elite-Intel will use an AI online."*

**Privacy, on every cloud variant**, under the key field:

> What you say to VEGA is sent to Claude. With push-to-talk, only what you say while holding the button is sent.

(The provider's name follows the choice.)

#### Already set up, or nothing to install

An AI already set up (`SetupCheck.llmGapSpeechKey` finds no gap) shows *"Your AI is set up."* with a tick, and Next
enabled. A computer that can run the AI but has nothing the app can install or set up (an LM Studio answering
without an `lms` the app can drive) gets the cloud screen under *"Elite-Intel will use an AI online."*, with *I have
my own AI server* beside it.

#### Advanced: my own AI server

An Address and a Model field, filled with the saved values or LM Studio's defaults, and **[Use this server]**, which
saves them and enables Next. Nothing is tested. No hand-holding: this path is for people who know what it means.

#### Skip for now

The skip button opens one confirmation, because skipping means VEGA does nothing at all:

> **Without an AI, VEGA can't understand anything you say.**
> You can set it up later in Services → AI Services.
>
> **[Go back]** [Skip anyway]

### 6. Controls

**Shown:** always, as a tick when nothing is needed. The work is BindForge's first-time startup; the wizard is a
second door into it.

**How it decides.** BindForge reads `StartPreset.4.start`. A line that resolves to a file in the bindings folder is
a preset of their own, **whatever it is called** (`Custom.4.2.binds`, `myvkb.4.2.binds`, ...). A line that
resolves to a stock file in the game's `ControlSchemes` (`BindsFileOrigin`) is a stock preset. The VEGA required
controls are `AiAccess`'s set.

| Situation | Screen |
|---|---|
| No bindings folder yet (new player, before the training) | Skipped, with the note from screen 3 |
| BindForge's first-time startup already ran (Back and forward again, or a resume) | *"Your controls are set up"* ✓ |
| BindForge is read only (an installation is missing) | Shown, one line: *"Your controls can be set up in the BindForge tab."* |
| No preset file, or a line naming no binds file there is | The same line |
| A file that cannot be read | The reason, then the same line |
| Their own preset, every VEGA control bound and none it presses blocked | **Controls ready ✓** |
| Their own preset, VEGA controls missing, or one it presses blocked with an empty slot | Question A |
| Their own preset, a VEGA control missing or blocked with no free slot or key | The same line, after *"Some of VEGA's controls have no free slot to take a key, or share a key with another control, and only you can change that..."* (`UNFIXABLE_IN_OWN`) |
| A stock preset on any line | Question B |

The decision and the edit are `VegaControlsSetUp` (`bindforge.storage`), pure apart from reading a stock file; the
screen is `ControlsPage`. Every case but the questions leaves Next enabled: the controls are never a hard stop in the
wizard - but VEGA will not start without them (below, *After the wizard*).

**"Blocked" (2026-12-03, Krondor)** means the chord VEGA presses for a control is in a blocking conflict
(`BindingConflictRules.isBlocking`: the galaxy map's pan on UI navigation, Select on quick comms, an interface switch
on UI navigation). VEGA presses a control's Primary, unless the Primary is blocked and the Secondary is not
(`BindingConflictScanner.pressedBindings`). Frontier's `KeyboardMouseOnly` has UI navigation on W/A/S/D, which also
pan the map, and the arrows in the Secondaries, so VEGA presses the arrows and the stock preset needs nothing for it. A
blocked control with an empty slot gets a free chord there from **Add them**; the blocked chord stays, since no existing
binding is changed. The Bind Editor follows the same rule: a blocking clash on a slot VEGA does not press is not drawn
red (`BindingConflictScanner.withoutAvoidedBlocking`), since the assistant already steps around it.

**Question A: their own preset**

> **VEGA needs a few controls that aren't set yet.**
> We can add them to free keys. Your current controls stay exactly as they are.
>
> **[Add them (recommended)]** [I'll do it myself later]
>
> *Later: the BindForge tab.*

**Question B: a stock preset**

> **VEGA needs a few controls that aren't set yet.**
> We'll save your current controls as your own preset and add VEGA's controls to free keys. Nothing you use now
> changes. A backup is made first.
>
> **[Add them (recommended)]** [I'll do it myself later]
>
> *Later: the BindForge tab.*

No count of missing controls is shown. A number invites "which ones?". The *Show which* link is not built.

**After Add them:**

> ✓ **Done.**
> *If Elite is running: open Options → Controls in the game and close it, or restart the game.*

A running game picks up changed binds only after a restart, or after its controls screen is opened and closed.
The game does **not** need to be closed for the write.

**What Add them does**, all through BindForge, never a second write path:

1. `FirstTimeStartup.read`, done once when the screen opens to decide the question, so the write uses the same
   instance. When the installations' device files differ, **Add them** opens the reconcile
   (`FirstTimeStartupFlow.reconcileForWizard`, the BindForge tab's `ReconcileWizard`); closing it goes back to the
   question. In practice that is Linux with several installations. The BindForge tab's installation list is not
   shown: screen 2 found them.
2. In memory, for each `StartPreset` line that points at a stock preset: copy the stock file into a new binds file,
   unchanged, and point the line at it. Lines that point at a file in the bindings folder are left alone.
   - The new preset is named **`Elite-Intel`**, the name the game shows in Options → Controls. Its version numbers
     are the ones in the stock file it was copied from.
   - Lines that name the same stock preset share one copy. In the rare case where lines name different stock
     presets, each gets its own copy, named `Elite-Intel-<stock preset name>`.
   - If a binds file of the player's or the game's already answers to that name, the new one takes the next free
     name (`Elite-Intel-2`). A file that is there is never overwritten.
   - WHY hyphens, not the spaces first written here: BindForge's own name rule (CREATE, RENAME) allows letters,
     digits, `-` and `_` only, and a copy named outside it could not be renamed in BindForge afterwards.
3. `MissingBindingAutoAssigner` fills the missing VEGA controls. It already keeps the game-menu key out of its pool
   with every modifier (whatever key `<Pause>` is bound to opens the game menu with Shift, Alt or Ctrl too) and
   never binds `<Pause>` itself. It must read that key from the **copied** preset, which is the file being written.
   It never changes an existing binding. Each binds file a line names is filled; with a split preset file (General
   on one file, Ship on another) each file gets every VEGA control it lacks, which is more than the game reads from
   it but never wrong.
4. `FirstTimeStartup.write`: the backup first (the first-setup backup is kept forever), BindForge's working copy,
   the write to every installation, and the "first-time startup complete" flag.

Writing through `FirstTimeStartup` is what keeps BindForge consistent: a file written any other way would not match
the working copy, and the next start's check for changes made outside BindForge would report it.

**I'll do it myself later** writes nothing. The flag stays unset, so the BindForge tab offers first-time startup at
its next click, as today. The note under the buttons says VEGA starts once its controls are set.

**After the wizard (2026-12-03, Krondor).** At every start, not only after the wizard, `AppController` reads the binds
file the game uses (`BindingsMonitor.readinessOnDisk`, `VegaControlsReadiness`). When a control VEGA presses is unbound
or blocked, or no binds file can be read, **no service starts** - no AI, no microphone, no voice, so none of the
binding warnings are spoken - and the main window opens on the BindForge tab, its APPLY bar saying *"VEGA starts once
its controls are set"*. Each time the BindForge edits change - an APPLY, RESTORE or first-time startup among them -
and each time the BindForge tab comes on screen, the file is read again; once it is ready the services start by
themselves. Starting them by hand in the AI tab ends the hold too, for the rest of the run, even when it comes while
the launch check is still reading the file (`session.VegaControlsHold`). Anything else in the file - a clash between
two controls VEGA does not press - does not hold VEGA back.

**The fire triggers are the exception (2026-12-19, Krondor).** Primary Fire and Secondary Fire are pressed only by the
honk, the voice command and the ship setting that honks on arrival, and many commanders keep both on a stick and a
mouse with no slot left for a key. They are *optional* (`Bindings.GameCommand#isOptional`,
`bindforge.rules.VegaControls`): auto-assign still fills them where a slot is free, but they never hold the services
back, and without a key they are not spoken as missing at startup or asked about on this screen - a file whose only gap
is a fire trigger is ready (`VegaControlsSetUp.assess`), while *Add them*, asked for another control, still fills them. A
clash on one is announced once, like any other conflict on a control VEGA presses.

The two cases differ in Anomalies, because they differ in what they cost:

- **No key** is a choice many commanders make, and costs only the honk. It is not an Anomaly - a count that never clears
  teaches the commander to ignore the tab - and the AI ACCESS column says *"Only for the honk"*.
- **A key that clashes** is a real fault: the honk *holds* its trigger until the scan registers, so a key it shares with
  Boost or Deploy Hardpoints would do that too, with an outcome no one can foresee. Its row is red in Anomalies like any
  other clash on a control VEGA presses, with Clear to fix it. Any clash counts, not only a *blocking* one - no blocking
  pair holds a fire trigger.

The honk judges its trigger when it runs (`DiscoveryScanner.honk`, `bindforge.rules.KeyAccess`) and presses nothing
unless the key is there and the chord it would press clashes with nothing (`BindingConflictScanner.clashingOnPressed`) -
`pressedBindings` steps around a blocking clash only, so with Fire and Boost on one key it would press that key even with a
clean Secondary. Asked by voice, it says which of the two
stops it; on arrival it stays silent; the ship settings grey out *Honk system on entry* and say why - a missing key in
the information colour, a clash in the warning colour - so the commander can pick a trigger VEGA can press. The fire
group and trigger stay open whether the box is ticked or not, since the voice command honks on them too. A fire trigger one of the commander's custom commands presses is not
optional (`BindingsMonitor.vegaControls`, which reads the custom commands' controls once and hands everything that
judges a file the same `VegaControls`): the commander chose it for a command of their own, so it is judged like
every other custom command's control.

The hold judges the one binds file `BindingsMonitor` reads, while this screen judges every file the preset file's
lines name. With the lines split across files the two can disagree; BindForge's split preset question offers to put
all four lines on one file, which settles it.

Gamepad and HOTAS players still get keyboard keys. Elite-Intel presses keys, so VEGA's controls need them whatever
the commander flies with.

### 7. Ready

**Shown:** always. This is the screen the commander must understand before they leave, so it holds every rule
that makes a working setup look broken, and nothing else.

> **You're ready.**
>
> • Say **"wake up"** to wake VEGA, and **"go to sleep"** when you want VEGA to stop listening.
> • Commands work only while the game window is in front and VEGA is awake.
> • Push-to-talk works best: VEGA hears only what you say while you hold a button. Set it up later in
> Services → Push To Talk and Other Settings.
> • *One line about the AI, at most (below).*
> • VEGA's controls aren't set yet. Elite-Intel opens on the BindForge tab, and VEGA starts once they are. *(Only when true.)*
>
> **[Play a test voice]**
> *Did you hear it? If not, check your speakers in Services → Audio.* *(Once it has been played.)*
>
> *(Windows only)* *Windows blocks Elite-Intel's key presses to a game run as administrator, and says nothing.*
> ☐ **If I run Elite Dangerous as administrator, I'll run Elite-Intel as administrator too.**
>
> **[Finish]**

- **The phrases** are `wizard.ready.wakePhrase`/`sleepPhrase`. `FreshInstallWakePhraseTest` holds the wake phrase to
  `speech.sleepModeStartupNotice`, and `ReadyPagePhrasesTest` holds the sleep phrase to the sleep aliases.
- **Places are named by the tabs' own labels** (`tab.services`, `settings.tab.comms`, `settings.tab.audio`,
  `settings.tab.aiServices`), so they follow a rename. The spec's "Services → Input" and "the Services tab" became
  those labels.
- **The AI line**, the first that is true: LM Studio still being set up in its own window (*"VEGA understands you once
  it's done"*); no AI set up at all (`SetupCheck.llmGapSpeechKey`), which is what skipping screen 5 leaves (*"VEGA has
  no AI yet, so it can't understand what you say. Set one up in Services → AI Services"*); an online AI, named by its
  provider's display name (*"What you say to VEGA is sent to Claude"*, or Gemini, ...). A local AI needs no line.
  The spec had only the cloud line, naming Claude.
- **The controls line is worked out from the files, not from screen 6 being skipped**
  (`BindingsMonitor.readinessOnDisk`, off the EDT): the very check that holds the services back at the main window's
  start, so the line - *"VEGA's controls aren't set yet. Elite-Intel opens on the BindForge tab, and VEGA starts once
  they are."* - says exactly what happens next. *Until 2026-12-03 it was `VegaControlsSetUp.assessFolder`, and a
  preset file the screen could not follow said nothing.*
- **Push-to-talk is recommended but not set up here.** Choosing a button means taking one from the commander's
  controller or mouse that their setup may already use, which is a decision for the main screens.
- **The test voice** is Supertonic's `EMMA`, speaking `voiceTuning.test.sentence` in the chosen language as a local
  voice audition (`WizardTestVoice`). It starts only the speech engine, and in the radio role, because the main role
  greets the commander when it starts. **Finish** stops it, off the EDT, before the services start, since a running
  engine ignores a second start and would keep the radio role. The *Did you hear it?* line appears after the first
  play.
- **The administrator line.** Windows blocks keystrokes from a normal program to a game running as administrator,
  without any error. The app cannot tell how the game was started, so it says why in one line and asks the commander
  to confirm they understand. **Finish** is enabled once it is ticked. Neither is shown on Linux.

**Finish** sets `needed = 0`, builds the main window, starts the services and the journal pre-scan. VEGA starts
asleep, which is what the first line says.

---

## Found while writing this

- **The journal folder default ignored redirected Saved Games** (fixed in slice 2). `DirectorySetting.defaultJournalPath()`
  built `user.home\Saved Games\...`. Windows installs that move Saved Games into OneDrive (Known Folder Move, on by
  default on many new machines) need the Saved Games known folder (`FOLDERID_SavedGames`), which it now asks Windows
  for. The main screens use the same default, so they gain the fix too.
- **Audio calibration spoke its prompts** (a private method of `AudioCalibrator`, now
  `CalibrationPrompts.SPOKEN`). Screen 4 needs them on screen, hence the prompt seam.

---

## Out of scope

- Setting up push-to-talk (screen 7 only recommends it).
- A second game installation (BindForge's Game Install Locations tab).
- A **Run setup again** button in the settings. Possible later, once the wizard has been tried.
- Voice and personality choices, the commander's spoken name, the HUD overlay, the colour theme: all have defaults
  that work.

---

## Build slices

1. **Skeleton** *(built 2026-12-03)*. Migration `20001`, the fresh-install check, the startup order (main window, services and pre-scan
   wait for the wizard), the wizard window with Back, Next, resume and the close question, screen 1 (Language) and
   a plain screen 7.
2. **Game and game files** *(built 2026-12-03)*. Screens 2 and 3, the forgiving folder chooser, the wait-and-recheck for a new player,
   the OneDrive fix in `DirectorySetting`.
3. **Microphone** *(built 2026-12-03)*. Screen 4, the level bar, the calibration prompt seam in `AudioCalibrator`.
4. **AI** *(built 2026-12-03)*. Screen 5: the variants from `GpuRequirement` and `LmStudioSetupOffer`, the background install, the cloud
   key with Test, the skip confirmation.
5. **Controls** *(built 2026-12-03)*. Screen 6 through `FirstTimeStartup`, the stock-preset copy, the two questions.
6. **Ready** *(built 2026-12-03)*. Screen 7's conditional lines, the test voice, the administrator line. Then the gh-pages docs.

---

## Decided

- **The new preset's name** is `Elite-Intel` (2026-12-03): plain, and it cannot be mistaken for a stock preset.
- **The journal check** needs only a `Journal*.log`, which the game writes at its splash screen (checked
  2026-12-03 by emptying the folder and starting the game).
- **The KDE and GNOME keyboard permission prompts** are left where they appear today, at the first keystroke
  after the main window opens. The wizard does not trigger them.
- **No minimum credit figure** on screen 5c. It is not known and can change, so the screen says "a little credit".
  The cost per 100 hours is our own measurement and stays.

## Open questions

None at the moment.
