# FrameShift Command: Ships and Builds

**Ships & Builds** in [FrameShift Command](FrameShift-Command) shows the ships and stored modules your game journal
has recorded, and lets you plan ship builds and save them. It all works offline and changes nothing in the game: a
build is a plan, not your ship.

The page has four tabs: **My Fleet**, **Stored Modules**, **Build Planner** and **Saved Builds**.

---

## My Fleet

Your ships as the journal last saw them. Pick one to see its name, where it was last recorded, its rebuy, its jump
range and how fresh the loadout is. A ship you have not flown for a while shows its last known loadout.

- **View Loadout** lists every slot: module, class and rating, engineering and value.
- **Create From Recorded Loadout** starts a draft in the **Build Planner** from that ship as it is fitted. This is the
  quickest way to plan changes to a ship you own.
- **Create Empty Draft** starts a draft on that hull with nothing fitted.

### Ship model viewer

**View Ship Model** shows the hull illustration (**Hull**) or a photo (**Photo**). Under **3D model & viewer
controls** you can add your own 3D model: **Import 3D mesh** takes a GLB or STL file under 25 MB with fewer than
400,000 triangles (a GLB must hold its textures inside it). The model is kept for that hull. Drag to turn it, scroll to
zoom; **Auto rotate** and **Reset view** do the rest. **Replace mesh** and **Remove mesh** change or drop it.

---

## Stored Modules

Every module the journal has recorded in storage, with how many are engineered and where they are. Filter by **Module
Type**, **Size**, **Storage Location** and **Engineering State**, or search by name.

- **Plan Transfer** shows what a transfer involves. You arrange the transfer itself in the game.
- **Use Base Fit In Build Draft** puts the same module in a matching slot of your draft. Only the base module is
  copied, not its engineering.

---

## Build Planner

![FrameShift Command, Build Planner, Module Configuration](images/fsc-guide-build-planner.png)

### Plan a build, step by step

1. Pick a **Hull** and type a **Build Name**. A **Starter Fit** (for example **Exploration** or **Core mining**) fills
   a sensible fit to start from; **Custom** starts from scratch. Changing the hull starts a new draft.
2. In **Build Layout**, open **Core Internals**, **Optional Internals**, **Hardpoints** or **Utility Mounts** and
   click a slot.
3. In **Module Configuration**, choose a **Compatible module**, or **Reuse recorded stored module (base fit only)**.
   Set its **Power priority**.
4. For engineering, choose the **Engineering blueprint**, the **Target grade**, the **Remaining rolls at target grade**
   and an **Experimental effect (materials only)**. The dialog shows the **Required Materials** and **Available
   Engineers For This Blueprint & Grade**, with **Open in Engineering**.
5. **Find Where To Buy** opens the [outfitting search](FrameShift-Guide-System-Search#find-the-nearest-seller-of-a-module)
   to find the nearest seller (this needs Spansh switched on in **Settings → Providers & Privacy**).
6. Press **Apply to Draft**. Repeat for each slot.
7. Watch the figures at the top: **Shield Estimate**, **Hull Integrity Model**, **Dry Mass**, **Power Usage**,
   **Single Jump Estimate** and **Base Purchase Cost**. Under **Build Validation & Material Plan**, set the **Cargo
   load (t)** and **Fuel load (t)**, and check which modules stay powered.
8. Optionally note a **Role (local label)** and **Notes** under **Build Notes & Role**.
9. Press **Save**. If a build of that name exists, confirm **Replace Saved Build?**

Your draft survives page changes and restarts, but it is not saved until you press **Save**.

> **Only saved builds count.** Elite Intel, the engineering goals and the material needs on the Materials page read
> your saved builds. An unsaved draft is invisible to them.

### Find a jump fit

**Constrained Jump Fit Search** looks for the best jump range by changing only the frame shift drive and the power
plant. Enter a **Maximum full-fit cost (Cr)** and a **Minimum cargo capacity (t)**, press **Find jump fit**, then
**Apply candidate to draft** or **Discard candidate**.

### What is and is not modelled

- Costs are the catalogue's base prices.
- Engineering changes mass, power and jump range in the figures. Resistances, damage per second, speed, thermals and
  the stat effects of experimentals are **NOT MODELLED**.
- **Shield Estimate** is the shield's full strength, not its current health.
- Ship and module data come with the app, from Coriolis's published data. Coriolis itself is not used.

---

## Saved Builds

![FrameShift Command, Saved Builds, build comparison](images/fsc-guide-saved-builds.png)

The **Saved Build Library** lists your builds. Search them, filter by ship and sort by **Last updated** or **Name
(A–Z)**. For the selected build:

- **Load Build** opens it in the Build Planner to change it.
- **Duplicate** makes a copy to try a variant.
- **Engineering Materials Missing** lists the materials you are short of for its engineering.
- **Compare With** picks a second build. **Key Statistics Comparison** shows the differences side by side.
- **Delete** removes it, after you confirm.

### Import and export

FrameShift Command reads and writes two formats: **FrameShift JSON** and **SLEF**, the loadout format many Elite tools
share (files up to 500 KB). Use **Export FrameShift JSON** or **Export SLEF** on a build, and **Import FrameShift JSON
/ SLEF** to bring one in. If a SLEF file holds several loadouts, you pick one. An import becomes an unsaved draft:
read the warnings, then press **Save** to keep it. There is no Coriolis or EDSY import or export.

Builds are kept in FrameShift Command's own database, one set per commander.

---

## With Elite Intel

Pick a saved build by number, and VEGA finds where to buy the parts you are missing, plots the route and keeps a
shopping list on the overlay: see [Ship Builds](FrameShift-Ship-Builds). Then ask which engineers the build needs: see
[Engineering](FrameShift-Engineering).
