# FrameShift Command: Getting Started

This page takes you from download to a working [FrameShift Command](FrameShift-Command): install it, connect it to
your game journal, find your way around the menu, keep it up to date and keep your data safe.

[[youtube:36dxfPQ5I5Y]]

---

## Install

Download FrameShift Command from Dominik's releases page:
**[github.com/Domo1702/frameshift-command](https://github.com/Domo1702/frameshift-command/releases/latest)**

- **Windows:** run the setup `.exe`. FrameShift Command needs Microsoft Edge WebView2, which most PCs have; if
  yours does not, the installer downloads it, so stay online. The installer is not code-signed, so Windows may warn
  you before it runs.
- **Linux (x86-64):** install the `.deb` or `.rpm` with your package manager, or make the AppImage executable and
  start it (some distributions need FUSE for AppImages). FrameShift Command needs WebKitGTK 4.1 and GTK 3; the DEB
  and RPM pull them in.

**Video guides:** Dominik is making a how-to video series for FrameShift Command on his YouTube channel, **[youtube.com/@Hajdek-M8](https://www.youtube.com/@Hajdek-M8)**.

---

## Connect your game journal

Elite Dangerous writes a journal of everything you do. FrameShift Command reads it and never changes it. It also
never uploads it.

### Where the journal is

| Setup | Where FrameShift Command looks |
|---|---|
| Windows | `Saved Games\Frontier Developments\Elite Dangerous` in your user folder |
| Linux, Steam with Proton (also Flatpak Steam) | The game's Proton prefix, under `steamapps/compatdata/359320`, in every Steam library you have |
| Linux, other launchers (Lutris, Heroic and others) | Not found by itself: use **Browse** |

### First run

1. Start FrameShift Command. With no commander loaded yet, the Dashboard shows **WELCOME, COMMANDER**.
2. If it found your journal folder, it says **Journal folder detected on this computer.** Press **Import detected
   journals**.
3. If it did not, press **Connect journals**. This opens **Settings → Journal Connection**. Press **Browse**, pick
   the folder, then press **Import & watch**.

FrameShift Command first imports your whole journal history. That can take a moment with years of play. Then it keeps
watching for new lines while you play. It remembers the folder and reconnects on its own the next time you start it.

**Disconnect**, on the same settings page, stops the watching. What it already imported stays.

![FrameShift Command welcome card](images/fsc-guide-welcome.png)

### Pick your commander

The drop-down at the top of the window chooses whose records you see. **Following active commander** shows whoever
you are playing right now. Each commander is listed with the game mode: **Live**, **Live Odyssey** or **Legacy**.
Legacy has its own records; Live and Live Odyssey share one.

Next to it you see your credits, your ship and your system. Credits between game loads are an estimate: they settle
each time you load the game.

### Is it connected?

The bar at the top of each page shows the state of the journal connection, **Last sync** and the **Data sources**
you have switched on.

| State | Meaning |
|---|---|
| **Watching** | Connected. New events show up as you play. |
| **Importing** | Reading your journal history. |
| **Disconnected** | No journal folder connected. |
| **Simulated** | You are looking at the simulated replay, not your own records. |
| **Error** | Something went wrong. Check the folder under **Settings → Journal Connection**. |

### Try it without the game

**Try simulated replay**, on the welcome card, loads a made-up commander so you can look around. A banner says
**SIMULATED REPLAY · All commander records shown here are simulated.** and **Advance replay** steps it forward. The
replay never touches your real records, and it makes no online lookups.

To leave it, connect your journal folder again: **Settings → Journal Connection → Import & watch**.

---

## The main menu

The menu on the left has the Dashboard at the top, then three groups. Under **Settings → Display & Replay →
Interface**, **Navigation layout** switches between **Full sidebar**, **Icon rail** and **Automatic**.

| Page | What it is for | Guide |
|---|---|---|
| **Dashboard** | Your ship, system and station at a glance, and this visit's discoveries. | [Dashboard](FrameShift-Guide-Dashboard) |
| **GALAXY INTELLIGENCE** | | |
| **System Search** | Find systems, stations and services around you. | [System Search](FrameShift-Guide-System-Search) |
| **HGE Finder** | Where to find high grade emissions for a material. | [System Search](FrameShift-Guide-System-Search#hge-finder) |
| **Missions** | Your accepted missions, their progress and a suggested stop order. | [Trade](FrameShift-Guide-Trade#missions) |
| **Materials** | Your materials, and where to get more. | [Materials and Engineering](FrameShift-Guide-Materials-Engineering#materials) |
| **Commodities** | Where to buy and sell, trade routes and your cargo. | [Trade](FrameShift-Guide-Trade#commodities) |
| **OPERATIONS** | | |
| **Engineering** | Engineers, blueprints and engineering plans. | [Materials and Engineering](FrameShift-Guide-Materials-Engineering#engineering) |
| **Ships & Builds** | Your fleet, stored modules and saved builds. | [Ships and Builds](FrameShift-Guide-Ships-Builds) |
| **Mining** | A live mining cockpit, and a search for hotspots. | [Mining and Combat](FrameShift-Guide-Mining-Combat#mining) |
| **Combat Operations** | A live combat cockpit: your ship, your target, bounties and bonds. | [Mining and Combat](FrameShift-Guide-Mining-Combat#combat-operations) |
| **Navigation** | The Route Planner: import and follow Spansh routes. | [Navigation and Carrier](FrameShift-Guide-Navigation-Carrier#route-planner) |
| **Explorer** | Bodies, scans, your plotted route, exobiology and unsold earnings. | [Exploration](FrameShift-Guide-Exploration) |
| **Powerplay** | Your pledge, rank and merits, and target systems. | [Powerplay](FrameShift-Guide-Powerplay) |
| **Fleet Carrier** | Your carrier, its services and jumps. | [Navigation and Carrier](FrameShift-Guide-Navigation-Carrier#fleet-carrier) |
| **UTILITIES** | | |
| **AI Search** | Ask questions about your records, using your own OpenAI key. | [Settings](FrameShift-Guide-Settings#ai-search) |
| **Market Alerts** | Saved market searches, re-checked while FrameShift Command is open. | [Trade](FrameShift-Guide-Trade#market-alerts) |
| **Galaxy Map** | A list of the systems you have visited. | [System Search](FrameShift-Guide-System-Search#galaxy-map) |
| **Settings** | Journal, display, notifications, voice, privacy and data. | [Settings](FrameShift-Guide-Settings) |

---

## Updates

**Windows.** FrameShift Command checks for a new version when it starts and every six hours. When there is one, a
banner names it. Nothing downloads until you press **Update now**. The app then
closes, installs and reopens. Your settings and journal data are kept. **Remind me later** hides the banner. You can
check by hand, or switch the automatic check off, under **Settings → Data & Updates → Application Updates**.

**Linux.** Updates on Linux are manual. Download the newer package from the releases page and install it over the
old one, the same way you installed it. Your data stays.

---

## Your data

Everything FrameShift Command knows sits in one database on your computer, `frameshift.sqlite`:

- **Windows:** `%APPDATA%\com.frameshift.command\`
- **Linux:** `~/.local/share/com.frameshift.command/`

**Settings → Data & Updates → Database & Diagnostics → Read diagnostics** shows the exact path. API keys (OpenAI,
EliteHub) are not in the database: they go in your system's credential store (Windows Credential Manager, or GNOME
Keyring or KWallet on Linux).

### Back up

Press **Settings → Data & Updates → Database & Diagnostics → Export SQLite backup** and save the file
`frameshift-backup.sqlite`. It holds your private journal records, so keep it private. Page layouts you saved are not
in it.

### Restore

There is no restore button. To restore by hand:

1. Close FrameShift Command.
2. Move the current `frameshift.sqlite`, and the files next to it that end in `-wal` and `-shm`, somewhere safe.
3. Copy your backup into the folder and rename it `frameshift.sqlite`.
4. Start FrameShift Command.

Your journals are the real record. If the database is ever lost, moving it aside and importing your journals again
rebuilds your commander. What exists only in FrameShift Command, like saved builds and routes, needs the backup.

---

## Language

**Settings → Language & Voice** has two separate choices.

- **Application language:** **Follow Elite Dangerous**, **Follow operating system** or **Choose manually**.
  FrameShift Command is in English, German, French, Spanish, Russian and Brazilian Portuguese. A new install
  follows your operating system. The translations are new and still being reviewed by native speakers. A few labels
  stay in English.
- **Speech language:** **Match application language**, or any of the six. You can read in German and hear English,
  for example. Speech needs the voice engine: see
  [Settings, Voice and Privacy](FrameShift-Guide-Settings#voice-announcements).

---

## With Elite Intel

Run Elite Intel alongside FrameShift Command and VEGA can open its pages by voice, speak its announcements in your
ship's voice and fly the plans you make in it. See [FrameShift Command with Elite Intel](FrameShift-Elite-Intel) to
connect the two apps.
