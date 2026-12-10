# FrameShift Command: Explorer and Exobiology

[FrameShift Command](FrameShift-Command)'s **Explorer** page follows your exploration from the game journal: the
bodies in the current system, your route, the species you are sampling, and what your unsold data is worth. It works
offline. Two online services, EDSM and Canonn, add to it if you switch them on.

The page has four tabs: **Overview**, **Active Route**, **System & Bodies** and **Exobiology**. The **History &
Discoveries** button and the gear (settings) are at the top.

---

## Overview

![Explorer Overview](images/fsc-guide-explorer-overview.png)

- **Current System** lists the bodies, bodies with biological signals first, with their type, signals, how far you
  have surveyed them, distance from arrival and estimated value. **View all bodies** shows the rest. The tag at the
  top says whether the system scan is complete. Click a body for its details.
- **Route** shows your plotted route and how many systems are left. **Open route planner** opens the **Active Route**
  tab.
- **Exobiology Findings** lists the species on the current system's bodies, how sure FrameShift Command is of each
  (from **Identified** down to **Predicted** and signals only), your samples and the base value.

### Earnings estimates

The strip at the top of **Overview** and **Exobiology** shows **Estimated Cartographics** and **Estimated
Exobiology**: what the data you have not sold yet is worth, since your last sale or your last death. Each has two
figures:

- **Base**: the value without bonuses.
- **With first bonus***: the value if every analysis is a first logged, five times the base. That is a best case,
  not a promise.

These are estimates. You earn the credits only when you sell the data, and partial sales or missing journals can make
them wrong.

---

## Active Route

**Active Route** follows one route at a time. Choose it in **Route mode**:

| **Route mode** | The route |
|---|---|
| **In-game Route** | The route plotted in the game. FrameShift Command only reads it: plot or clear it in the game. |
| **Imported CSV** | A route from a Spansh `.csv` file. Click **Import CSV** and choose the file. |
| **Saved Destinations** | Your own list. Type a **System name** and click **Add destination**. |

- **Route Stops** lists every system, marked current, visited or not visited, with a copy button.
- **Route Overview** shows the next waypoint, the jumps and distance left and the final destination.
- Click a stop to see it in **Selected Waypoint**: its star, distance from you, whether you have visited it, and
  whether it was discovered before you.
- **Export route** saves the route as a CSV file.

Saved destinations and imported routes never change the route in the game: plot it there yourself. This route is
also separate from the **Navigation** page's Route Planner: see
[Route Planner and Fleet Carrier](FrameShift-Guide-Navigation-Carrier).

With EDSM switched on, a destination name in warm red has no EDSM record, and one in grey is known to EDSM. No EDSM
record does not prove that nobody has been there.

---

## System & Bodies

Pick any system you have recorded in **Recorded system** (the current one is marked **Live location**). The **System
Bodies** table lists each body with its type, distance from arrival, scan state (mapped, scanned or signal only),
biological signals, atmosphere and gravity, and estimated value. **Search bodies** and **Body category** narrow the
list. **Details** opens a body, and the leaf button opens it on the **Exobiology** tab.

---

## Exobiology

![Exobiology tab with a tracked species](images/fsc-guide-exobiology.png)

### Sample a species

1. Pick the body in **Select a recorded body**. **Current Body** shows its atmosphere, gravity, temperature and
   biological signals.
2. **Exobiology Assistant** lists the species that may grow there, each with its evidence. A genus signal alone
   does not tell which species it is: predictions from the body's conditions are possibilities, not findings.
3. Click **Track species** on the one you are sampling. **Tracked Species** shows your samples (out of 3) and its
   base value.
4. **Biological Survey** lists every species on the body with its samples and status.

### The tracker

**Surface Tracker** (switch with **Show predictions**) shows your heading, your position, the nearest sample you have
taken and the distance you need from it before the next sample counts. It works from your recorded samples only.

**Pop-out tracker** opens the same guidance in a small separate window, so you can keep it beside the game. It needs
the desktop app (Windows or Linux), not the browser.

---

## History & Discoveries

**History & Discoveries** opens **Exploration History & Discoveries**, with three tabs: **History** (what you
observed), **Checklist** (the organisms you have recorded) and **Sales**. Search by system, body or species, filter by
**Recorded date** and category, and **Export filtered CSV**. This is your own journal only: new to your commander does
not mean new to the galaxy.

---

## Explorer Notifications

The gear opens **Explorer Notifications**, with three parts.

**Exobiology Intelligence** (also in **Settings → Providers & Privacy**, for each commander):

- **Enable exobiology intelligence**: the main switch for the exobiology features.
- **Include community reports** and **Automatically refresh community data on arrival**: use Canonn's sightings.
- **Environmental predictions**: suggest species from the body's conditions.
- **Minimum exobiology notification base value (Cr)**: 10,000,000 at first. Smaller finds do not raise a notice.
- **Allow Canonn read-only system lookups**: the Canonn consent, off until you switch it on.

**Discovery alerts**: **Confirmed biological signals**, **Genetic analysis completed** and **Genetic sample
recorded** are on; **Recorded Codex entry** and **High-value scanned body** are off. Alerts come only from new events
while you play: route updates, arrivals, imported history and replay stay silent.

**Where pop-ups appear**: the same delivery settings as **Settings → Notifications & Overlay**. **Notification
destination** sends them to FrameShift Command, over the game, both, or nowhere. Pop-ups over the game are Windows
only: on Linux they appear in FrameShift Command. See [Settings, Voice and Privacy](FrameShift-Guide-Settings).

---

## Online services

Both are off until you switch them on, and neither receives your journal or commander name.

- **EDSM** (**Settings → Providers & Privacy → EDSM**, **Allow EDSM system lookups**): sends your route's system names
  to EDSM to colour the destinations it knows. Results are kept for six hours.
- **Canonn** (**Allow Canonn read-only system lookups**, in the Explorer gear or Settings): sends the current system
  to Canonn for community sightings of species. Results are kept for six hours.

Community sightings can be incomplete or out of date. Bodies, scans, samples, route progress, values and history all
come from your journal and work without them.

---

## With Elite Intel

Elite Intel can open Explorer and each of its tabs by voice: see [Voice Control](FrameShift-Voice-Control). With
**Speak through Elite Intel** on, VEGA speaks FrameShift Command's discovery announcements: see
[One voice for both apps](FrameShift-Elite-Intel#one-voice-for-both-apps).
