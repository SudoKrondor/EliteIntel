# LM Studio Install Assistance

**Status:** spec for V1.2 beta, branch `V1.2-LMStudio-Install-Assistance`. Written 2026-11-09. The website
guides are updated separately, once beta testers have confirmed the feature works.

One button on **AI Services → LMStudio Setup** installs LM Studio, downloads and loads `google/gemma-4-e4b`,
and fills in **Address** and **Model**, for a commander whose PC can run the game and the model together. It
is an onboarding convenience. The brain and the VEGA pipeline do not change: once the fields are filled, the
existing LM Studio path is used exactly as it is today.

---

## Who sees the button

**Game and model on the same PC need 16 GB of graphics memory** (lowered 2026-11-28). The game takes 8.5 GB or
more and the model about 6 GB. The bar was an RTX 3090 (24 GB) or better from 2026-11-08, with about 20 GB for
several cards, until commanders running a 16 GB card with a manual LM Studio install reported that 16 GB is enough.
A 12 GB card is enough only for a PC that runs nothing but the model, which is the manual second-PC setup in the
website guide.

**Several cards add up** (decided 2026-11-10). Neither the game nor LM Studio is told which card to use: LM Studio
spreads the model over them, and the load on each card evens out. A 12 GB RTX 5070 with an 8 GB RTX 3070 Ti runs
the game and the model together (a developer's PC, reported 2026-11-10).

The check reads `nvidia-smi --query-gpu=name,memory.total,compute_cap --format=csv,noheader,nounits`. A card
**counts** when it reports compute capability **8.6 or higher** and **at least 7,500 MiB** (an 8 GB card reports
about 8,192). It passes when the counted cards have **at least 15,500 MiB**, on one card or together (a 16 GB card
reports a little under 16,384). A card that does not count adds nothing: an old 11 GB 2080 Ti beside a 12 GB card
does not pass. Cards are added up **per vendor only**, because LM Studio's CUDA engine does not split a model
between NVIDIA and AMD.

| Card | Result | Why |
|---|---|---|
| RTX 4060 Ti 16 GB / 4070 Ti Super / 4080 / 5060 Ti 16 GB / 5070 Ti / 5080, 3090 / 4090 / 5090, A4000 and up | pass | cc ≥ 8.6, ≥ 16 GB |
| Titan RTX (cc 7.5), Tesla P40 / M40, Quadro P6000 | fail | too old or too slow, though they have 24 GB |
| Any 12 GB or smaller card alone | fail | game and model do not fit together |
| Two or more cards of 8.6+ with 15,500 MiB or more together (two 8 GB cards, 5070 12 GB + 3070 Ti 8 GB) | pass | the model is spread over them |
| A counted card beside a 6 GB or pre-8.6 one, short of the bar | fail | not enough memory that counts |
| AMD with at least 15,500 MiB (RX 6800 / 6900 XT / 7800 XT / 7900 XT / 7900 XTX / 9070 XT, Radeon PRO W7800 / W7900) | pass, **beta** | See [AMD cards (beta)](#amd-cards-beta) |
| AMD with less (RX 7700 XT 12 GB, 7600 8 GB) alone | fail | game and model do not fit together |
| Intel | fail | not looked for |
| No `nvidia-smi` and no AMD card, or `nvidia-smi` hangs (5 s limit) | fail | |

OSHI is not used for this: its VRAM figure is wrong on both platforms (see `HardwareReport.gpus`).

When the check fails, the button is **not shown**. The manual guides remain the path for everyone else.

### AMD cards (beta)

Added 2026-11-10 for the V1.2 beta, **without an AMD card to test on**. LM Studio runs on AMD through its
llama.cpp Vulkan and ROCm engines. What is not known yet is whether the headless install picks one by itself, and
how fast `gemma-4-e4b` runs on it next to the game.

- **The bar is memory only: at least 15,500 MiB**, the same as NVIDIA's, on one card or on several AMD cards of at
  least 7,500 MiB each together. AMD publishes nothing like NVIDIA's compute capability, and the 16 GB and larger
  cards a gaming PC holds are all RDNA 2 or newer. A 32 GB FirePro W9100 or a
  Radeon Instinct MI50 would pass, and that is accepted: they are not gaming PC cards.
- **NVIDIA comes first.** A PC with a passing NVIDIA card is the tested path, with no warning, even if it also has
  a passing AMD card.
- **The dialog says it is a beta** (`lmStudioInstall.amdBeta`, a warning banner under the intro): the card has the
  memory, but the setup is untested on AMD and may fail, and a support bundle helps us fix it.
- **Where the numbers come from** (`AmdCards`). AMD ships no `nvidia-smi`, and `rocm-smi` comes only with ROCm:
  - **Linux:** `amdgpu`'s own files, for every `/sys/class/drm/cardN` whose `device/vendor` is `0x1002`:
    `mem_info_vram_total` for the bar, `mem_info_vram_used` for step 6, both in bytes.
  - **Windows:** the card's memory is `HardwareInformation.qwMemorySize` under the display adapter's registry key
    (`HKLM\SYSTEM\CurrentControlSet\Control\Class\{4d36e968-...}\000N`, AMD when `MatchingDeviceId` holds
    `ven_1002`). WMI's `AdapterRAM` is 32-bit and stops at 4 GB. Memory in use for step 6 is the
    `GPU Adapter Memory\Dedicated Usage` counter summed over **every** adapter, read through OSHI (PDH by English
    name, falling back to WMI's untranslated class). That counter names adapters by number, not vendor, so on such
    a PC `nvidia-smi`'s figure is not added on top of it.

---

## What the button says

The panel works out what is already on the PC before it shows anything. The rows are checked in order, and the
first that matches decides.

| What the app finds | Button | What it does |
|---|---|---|
| The app's own install, setup unfinished | **Continue setup** | Resumes at the first unfinished step |
| The app's own install, setup finished | **Uninstall LM Studio** | [Uninstall](#uninstall) |
| Card fails the check | *(hidden)* | |
| **Address** points to another machine | *(hidden)* | The commander runs LM Studio elsewhere |
| No LM Studio anywhere | **Install LM Studio** | Full install ([below](#the-install)) |
| LM Studio found that the app did not install | **Set up LM Studio** | Model and fields only. Never installs, manages or uninstalls it |
| LM Studio found that the app did not install, model loaded and fields already right | *(hidden)* | Nothing to do |

**"The app's own install"** means an [install record](#the-install-record) whose folder still holds that install's
marker. It comes before the GPU and Address checks, so an install the app made can always be finished or
removed, even after the card was swapped or the Address changed. A record whose folder has no matching marker is
ignored, not forgotten: a drive that is only unplugged today must still be uninstallable tomorrow.

**"LM Studio found"** means an `lms` binary at `<LM Studio home>/bin/lms(.exe)` **and** an install record in
`<LM Studio home>/.internal` - `llmster-install-location.json` or `app-install-location.json` - whose `path` names
a program that is still there. That is what `lms daemon up` itself goes by. Removing LM Studio leaves its home
behind, `lms` included (a Windows tester, 2026-11-10), and that `lms` then fails with "no valid installation could
be found", so such a home counts as no LM Studio and the button offers **Install LM Studio**. The home is the folder
named in `~/.lmstudio-home-pointer` if that file exists, else `~/.lmstudio`. The desktop app and llmster both put
`lms` there. If no `lms` is found but something answers on the Address, the button is hidden. That
LM Studio is one the app cannot drive.

---

## The install

A modal dialog, `LmStudioInstallDialog`, opened by the button. Each step has a status badge: waiting, running,
done, already done, failed or stopped. The download also gets a progress bar. Everything the steps print goes to
a details log that is always shown, and the same lines, each step and how the run ended go to `logs/lm-studio.log`, so they
are in a support bundle even after a restart (see [Support bundle](#support-bundle)). The dialog grows
to fit as the download or a result appears. It has no scrolling body.

| # | Step | What happens | Progress shown |
|---|---|---|---|
| 1 | **Check** | Free space on the chosen drive must be at least **10 GB**: LM Studio is 2.4 GB on Windows and 3.4 GB on Linux, and the model is 6 GB | badge |
| 2 | **Install LM Studio** | Creates the home and writes the [install record and its marker](#the-install-record), writes the pointer if a folder was chosen, then downloads LM Studio's official script and runs it with `LMS_NO_MODIFY_PATH=1` | badge, log |
| 3 | **Start LM Studio** | `lms daemon up`, then `lms server start --port 1234 --bind 127.0.0.1` | badge |
| 4 | **Download the model** | `POST /api/v1/models/download` for `google/gemma-4-e4b` (given 2 minutes to answer: a freshly installed llmster can take well over 5 s), then polls its status once a second. A finished download is then waited on, for up to 2 minutes, until `GET /api/v1/models` lists the model: LM Studio reports the download complete before `lms load` can find it | badge and a bar: *"2.1 of 6.0 GB · 48 MB/s · 1 min left"* |
| 5 | **Load the model** | `lms load google/gemma-4-e4b --context-length 8192 --gpu max --yes`. A model already loaded with exactly the 8192 context is kept and steps 5 and 6 are skipped: reloading it would cut off whatever is using it (a Windows tester's Continue cut off a commander turn, 2026-11-10), and LM Studio's own default is not 8192, so that load is the app's. Loaded with any other context, or one LM Studio does not report, it is unloaded first so step 6 measures this load | badge |
| 6 | **Check the GPU took it** | Graphics memory in use (`nvidia-smi`, plus [AMD's](#amd-cards-beta)) must have risen by **at least 4 GB** since before the load | badge |
| 7 | **Test** | One tool-call request in the shape `LmStudioLlmAdapter` sends. A tool call must come back | badge |
| 8 | **Save** | Address `http://localhost:1234/v1/chat/completions`, Model `google/gemma-4-e4b`, saved through the panel's existing `save()`, which restarts only the brain | badge |

**The install folder.** The dialog shows where LM Studio will go and that drive's free space, with
**Change…**.
- **Default:** `~/.lmstudio`, LM Studio's own default. No pointer is written.
- **A chosen folder:** the app creates **its own** `LMStudio` subfolder inside it and points
  `~/.lmstudio-home-pointer` there. Uninstall then deletes only the folder the app made, never the commander's
  chosen parent, which might be `D:\` or a whole games drive.

**The install script** is LM Studio's own, from `https://lmstudio.ai/install.ps1` (Windows) or
`https://lmstudio.ai/install.sh` (Linux). It verifies the archive's SHA-512 itself. Windows runs it with
`powershell.exe -NoProfile -ExecutionPolicy Bypass -File`, and Linux with `bash` (the script needs `curl` or
`wget`). The dialog tells the commander that LM Studio is third-party software, and names its install folder
and size before anything is downloaded.

**LM Studio's console windows (Windows).** llmster started by `lms daemon up` has no console, so every console
program it starts - LM Studio's own `node.exe` helpers - opens a console window: several flashed up and two stayed
open (a Windows tester, 2026-11-10, in IntelliJ and in the installed app alike), which looks like a virus to a
commander. **On Windows the app therefore starts `llmster.exe` itself** (the one LM Studio's install record names),
with our hidden console, which its helpers share, so no window opens (confirmed on two Windows PCs, 2026-11-11).
Its output goes to `elite-intel-llmster.log` in the LM Studio home. It is ready once `lms daemon status --json` says
`running`. `lms` counts it as its daemon (`"isDaemon": true`), so `lms daemon down` stops it. Should llmster still be
running after that, the app stops that PID and what it started. Without a recorded `llmster.exe` the app falls back
to `lms daemon up`. A window hider (hide any window whose program lives in the LM Studio home) was tried alongside
and removed: across two installs and a service start it never found a window to hide, and under Windows Terminal it
could have hidden a commander's own terminal.

**Why the CLI loads the model, not REST:** the REST load has no GPU-offload setting, and `--gpu max` is what
the guides have always used. REST does the download, because only REST reports progress.

**A failed step** stops the install. The dialog names the step and shows its log, and the install record keeps
what was done, so the button then says **Continue setup** - in the dialog that is still open too, not only when it
is next opened. A fresh install that failed or was stopped after recording its install switches the same dialog to
**Continue setup** (its button, its intro, and no folder choice), because pressing **Install** again would forget the
record and run the script over the LM Studio already there (a Windows tester's retry did, 2026-11-10).

**A download LM Studio reports `failed`** is started once more before the step fails, and the log says so. LM Studio
gives no reason: on a Windows tester's PC the first download after each of two fresh installs failed about a minute
in, and the next one went through (2026-11-10).

**Every step can run again.** A step whose work is already done is skipped: **Continue setup** skips the space
check, skips the script when LM Studio is already installed in the home (as above, not `lms` alone), skips the start when the server answers, and skips the
download when LM Studio says the model is already downloaded. Continuing is simply running the install again.

**A download that stops moving** (no change in `downloaded_bytes` for 5 minutes) fails the step.

**Closing the dialog during the download** asks first. For the app's own install it then shuts the daemon down:
LM Studio marks the job `paused` and keeps the `downloading_*.part` files, and asking for the model again resumes
where it stopped (smoke test round 2). An LM Studio the app did not install is not stopped, so its download carries
on.

### "Set up LM Studio" (one the app did not install)

Only steps 4 to 8, against the commander's own LM Studio. If its server is not answering, the dialog runs
`lms daemon up` and `lms server start` once, as the commander would by hand, and nothing is set to start at
login. No install record is written, so the app never starts, stops or uninstalls that LM Studio.

---

## The install record

The table `lm_studio_install` (`12022__lm_studio_install.sql`), read through `LmStudioInstallDao` and
`LmStudioInstallManager`, on the pattern of `bindforge_settings`. At most one row, and no row means the app
installed nothing. It sits in the **shared** database, because it describes the PC, not a commander.

| Column | Meaning |
|---|---|
| `install_id` | A random id, also written into the marker file |
| `home_dir` | The LM Studio home the app installed into |
| `pointer_written` | Whether the app wrote `~/.lmstudio-home-pointer` (so uninstall removes it) |
| `setup_complete` | Whether all eight steps finished |
| `installed_at` | When the install started |

**The marker** (`InstallMarker`) is a file named `.elite-intel-install` that the app writes into `home_dir` when
the install starts. It holds `install_id`, and **the record counts only while that file holds the same id.**
- **Why:** a folder check alone cannot tell this PC's LM Studio from another one at the same path. A backup
  restored onto a PC with the same user name names a `.lmstudio` folder that exists there too, and an uninstall
  driven by that record would delete an LM Studio the commander installed themselves.

**Restoring a backup** (`AppDataRestore`) deletes the row unless its folder on this PC holds the matching marker,
alongside the existing forgetting of the old computer's journal and bindings folders.

**Starting a fresh install over a stale record:** a record whose marker no longer matches is replaced, since
there is one record at most.

**A marker whose record was lost is the app's install all the same** (`InstallReclaim`). A database swapped in from
outside the app (a data folder copied by hand from before the install) drops the record while LM Studio's home
still holds the marker. The app then took its own install for the commander's, so it neither stopped the model
with the services nor offered Uninstall (a support bundle, 2026-11-12). So when LM Studio's home holds a marker and
there is no record, or the record names that same home with another id, the install is recorded again:
- **`install_id`:** the id the marker holds.
- **`pointer_written`:** true only when the home is not `~/.lmstudio`, because the app writes the pointer only to
  install somewhere else.
- **`setup_complete`:** whether LM Studio is installed there and holds the model, so the button offers
  **Uninstall** or **Continue setup**. The model counts as downloaded when its hub manifest
  (`hub/models/google/gemma-4-e4b/manifest.json` in LM Studio's home) is there: LM Studio writes it once the
  weights are complete, and it is read without starting LM Studio's server. A layout LM Studio changes later only
  turns Uninstall into Continue setup, which skips what is done and finds the model by asking.
- **Address and Model:** filled in when the install is finished and the Model is blank, because the database that
  lost the record lost the fields with it (an erased database, 2026-11-27: Model blank beside a working install, so
  VEGA took no input). Model becomes `google/gemma-4-e4b`, and a blank Address LM Studio's local default. A Model
  the commander typed is never replaced, and an Address on another machine leaves both alone. The AI Services panel
  shows what was filled in without a restart.

A record naming another folder is left alone. Its drive may only be unplugged.

---

## Starting and stopping

**Only for an install the app owns** (an install record with `setup_complete`), decided 2026-11-09, and only
while the brain runs on it: the local LLM is selected and the Address is on this PC.

A service of its own, `LOCAL_LLM_HOST` (`LmStudioHost`), is registered **before `VEGA`**, so it starts first and
stops last. Its creator declines with `null` when there is nothing for it to run, and the registry then starts
nothing.
- **Start:** `lms daemon up` and `lms server start` unless the server already answers, then `lms load …` with
  the step 5 flags unless the model is already loaded **with a context window of exactly 8192**. A model loaded
  with any other window, or one LM Studio does not report, is unloaded and loaded again: 8192 was found by
  trial and tested on Linux and Windows, and VEGA hallucinates on a smaller window and runs too slowly on a larger
  one. The server itself takes no context setting. The window belongs to the loaded model. It returns once the model is loaded, so the brain's
  connection check finds it answering. A failure is logged to the app log, not thrown: the other services carry
  on, and the brain's connection check says LM Studio is not answering.
- **Stop:** `lms unload --all`, `lms server stop`, `lms daemon down`, each tried even if one before it failed.
  The model's VRAM is then free whenever the app's services are stopped.
- **App exit:** the app exits without stopping its services, so a running host also leaves a shutdown hook that
  stops LM Studio the same way. An install run of the app's own - fresh or **Continue setup**, finished or not -
  arms the same hook before its Start step, because an unfinished install has no host to stop the daemon it
  started (a Windows tester's kept running after the app closed, 2026-11-10). It is one hook (`LmStudioExitStop`):
  the first to arm it keeps it, a host stopped with the services takes it back, and it skips an LM Studio whose `lms`
  an uninstall has deleted. **Set up LM Studio** never arms it. Only a normal exit runs it: a process ended from the
  task manager stops nothing.
- **Brain restart:** a change to the LLM settings restarts the brain, and the host is brought in line first. It
  starts when the settings now call for it, which is how an install that just finished gets its host, and stops
  when they no longer do, such as a switch to the cloud. It is left alone when nothing changed for it, because a
  restart reloads the model.
- **Moving the brain off this PC** (2026-12-05): when the LLM settings change to the cloud or to an Address on
  another machine, an LM Studio that an install run left up with no host - the services were stopped, or the install
  ended part-way - is stopped too (`LmStudioHost.stopIfBrainMovedAway`, through the exit hook's own stop), so its
  model frees the graphics card now rather than at exit. This runs even with the services stopped. This stop, and a
  running host the brain restart stops for the same move, puts "Local LM Studio stopped: the LLM no longer runs on this
  PC." in the app log, so the commander sees it happen (Alan, 2026-12-05). A host stopped while the brain stays on this
  PC - its install record or marker gone - does not get that line (`LmStudioHost.reportStoppedIfBrainMovedAway`). It is skipped
  while a setup is running, and only ever reaches the app's own install: the exit hook is armed for nothing else, so
  an LM Studio the commander runs themselves, or one **Set up LM Studio** loaded a model into, keeps running.

Nothing is set to start at login.

---

## Uninstall

Decided 2026-11-09: **uninstall removes everything in the install the app created, including models the
commander added later.** Before anything is deleted, a confirmation names the folder and lists every model file
under its `models` folder, largest first, with sizes.

`LmStudioUninstaller` does it off the event thread while the button says it is busy, then a message says how it
ended. The steps:

1. **Guard.** Nothing happens unless the home holds this install's marker, and the home is neither the user's home
   folder, a folder above it, nor a drive root.
2. **Stop.** The `LOCAL_LLM_HOST` service first (`StopLocalLlmHostEvent`, handled on the publishing thread so it
   has stopped when it returns). Then, whoever started LM Studio (the service, or an install that ran with the
   services stopped): `lms unload --all` and `lms server stop` if the server answers, and `lms daemon down`.
   Each step is tried even if one before it failed.
3. **Delete `home_dir`** (`FileTrees.delete`: deepest first, links not followed, Windows read-only marks
   cleared). Tried three times, two seconds apart, because a process that has just exited can hold its files
   for a moment on Windows. If it still fails, the uninstall stops there and the record is kept, so the button
   still offers **Uninstall LM Studio**.
4. **Delete `~/.lmstudio-home-pointer`** if `pointer_written` and it still names this home. A pointer the
   commander has since changed is left alone.
5. **Windows only:** remove `<home_dir>\bin` from the **user** PATH (`HKEY_CURRENT_USER\Environment`), leaving
   every other entry as it was and writing the value back with the type it had. The first `lms daemon up` adds it
   even with `LMS_NO_MODIFY_PATH=1` (smoke test round 3). A failure here is reported in the app log but does not
   fail the uninstall: the entry would name a folder that no longer exists, which Windows skips. On Linux no
   shell profile is touched.
6. **Delete the install record.**
7. **Clear Model and save**, which restarts the brain. `SetupCheck` then says no model is configured.

Smoke test round 3 found no processes and no files left after these steps, on either OS.

---

## Support bundle

Two parts, so that the test machine's run can be read back from a bundle without asking the commander anything.

- **`logs/lm-studio.log`** (`log4j2.xml`, logger `elite.intel.ai.brain.inference.lmstudio.install` at info).
  Each run of the installer opens with which way in it took (fresh install, continue, set up existing) and the
  platform. It then records every step started, done or already done, every line the dialog shows, including
  what LM Studio's script and `lms` printed, the download at each tenth of the way, and how the run ended, with
  the step and the exception. The uninstall, the host's start and stop, and the GPU check's `nvidia-smi` reading
  go there too. It rolls only on size (1 MB, one rolled file kept), like `bindforge.log`, so it outlives the
  restart that usually comes before a report. Both files go in the bundle.
- **`lm-studio-report.txt`** (`LmStudioSupport`), worked out when the bundle is saved: `nvidia-smi`'s line for
  each card (driver, name, MiB, compute) and each AMD card (name, MiB) judged against the bar, the graphics memory
  in use as step 6 reads it, and what the app decided this run (NVIDIA, AMD beta, or not met). Then
  whether the saved Address names this PC, the home pointer and the home it leads to, the `lms` command, and
  what the server serves. Then the install record, with its marker, `lms` and model files, the offer the button
  makes, and whether the host runs with the services. Each section that fails costs only itself. The Address and
  Model themselves are already in `bundle-info.txt`.

## Sources

Every field, control and figure the feature shows, and where it comes from.

| Shown | Where | Source |
|---|---|---|
| Button visible or hidden | Panel | GPU check (`nvidia-smi`, `AmdCards`), the Address field, the `lms` binary, the install record |
| AMD beta warning | Dialog | `GpuRequirement.forThisPc()` is `MET_BY_AMD` |
| Button caption | Panel | The table under [What the button says](#what-the-button-says) |
| Install folder | Dialog | Default `~/.lmstudio`, or the commander's choice + `/LMStudio` |
| Free space on that drive | Dialog | `FileStore.getUsableSpace()` of the folder's volume |
| Space needed (10 GB) | Dialog | Constant, from smoke test sizes (2.4 to 3.4 GB + 6 GB + margin) |
| Step checklist and current step | Dialog | The installer's own progress, reported per step |
| Script and command output | Dialog log | stdout/stderr of the script and each `lms` command |
| Download bar, GB done / total, speed, time left | Dialog | `GET /api/v1/models/download/status/{job_id}`: `downloaded_bytes`, `total_size_bytes`, `bytes_per_second`, `estimated_completion` |
| "The GPU took the model" | Dialog | `nvidia-smi --query-gpu=memory.used` and AMD's memory in use, before and after the load |
| Test result | Dialog | Whether the test request's reply contains a tool call |
| Models listed before uninstall | Confirm dialog | `*.gguf` files under `home_dir/models`, with sizes from the file system |
| Address and Model after setup | Panel | Constants: `http://localhost:1234/v1/chat/completions`, `google/gemma-4-e4b` (the panel's existing defaults) |

---

## Build slices

1. **GPU check and button visibility.** `nvidia-smi` reading shared with `HardwareReport`, LM Studio
   detection, the button and its captions. No install yet.
2. **Install record.** Migration, DAO, manager, the marker, and restore forgetting a foreign record.
3. **Installer.** `LmStudioInstaller` drives an `LmStudioMachine` (the real one is `LocalLmStudioMachine`: the
   script, `lms`, the REST server, `nvidia-smi`) and reports to an `InstallProgress`. It runs without UI. Tests
   cover the step order, skips, failures and cancel against a fake machine, and the REST and console parsing
   against the answers the smoke tests recorded.
4. **Dialog.** Step badges, download bar, details log, folder chooser, the ask-before-stopping prompt.
5. **Starting and stopping.** The `LOCAL_LLM_HOST` service, its exit hook, and matching it to the settings on a
   brain restart.
6. **Uninstall.** The confirmation, `LmStudioUninstaller` and its seven steps.

Every new UI string goes into all nine `gui*.properties` bundles.

## Not in this release

- Intel GPUs (AMD is in, as a [beta](#amd-cards-beta))
- Starting LM Studio at login
- Choosing a different model
- The website guides (a separate task once beta testing confirms the feature)

## Still untested on real hardware

The smoke tests ran on GitHub's GPU-less runners. These need the V1.2 beta:
- `--gpu max` actually placing the model on the GPU
- VRAM use next to the game
- The Windows install and uninstall on a commander's own PC
- Everything on AMD: the card reading on both OSes, which engine LM Studio picks, `--gpu max` placing the model,
  the step 6 counter on Windows, and the speed next to the game. A Windows tester with an RX 7900 XTX is asked for
  in the test lab
