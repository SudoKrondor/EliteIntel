# FrameShift Command: Settings, Voice and Privacy

FrameShift Command works from your game journal, on your computer. Everything that goes online, and everything it
says aloud, is something you switch on here. This page goes through **Settings**, the voice announcements, the AI
Search page, and what leaves your computer when.

---

## The settings sections

| Section | What is in it |
|---|---|
| **Journal Connection** | The journal folder: **Browse**, **Import & watch**, **Disconnect**. See [Getting Started](FrameShift-Guide-Getting-Started#connect-your-game-journal). |
| **Display & Replay** | **Text size**, **Navigation layout**, **Compact interface**, **Always on top (this session)** and the simulated replay. |
| **Notifications & Overlay** | Where discovery popups show, for how long, and which kinds. See below. |
| **Tactical HUD — Experimental** | The HUD drawn over your cockpit. See [Tactical HUD](FrameShift-Guide-Tactical-HUD). |
| **Language & Voice** | Application and speech language. See [Getting Started](FrameShift-Guide-Getting-Started#language). |
| **Voice Announcements** | The voice engine, voices and what gets spoken. See below. |
| **Providers & Privacy** | Each online service, with its own switch. See below. |
| **Integrations** | The connection to Elite Intel. See the end of this page. |
| **Data & Updates** | **Export SQLite backup**, **Read diagnostics** and updates. See [Getting Started](FrameShift-Guide-Getting-Started#your-data). |

**Always on top (this session)** keeps FrameShift Command above other windows until you close it; it is not saved.

---

## Notifications and overlay

These settings decide how discovery and arrival notices pop up. With popups off, notices still go to the
[Dashboard](FrameShift-Guide-Dashboard#current-system-discoveries)'s Current System Discoveries.

**Popup Delivery**
- **Notification destination:** **FrameShift Command only** (default), **Elite Dangerous game overlay only**,
  **Both application and game overlay** or **Popup notifications disabled**.
- **Popup duration:** 3, 5 or 10 seconds. **Play one notification sound:** off by default.

**Discovery Alerts**
- **Notification categories:** **Exobiology**, **Mining**, **HGE**, **Powerplay**, **Combat**, **Navigation**. Switching
  one off stops new notices of that kind, popups and history both.
- **Show sample collection cards:** a card for each genetic sample, with progress and estimated value.

**Game Overlay** (Windows only)
- Shows the cards over the game. Pick a destination that includes the game overlay first; then set **Monitor**
  (**Automatic — game client** finds the screen the game is on), **Position**, **Popup size** and **Opacity**.
- The status line tells you whether FrameShift Command sees the game. Cards show only while the game is in the
  foreground. **Test overlay** sends a test card: switch back to the game within 30 seconds to see it.
- Play in borderless or windowed mode. Exclusive fullscreen can hide the cards.

On Linux the game overlay options are greyed out, and notices show in FrameShift Command only.

---

## Voice announcements

FrameShift Command can speak its notices: HGEs, exobiology, mining hotspots and more. It uses Supertonic, the same
45 voices as Elite Intel, generated on your own computer. Nothing is sent online to speak.

### Install the voice engine

The voice engine is not in the installer. Install it once, under **Settings → Voice Announcements**:

1. On Linux the page shows only **Install the voice engine** until you do; the voice settings appear after. On
   Windows, open the **Voice Library** tab.
2. Press **Download & install Supertonic** (about 155 MB). It downloads, checks and unpacks the files.
3. When the box reads **Verified and installed**, you are done. It works offline from then on.

No internet on the gaming PC? **Import original archives** takes the two original download files instead.

### The tabs

- **General:** **Enable voice announcements** (off until you switch it on). **Announcement level** chooses
  **Important discoveries and samples** (default) or **All enabled categories**. Also **Master speech volume**,
  **Global speech rate**, **Suppress repeated announcements during this system visit**, and **Test announcement**.
- **Voice Assignments:** four categories, each with its own voice, volume, rate and switches:
  - **HGE:** **Confirmed HGEs**, **Predicted HGE opportunities**, **Expiring confirmed signals**.
  - **Exobiology:** **Biological signals**, **Genetic samples**, **Completed analysis**, **High-value findings**.
  - **Mining:** **Confirmed hotspots**, **Confirmed pristine reserves**, **Community-reported prospects**.
  - **Other:** Powerplay events, combat cockpit alerts and navigation guidance. Off by default.
- **Voice Library:** browse the 45 voices, **Play Sample** to hear one, and assign it to a category.
- **Advanced:** CPU threads, the audio cache, and **Choose model storage folder** to keep the voices elsewhere.

**Stop Playback** at the top silences it at once. The **Notification categories** above still apply: a kind you
switched off there is not spoken either.

### Where the sound goes

- **Windows:** **Speech output device** picks the output, or **Windows default output**. If the device you chose
  disappears, speech stops until you pick another.
- **Linux:** speech plays on your system's default output, through PipeWire or PulseAudio (or ALSA, where the volume
  slider has no effect). Route it in your sound settings.

With Elite Intel connected, VEGA can speak these lines instead: see [With Elite Intel](#with-elite-intel).

---

## Providers and privacy

Each online service has its own switch under **Settings → Providers & Privacy**, and every one of them starts off.
None of them run during the simulated replay. Community data can be out of date: FrameShift Command shows when
each report was made.

- **EDSM:** **Allow EDSM system lookups**. Station and system details from EDSM, used by System Search, HGE Finder,
  Missions, Explorer and the Dashboard.
- **Spansh:** **Allow Spansh nearby searches**. Searches around a system: stations, services, markets, HGE candidates
  and mining hotspots.
- **Powerplay Intelligence:** **Enable EliteHub community data** adds EliteHub's Powerplay data to the Powerplay
  page. An EliteHub key is optional.
- **Exobiology Intelligence:** **Allow Canonn read-only system lookups** adds Canonn's community sightings of life.
- **OpenAI Assistant:** for AI Search, below.
- **EDData** is not here: its switch, **Allow EDData queries (system and filters)**, is on the
  [Commodities](FrameShift-Guide-Trade) page.

---

## AI Search

AI Search answers questions about your own records: your ships, materials, engineers, missions and saved builds. It
can also draft a ship build for you. It uses OpenAI with your own key, and you pay OpenAI for what you use. Everything
else in FrameShift Command works without it.

### Set it up

1. Get an API key from OpenAI.
2. Open **Settings → Providers & Privacy → OpenAI Assistant**.
3. Switch on **Allow on-demand AI sharing of commander context**.
4. Paste the key into **API key** and press **Store key securely**. The status turns to **Key configured**.
5. Pick a **Model**. **Remove key** deletes the key again.

### Ask

Open **AI Search** from the menu, or type into the box on the Dashboard. Type a question and press the arrow. Replies
are built from what your journal recorded, plus community reports already saved from services you switched on. AI
Search does not look anything up live, so check prices and stock in the game. The conversation is not saved: it
clears when you switch commander.

### Draft a build

Ask for a ship for a job, such as exploration or core mining. A reply can hold up to three **Starter draft** cards,
with cost, jump range, cargo and power. **Apply draft to planner** opens the draft on
[Ships & Builds](FrameShift-Guide-Ships-Builds), where the planner works out the real figures. Nothing is saved until
you save it. Check engineers and stock before you buy.

### What is sent

Only when you press send: your question, and the records the AI asks FrameShift Command for, such as your current
system, materials, ships, engineers, missions and recent saved builds. Your user name is removed from file paths.
OpenAI is told not to store the request. No request is ever sent because of something that happened in the game.

---

## What leaves your computer

Nothing is uploaded from your journal: not the journal, not your commander's name, not your history. There is no
Inara or EDDN upload.

| Switch | What is sent | When |
|---|---|---|
| **Automatically check for updates** (on from the start) | A request to the GitHub releases page; no commander data | At start and every six hours; the download only when you press **Update now** |
| **Allow EDSM system lookups** | Names of the systems you look up | When you search; when you arrive in a system; in the background for a plotted route's systems |
| **Allow Spansh nearby searches** | The system you search around, the range and your filters | When you search; also after every jump, for HGE candidates and mining hotspots near you |
| **Enable EliteHub community data** | System names, the Power and state you chose | When you search, and on **Automatic Powerplay refresh**, which reuses results for ten minutes |
| **Allow Canonn read-only system lookups** | The name of the system you are in | On arrival, or when you press **Refresh community data** |
| **Allow EDData queries** (Commodities page) | A system name, the commodity and the range | When you search markets with EDData |
| **Allow on-demand AI sharing of commander context** | Your question and the records the AI asks for | Only when you send a question |
| **Download & install Supertonic** | A normal download from GitHub | Only when you press it |
| **Enable Elite Intel connection** | Page commands and speech lines, inside your own computer only | While connected |

---

## With Elite Intel

**Settings → Integrations → Elite Intel** connects FrameShift Command to Elite Intel running on the same computer.
Switch on **Enable Elite Intel connection**, and VEGA can open FrameShift Command's pages, switch its Tactical HUD on
and off, and use your saved builds, routes and Powerplay targets. With voice announcements on and **Speak through
Elite Intel** on, VEGA speaks FrameShift Command's announcements in your ship's voice, so the two apps never talk at
once. See [FrameShift Command with Elite Intel](FrameShift-Elite-Intel) and [Voice control](FrameShift-Voice-Control).
