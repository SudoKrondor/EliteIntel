# FrameShift Command: Tactical HUD and Overlays

The **Tactical HUD** draws panels over your cockpit: what you need for mining, exobiology or combat, and live alert
cards, read from the game journal. It is experimental. FrameShift Command also has a few smaller windows that stay on
top of the game; they are listed at the end of this page.

---

## What the HUD shows

The HUD has one layout for each activity. Each has a strip at the top naming the mode, panels on the left and right,
a strip at the bottom, and the alert cards.

| Layout | Left | Right | Bottom |
|---|---|---|---|
| **Mining** | Your last prospector scan | The mining session: cargo, limpets, refined, cores | The mining trip |
| **Exobiology** | Sample tracking: species, progress | Surface survey: position, heading, altitude | The expedition |
| **Combat** | Target intelligence | Your defensive status | Combat missions and session |
| **Notifications** | Ship readout: shields, hull, fuel, cargo | Navigation | Your location |

The Mining layout also has a **Prospector advisory** cue. The HUD picks the layout from what you are doing (see
[Adaptive HUD](#adaptive-hud-and-virtual-reality)).

![Tactical HUD over the cockpit while mining](images/fsc-guide-tactical-hud.png)

---

## Turn it on

1. Make sure the journal is connected (**Settings → Journal Connection**).
2. Set the game to borderless or windowed mode.
3. Open **Settings → Tactical HUD — Experimental** and switch on **Enable Tactical HUD**.

The HUD starts straight away with your live journal data, and again every time FrameShift Command starts, until you
switch it off. Switching it off stops the HUD and keeps your layouts. The **Overview** tab has **Start**, **Stop** and
**Restart** if you need them.

### Try it with demo data

On **Overview**, click **Launch prototype test mode**. The HUD shows demonstration data, marked **DEMO DATA**, so you
can see it without flying. **Desktop test monitor** chooses the screen it uses in this mode (−1 is your main screen).
Click **Start** to go back to live data.

---

## Arrange it

The **Cockpit preview** on the left of the settings shows the HUD as it will look. Choose **Mining**,
**Exobiology**, **Combat** or **Notifications** above it to pick the layout you are editing. Drag a panel in the
preview to move it, or select it and use the arrow keys.

In the **Layout editor** tab:

- **Panel to edit**: the left or right panel, the top or bottom strip, or the **Prospector advisory** (Mining only).
  Each can be hidden with its show switch.
- **Panel scale**, **Panel opacity**, **Horizontal %** and **Vertical %**. The side panels also have **Twist (Y
  axis)** and **Tilt**, to match the angle of your cockpit.
- **Theme**: **HUD accent** (orange by default), **HUD opacity**, **Background opacity**, **Font size at 1080p**,
  **Border thickness** and **Glow intensity**.
- **Restore this layout** resets the layout you are editing. **Restore HUD defaults**, at the bottom of the page,
  resets everything.

**Layout profiles** keep whole sets of layouts, for example one per monitor. Type a **Profile name** and click **Save
current layouts**. Pick a **Saved profile** and click **Load layouts** to switch back.

---

## Notifications

The **Notifications** tab sets the HUD's alert cards. These are separate from FrameShift Command's own popups.

- **Notification preset**: **Balanced** (the default), **Minimal**, **Critical only**, or one tuned for **Mining**,
  **Exobiology**, **Combat** or **Exploration**. Changing a rule yourself makes it **Custom**.
- **Show live notifications**, **Compact notifications**, and **Summarize missed warnings** (a count of the warnings
  you missed while the HUD was hidden).
- **Streamer privacy**, on by default, hides the details of communications and wing notices.
- **Speak eligible notifications** reads alerts aloud. It needs the **Other** category switched on under **Settings →
  Voice Announcements**.
- **Category rules**: pick a **Notification category** (ship safety, mining, combat, missions and so on) and switch it
  on or off, set its **Minimum priority**, a **Category cooldown** and how long its cards stay.
- **Live notification history** lists past alerts, with search and filters. It is cleared when FrameShift Command
  closes unless you switch on **Keep history across restarts**.

---

## Visibility

The HUD hides itself in menus and maps, so it never covers the galaxy map, station services, the FSS and so on. The
**Visibility** tab lists these as switches, all on by default, plus **Hide when game loses focus**. It also hides
when the game is minimised.

Some screens give no signal the HUD can read, such as the Escape menu and external cameras. For those, set an
**Emergency hide shortcut**: it is **Unassigned** at first; choose one from Ctrl+Shift+F1 to Ctrl+Shift+F12. If
another program holds that key, the page says so; choose another. The shortcut, or the **Emergency hide** button,
hides the HUD at once. It stays hidden until you click **Resume when eligible**.

---

## Adaptive HUD and virtual reality

**Adaptive HUD** picks the layout from what you are doing: mining, exobiology, combat, travel, trading. Set
**Requested HUD mode** to **Automatic**, or lock one layout. An **Adaptive preset** (**Intelligent Balanced**,
**Combat Focused**, **Exploration Focused** and others) sets what it watches for and how readily combat takes over.

**Virtual reality** shows the panels in your headset through SteamVR. Start SteamVR, then set the **Presentation
target** to **VR only**, **Desktop and VR** or **Automatic** (**Desktop only** is the default). Under **Spatial
layout** you place each panel around you; the centre of your view is kept clear.

---

## Platforms

- **Windows**: play in borderless or windowed mode.
- **Linux**: needs an X11 session with a compositor, or XWayland on a Wayland desktop, with the game (Proton) running
  in the same XWayland. A native Wayland session without XWayland is refused.
- Exclusive fullscreen is not supported, on either system.

If something goes wrong, the **Diagnostics** tab has tips. Under **Review support report**, **Download support
report** saves a report to send to FrameShift Command's author.

---

## Other overlays

| Window | What it is | Turn it on | Platforms |
|---|---|---|---|
| Tactical HUD | The cockpit panels on this page | **Settings → Tactical HUD — Experimental → Enable Tactical HUD** | Windows, Linux |
| Carrier jump overlay | Your carrier's jump countdown, always on top | Fleet Carrier page → **Show jump overlay** | Windows, Linux |
| Navigation HUD | The next system of the route you track | Navigation page → gear → **Show HUD** | Windows only |
| In-game discovery popups | FrameShift Command's alerts shown over the game | **Settings → Notifications & Overlay → Popup Delivery → Notification destination** | Windows only |
| Surface Tracker / Exobiology Tracker | A compass to a material site or an organism, in its own window | Materials → **Tracker**; Explorer → **Pop-out tracker** | Windows, Linux |

None of them touches the game itself. All of them need borderless or windowed mode. See
[Route Planner and Fleet Carrier](FrameShift-Guide-Navigation-Carrier) for the carrier overlay and the Navigation
HUD, [Settings](FrameShift-Guide-Settings) for the popups, and [Exploration](FrameShift-Guide-Exploration) and
[Materials and Engineering](FrameShift-Guide-Materials-Engineering) for the trackers.

---

## With Elite Intel

Say *"turn off the FrameShift HUD"* or *"show the tactical HUD"*: see
[Voice control](FrameShift-Voice-Control#switch-the-tactical-hud-on-or-off). With Elite Intel connected, the HUD's
spoken alerts come in VEGA's voice: see [One voice for both apps](FrameShift-Elite-Intel#one-voice-for-both-apps).
