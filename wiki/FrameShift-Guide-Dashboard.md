# FrameShift Command: Dashboard

The Dashboard is FrameShift Command's ship information console: your commander and ship, the system you are in, the
station you are at, and what you have found in this system on this visit. It comes from your game journal, so it
works offline.

![FrameShift Command Dashboard](images/fsc-guide-dashboard.png)

---

## The panels

Hover over a value to see where it came from and when. A value the journal has not told FrameShift Command yet reads
**Unavailable** or unknown; FrameShift Command does not guess.

### COMMANDER / SHIP

Your name, rank, **Power Allegiance**, **Squadron**, **Balance** and **Local Rep**, with the ship you are flying and
its **Jump Range**, **Cargo Capacity**, **Fuel Capacity**, **Hull Integrity**, **Shield Strength**, **Rebuy Cost**
and **DPS (Burst)**. A jump range marked **max** is the game's own maximum, not a figure for your current load.
**Current Loadout** opens the ship on [Ships & Builds](FrameShift-Guide-Ships-Builds).

### CURRENT SYSTEM

The system's **Allegiance**, **Government**, **Security**, **Economy**, **Population** and **Controlling faction**,
its coordinates, and how many bodies, ringed bodies and stations you have observed there. The counts are what your
journal has seen, not a full census. The star next to the name marks the system as a favourite. **View System
Details** opens it in [System Search](FrameShift-Guide-System-Search).

The radar picture is decoration, and the system and station artwork is an illustration, not the real place.

### The station panel

Its title says where you are: **STATION DOCKED AT**, **CURRENT LOCATION — NOT DOCKED** or
**CURRENT LOCATION — ON FOOT**. Docked, it shows the station's type, distance from the arrival star, faction,
**Landing pads** and **Station state**, then the **Station services** tiles. You can star a station as a favourite
too.

The tiles show the services the station listed. A lit tile you can click opens the matching page:

| Tile | Opens |
|---|---|
| **Outfitting** | The module search in [System Search](FrameShift-Guide-System-Search#find-the-nearest-seller-of-a-module) |
| **Shipyard** | [Ships & Builds](FrameShift-Guide-Ships-Builds) |
| **Commodities Market** | [Commodities](FrameShift-Guide-Trade#commodities) |
| **Mission Board** | [Missions](FrameShift-Guide-Trade#missions) |
| **Traders** | Material traders and technology brokers in [System Search](FrameShift-Guide-System-Search) |

FrameShift Command never works out a station's services from its type. If the journal has no service list, it says
**No verified service list available.** With EDSM switched on (**Settings → Providers & Privacy → EDSM**), it also
checks EDSM's community report for the station and marks that data **Community Reported**. Journal data is marked
**Journal Confirmed**.

### AI SEARCH / ASSISTANT

A box to ask a question, such as "nearest material trader". Pressing the arrow opens **AI Search** with your
question filled in; it does not send it until you do. It needs your own OpenAI key and your consent. Until then it
reads **Optional · configure in Settings**. See [AI Search](FrameShift-Guide-Settings#ai-search).

### Route button

With a route plotted in the galaxy map, the toolbar shows **Explorer route · N waypoints**. It opens the route on
[Explorer](FrameShift-Guide-Exploration).

---

## Current System Discoveries

At the bottom, **Current System Discoveries** collects what FrameShift Command noticed in this system on this visit,
in three panels:

- **Mining:** hotspots and pristine rings. **Open Mining** goes to [Mining](FrameShift-Guide-Mining-Combat).
- **HGE:** confirmed and predicted high grade emissions. **Open HGE Finder** goes to the [HGE Finder](FrameShift-Guide-System-Search#hge-finder).
- **Exobiology:** a summary card when life is possible here. **Open Explorer** shows the details.

Mark an entry read, or dismiss it. The X at the top of a panel clears that panel for this visit. Drag the bottom
edge to make the window taller or shorter; the reset button puts it back to the automatic height.

---

## Arrival notices

When you jump into a system, FrameShift Command tells you what is worth knowing there:

| Notice | When |
|---|---|
| **High Grade Emissions confirmed** | Your journal shows an HGE in this system that has not expired. It shows the time left. |
| **Potential HGE materials** | The system's faction state and allegiance match the rules for an HGE material. This is a prediction, not a signal. |
| **Pristine mining hotspot identified** / **Mining hotspot detected** | You mapped a ring with hotspots here, or, with Spansh switched on, Spansh has reports of them for this system. |

A notice appears as a small card for a few seconds. **Open details** takes you to the right place: a confirmed HGE
to the HGE Finder's **Confirmed in current system**, a predicted one to **Find candidate systems** with the material
filled in, a mining notice to Mining. Several arrivals queue up. Every notice also goes into Current System
Discoveries, so you can read it later.

Notices come only from live play. They do not fire for your journal history, in the simulated replay, or for the
system you are in when FrameShift Command starts: you need one jump first.

Predicted HGEs depend on faction states that change, and Spansh reports can be out of date.

### Popup settings

Under **Settings → Notifications & Overlay**:

- **Notification destination:** **FrameShift Command only** (the default), **Elite Dangerous game overlay only**,
  **Both application and game overlay**, or **Popup notifications disabled**. With popups off, notices still go to
  Current System Discoveries.
- **Popup duration:** 3, 5 or 10 seconds. **Play one notification sound** adds a sound.
- **Notification categories:** switch off **HGE** or **Mining** to stop those notices altogether.

The game overlay options show the cards over the game itself. They are **Windows only**: on Linux, notices show in
FrameShift Command only. See [Settings](FrameShift-Guide-Settings#notifications-and-overlay) for monitor, position
and size. FrameShift Command can also speak HGE and mining notices once you switch on
[voice announcements](FrameShift-Guide-Settings#voice-announcements).

---

## MATERIALS COLLECTED

When you pick up materials while playing, a **MATERIALS COLLECTED** notice appears at the top of the Dashboard. It
lists your latest pickups with how many you hold against the limit, and how much **space left** you have. It clears
after 30 seconds, or close it with its X.

---

## Customize

**Customize** in the toolbar opens the Dashboard's settings. Press **Done** to close them.

- **Spacing:** **Compact** or **Comfortable**.
- **Show unlisted station services:** also shows the services a station did not list, greyed out and marked
  **Not listed**.
- **Save layout**, **Load saved** and **Reset default** keep and restore your Dashboard layout. Layouts live in the
  app's window storage, not in the database, so a database backup does not include them.

---

## With Elite Intel

Say *"open the dashboard in FrameShift"* and VEGA brings FrameShift Command to this page. With voice announcements
on and **Speak through Elite Intel** on, VEGA speaks the arrival notices in your ship's voice. See
[Voice control](FrameShift-Voice-Control) and [FrameShift Command with Elite Intel](FrameShift-Elite-Intel).
