# FrameShift Command: Materials and Engineering

[FrameShift Command](FrameShift-Command)'s **Materials** page shows the engineering materials you hold, where to get
more and what a trade at a material trader gives you. **Engineering** tracks your progress with the engineers and plans
your unlocks, blueprints and the materials they cost. Both work offline, from your game journal and the reference data
that comes with the app.

---

## Materials

Pick **RAW**, **MANUFACTURED** or **ENCODED**. Materials sit in their families, one row each, in the order a material
trader lists them. Each tile shows its grade, how many you hold against how many you can carry, and what your saved
builds and goals still need: **Short N** or **Ready · N planned**.

![FrameShift Command, Materials, a material's best locations](images/fsc-guide-materials.png)

### Filter the inventory

- **Search materials…** finds one by name.
- **Grade** shows one grade only.
- **Owned only**, **Missing for builds** and **Watchlist only** narrow the grid. The star on a tile adds it to your
  watchlist.
- **Family** shows one family; **Sort** switches between **Trader order** and **Alphabetical**.
- **Reset filters** clears them all.

Your choices are kept for each commander. Guardian and Thargoid materials are marked **Non-tradable materials**. Where
the app cannot prove a limit, it says **Limit unverified** rather than guess.

### Where to get a material

Click a tile. The dialog has five tabs:

- **Best locations**: known sites from the reference data. Filter them by **All**, **Surface**, **HGE**, **Mission** or
  **Other**. Click a system name or the coordinates to copy them. For a surface site, **Track Location** opens the
  Surface Tracker. For a high grade emission material, **Find HGE Candidates** opens the
  [HGE Finder](FrameShift-Guide-System-Search#hge-finder) ready to search.
- **Details**: how the material is gathered, and how much your builds and goals need.
- **Used in**: the saved builds and the blueprints that use it.
- **Traders**: what a trade gives you, and the nearest material traders of the right kind. **Search traders within 100
  LY** needs **Settings → Providers & Privacy → Spansh → Allow Spansh nearby searches**. **Find nearby material
  traders** opens [System Search](FrameShift-Guide-System-Search) filtered to that trader.
- **Notes**: farming notes and links.

A reference site is an area, not a promise: reaching the coordinates does not prove a deposit is there.

**Your own locations.** On **Best locations**, the **Personal location** button opens a form: system, body, site name,
latitude, longitude, the date you saw it and notes. Tick **I personally verified this material at these
coordinates.**, then **Save personal location**. Your sites stay apart from the reference sites.

### Plan a trade

Open **Trade planner**. Choose the **Category**, what you **Give**, what you **Receive** and the **Quantity wanted**.
The planner shows the **Bundle rate**, how much to give, and **Projected stock after trade**. A line under it says
whether you have enough to give and whether the result fits your capacity. Trading up a grade in one family costs 6
for 1; trading down gives 3 for 1; changing family costs more. Odyssey and Guardian materials cannot be traded. Your
stock changes only when the game reports the trade.

### Surface Tracker

The Surface Tracker is a small window that guides you to a surface site on foot or in the SRV. It opens from **Track
Location**, from the **Tracker** button on the Materials page, or from the **Surface Tracker** button that stays on
every page while a target is set. It shows a compass with the turn to make, your coordinates and the target's, the
surface distance and your altitude, and says **TARGET REACHED** when you are within the **Arrival threshold (m)**
(100 m to start with). **Stop tracking** ends it.

Under **Tracker settings**, **Always on top** keeps it over the game; play in a borderless window for that, as
exclusive fullscreen hides other windows. It works on Windows and Linux.

---

## Engineering

The page has four tabs: **Overview**, **Engineering Planner**, **Unlock Tree** and **Pinned Blueprints**.

### Overview

Every engineer, grouped by straight-line distance from your current system (**In this system**, **Within 100 LY** and
so on). **Search engineers…** finds one by name or by what they work on. Each card shows how far you are with that
engineer (**Invited**, **Unlocked** and so on), the maximum grade of each thing they engineer, your access grade and
the blueprints they offer. For an engineer who has invited you, **To unlock** lists what they ask for, with **View
requirements on Inara** to read more in your browser.

Your progress comes from the game journal alone. An engineer you have never met in the journal shows as unknown, and
partial deliveries are not tracked.

### Engineering Planner

![FrameShift Command, Engineering Planner, blueprint planner](images/fsc-guide-engineering-planner.png)

At the top, **Engineering focus** narrows the engineers to one kind of work (for example **Jump Range / FSD** or
**Shields**). **Guidance & Next Steps** suggests what to do next.

To plan a blueprint, use **Engineering Blueprint Planner**:

1. Choose the **Engineering category**, then the **Compatible module**. Your own modules and saved builds come first.
2. Choose the **Blueprint**, the **Desired grade** and an **Experimental effect**, or **None**.
3. Give it a **Goal name** if you like.
4. Check **Estimated remaining rolls — editable, not guaranteed**: how many rolls you expect per grade. Change them to
   match your luck. **Use recorded module progress for budget** starts from what your module already has.
5. Read the **Combined material budget**: required, recorded and missing, for each material, with a possible trade
   where one helps.
6. Press **Save engineering goal**.

To plan a whole ship, use **Plan a saved ship build** under **Personal Engineering Goals**: **Select a local build**,
then **Save build engineering goal**. Each goal shows its next step and the materials it still needs. You can pause it,
edit it, mark it done (**Mark locally complete**) or remove it.

### Unlock Tree

A graph of who refers you to whom: **Unlocked**, **Invited** and **Unknown** in the legend. Click an engineer to see
their system (with **Copy**) and the **Unlock Requirements · evidence checklist**. Where the journal cannot tell
whether you met a requirement, record it yourself under **Manual tracking**. **Add unlock goal** adds the unlock to
your goals. A manual tick is a note for you: it never changes your access in the game.

### Pinned Blueprints

Keep a note of the blueprint you mean to pin with each engineer. These pins live in FrameShift Command only: they do
not read or set your pins in the game, so match them by hand. Goals, pins and manual records are kept for each
commander.

---

## With Elite Intel

Ask VEGA what a saved build still needs engineered, or who can engineer one of your fitted modules: see
[Engineering](FrameShift-Engineering). Open Materials on a tab (*"show the manufactured tab in FrameShift"*) or any
Engineering tab by voice: see [Voice Control](FrameShift-Voice-Control).
