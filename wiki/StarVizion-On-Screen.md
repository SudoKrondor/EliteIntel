# StarVizion: OBS, Games and VR

Every Vizlet is a see-through window of its own. This page shows how to put it where you and your viewers want it.

| Where | How | Windows | Linux |
|---|---|---|---|
| [OBS](#in-obs) | Window capture | Yes | Yes, with **Capture window** on |
| [Over a game](#over-your-game) | Game in borderless or windowed mode | Yes | Yes |
| [Second monitor](#on-a-second-monitor) | Drag it there | Yes | Yes |
| [VR](#in-vr) | Desktop+ in SteamVR | Yes | Not yet |

---

## The Vizlet's window

Open a Vizlet in the editor, unfold the pane on the right and choose **Vizlet Window**. The most used switches are on
the Vizlet's own node in the graph too.

![The Vizlet Window panel](images/sv-vizlet-window.png)

| Setting | What it does |
|---|---|
| **Width**, **Height**, **X**, **Y** | Size and place. You can also drag the window on your desktop. |
| **Always on top** | Keeps it above other windows. |
| **Click-through** | Clicks go to the game behind it. While it is on, you cannot drag or right-click the window. |
| **Locked** | It cannot be dragged by accident. |
| **Open when StarVizion starts** | Brings it back at the next start if it was on. |
| **Show outline** | A thin line around the window, so you can find a new one. OBS and the headset show it too, so **switch it off when you are done placing**. |
| **When to show** | **Always**, or **Show while** or **Hide while** YouTube or Twitch is connected. |
| **Showing and hiding** | **None**, **Fade** or **Slide** from a side, and how many seconds it takes. **Try** plays it. |
| **Capture window** | See [In OBS](#in-obs). |
| **Member of** | The [HoloFrames](StarVizion-Library#holoframes) it is in. |

Right-click the Vizlet's window itself for **Edit**, **Lock** and **Close**.

---

## In OBS

### Windows

1. Switch the Vizlet on.
2. In OBS, add a source: **+ → Window Capture**.
3. Under **Window**, pick the one with your Vizlet's name.
4. Under **Capture Method**, pick **Windows 10 (1903 and up)**. It keeps the see-through background.
5. Switch off **Capture Cursor**.

### Linux

An ordinary Vizlet sits above everything, and programs such as OBS do not see it in their list of windows. So first
turn it into one that they do see:

1. In **Vizlet Window**, switch on **Capture window**.
2. In OBS, add **Window Capture (Xcomposite)** and pick the window with your Vizlet's name. StarVizion's windows go
   through XWayland, so this works on a Wayland desktop too.

![OBS with a Vizlet as a window capture source over a game](images/sv-obs-window-capture.png)

> **On Linux, a game that fills the screen covers a capture window**, even with **Always on top** on. If you want the
> same picture over your game and in OBS, make two: **Duplicate** the Vizlet, and switch on **Capture window** in one
> of them only.

### If the background is not see-through

On Windows you need **Capture window** only for this: switch it on first.
Under **Capture window**, set **Background** to **Colour** and pick one that your Vizlet does not use. Then add a
**Color Key** filter to the source in OBS with the same colour.

### While you stream

- Use **Hide** and **Show** on a HoloFrame, not on and off. A hidden window stays open, and OBS keeps it.
- Renaming a Vizlet renames its window, and OBS may have to be told again which one to capture.

---

## Over your game

1. Set the game to **borderless** or **windowed**.
2. Keep **Always on top** on.
3. Drag the Vizlet into place.
4. Switch on **Click-through**, so the mouse reaches the game.

![Vizlets over a game's cockpit](images/sv-over-game.png)

In **exclusive fullscreen** the game owns the whole screen, and a Vizlet cannot be drawn over it. Use borderless mode
or a second monitor.

---

## On a second monitor

Drag the window there. This works with every game mode, exclusive fullscreen too. If a monitor is unplugged, type new
numbers in **X** and **Y** to bring the window back.

---

## In VR

On **Windows**, use [Desktop+](https://store.steampowered.com/app/1494460/Desktop/), a free program for SteamVR:

1. Switch the Vizlet on, and start SteamVR and Desktop+.
2. In Desktop+, add a **window overlay** and pick the window with your Vizlet's name.
3. Place it in your cockpit, and set its size and distance.

![A Vizlet beside the stick in a VR cockpit](images/sv-vr-desktop-plus.png)

On **Linux** there is no way to do this yet.

---

## Desktop notes for Linux

- StarVizion's windows go through **XWayland** on a Wayland desktop. Without XWayland they cannot stay on top, be
  dragged or come back where they were.
- It is tested on KDE Plasma. GNOME should work, but we have not tested it as well.
- With fractional scaling a window can look slightly soft. On KDE, **System Settings → Display → Legacy Applications**
  lets programs scale themselves.
