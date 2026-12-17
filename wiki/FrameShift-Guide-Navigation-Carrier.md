# FrameShift Command: Route Planner and Fleet Carrier

The **Route Planner** follows a neutron or fleet carrier route you plotted on [Spansh](https://spansh.co.uk), stop by
stop, as you arrive. The **Fleet Carrier** page shows your own carrier: where it is, its next jump and its services,
with a countdown window that stays on top of the game. Both work offline, from the game journal.

---

## Route Planner

Open **Navigation** in the menu (under **OPERATIONS**). The page is headed **Route Planner**. FrameShift Command does
not plot routes itself and never plots one in the game: it imports a finished route from Spansh and keeps track of it.

### Get a route from Spansh

1. On spansh.co.uk, plot a route with the **Neutron Plotter** or the **Fleet Carrier** planner.
2. Download the finished route as **JSON**. This is the format to use.

A CSV file works in FrameShift Command too, but only with English column headings, and it has no system addresses.
Elite Intel cannot fly a route without them, so a route imported from CSV can be tracked here but not flown by
voice. Galaxy Plotter routes and exploration body lists are refused: use a Neutron Plotter or Fleet Carrier export.

### Import it

1. Click **Import Spansh file** and pick the file. It is read on your computer; nothing goes online. The file can be
   up to 2 MB, with 2 to 2,000 systems.
2. The **Import route** preview shows the number of stops, the start and the end, and whether it is **Fleet Carrier
   jumps** or **Ship waypoints**. Check the **Route stops** list.
3. Change the **Route name** if you like. It starts as the file name.
4. Open **File details** to read any warnings, for example that a CSV file has no system addresses, or that the file
   has no tritium estimates.
5. Click **Save & track** to follow it now, or **Save for later** to keep the route you are following. **Cancel
   import** drops it.

![Route Planner tracking a carrier route](images/fsc-guide-route-planner.png)

### Saved routes

The **Saved routes** list keeps up to 20 routes (it shows **N / 20**), each marked **Tracking**, **Paused**,
**Completed** or **Saved**. Click a route to look at it. That does not change the route you are following: **Show
tracking route** takes you back to it. To follow the route you are looking at, click **Track route** (or **Resume
route** if it is paused, **Restart route** if it is finished).

Under **Route actions** you can **Rename** a route, **Export** it as a file, or **Delete** it. You cannot delete the
route you are tracking.

### Follow a route

The tracker shows the **NEXT SYSTEM** in large type, how many stops you have reached, and the light years left.
Progress moves on by itself each time you arrive in the next system.

- **Copy next system** puts the next system name on the clipboard, ready to paste into the galaxy map. Each row of
  **Route stops** has its own copy button.
- **Pause** stops tracking. The route keeps its place.
- **Mark reached** counts the next stop as reached. Use it only when an arrival was missed.
- Under **Route actions** while tracking: **Previous stop** steps back one stop, and **Correct next stop** with **Set
  next stop** moves you to any stop in the list.

A route is linked to the ship or the carrier it was planned for. If you switch, the page says so: switch back to
continue tracking. Neutron routes list waypoints, not every jump, and the tritium figures in a carrier route are the
file's estimates, not your tank.

### Navigation HUD (Windows only)

The gear button next to **Import Spansh file** opens the **Navigation HUD** settings. The Navigation HUD is a small
window that stays on top of the game and shows the next system and your progress. It works on Windows only. On Linux
its controls are greyed out.

- **Show HUD** turns it on. **Lock position and size** and **Click through** let your mouse reach the game.
  **Recover / unlock HUD** brings it back to the middle of the screen if you lose it.
- **Mode**: **Minimal navigation**, **Neutron / ship navigation** (adds boost, FSD health, refuel and neutron stops) or
  **Fleet Carrier navigation** (adds the departure countdown and the tritium estimate).
- Sliders set the opacity, scale, font size and window size.
- **Optional global shortcuts**: switch on **Enable global shortcuts** to hide and show it with Ctrl+Alt+N and copy
  the next system with Ctrl+Alt+C. You can choose other Ctrl+Alt keys.

Play in borderless or windowed mode: exclusive fullscreen can hide it.

---

## Fleet Carrier

The **Fleet Carrier** page shows the carrier you own, as the game journal last recorded it. If it says **No owned
carrier recorded**, open your carrier management screen in the game once. Squadron carriers and carriers you only
docked at are not shown.

- **Overview**: the carrier's name, callsign and location, the **Scheduled jump** with a live countdown and **Copy
  destination**, then **Tritium**, **Free capacity**, **Docking access** and the main services.
- **Services**: every carrier service, each **Active**, **Suspended** or **Not installed**.
- **Jump history**: your latest 50 jumps, each **Requested**, **Cancelled** or **Confirmed**.

Everything here is the last recorded state. The countdown keeps running when the game closes, but a countdown at zero
does not mean the carrier jumped: the page waits for the game to report the jump. Changes you made while FrameShift
Command was not running show up once the game writes them, for example when you next open carrier management.

### The jump countdown overlay

Tick **Show jump overlay** at the bottom of the page. A small window shows **JUMP IN** with the countdown, the
destination and the departure time. It stays on top whether the game is running or not. It works on Windows and
Linux, although the page's note mentions only Windows.

![Carrier jump countdown overlay over the game](images/fsc-guide-carrier-overlay.png)

Drag its header to move it. Click **Overlay settings** on the page for:

- **Lock position**, and **Click through to game** (the overlay's buttons stop working while it is on).
- **Show services**: adds Repair, Refuel, Rearm and Market tiles.
- **Width**, **Text size** and **Background opacity**.
- **Top right** / **Bottom right**: snaps it to that corner of its screen.
- **Unlock and recenter overlay**: brings it back if it is lost or locked.

The × on the overlay hides it. Play in borderless or windowed mode: exclusive fullscreen can hide it.

---

## With Elite Intel

Elite Intel lists the carrier and neutron routes you saved in the Route Planner and flies the one you pick, while
FrameShift Command tracks it. See [Saved routes](FrameShift-Saved-Routes).
