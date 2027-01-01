# StarVizion: Troubleshooting

Look at **Problems** in the bottom bar first. It lists what needs fixing, and **Show in graph** takes you there. The
**Output Log** beside it says what happened, and when.

---

## Starting

**Windows says "Windows protected your PC".** StarVizion has no paid certificate. Click **More info**, then **Run
anyway**.

**Windows says that Smart App Control blocked it.** A single program cannot be let through. StarVizion cannot run while
Smart App Control is on.

**The AppImage does nothing on Linux.** Make it executable with `chmod +x`, and start it from a terminal to see what it
says. If FUSE is missing, install `fuse3`. Your distribution has to be from 2022 or later.

**"StarVizion is already running."** Only one can use your data at a time. Look for its window, or end it in the task
manager.

**It says that what you made cannot be opened.** The file is damaged, or a newer StarVizion has saved it. **Start with a
new one** keeps the old file beside it under another name. Then put a [backup](StarVizion-Sharing-Backups#backups) back.
Or **Quit**, and install the newest version.

---

## I cannot see my Vizlet

1. Is it **ON** in **LIBRARY**? If it says **ON, hidden**, press **Show** on its HoloFrame, or look at **When to show**
   in its window settings.
2. Is anything on the **Vizlet node**? Only what is in its list is drawn.
3. Switch on **Show outline**. The window may be there, with nothing in it.
4. In **Vizlet Window**, set **X** and **Y** to 100. It may be on a monitor that is not there.
5. Is the game in exclusive fullscreen? Use **borderless** mode.

---

## It does not move

- Look at the device's node. Does the bar move when you move the stick? If not, the device is not connected, or it is
  another axis.
- **missing** or **to match** on the node: [pick your device](StarVizion-Controllers#pick-another-device).
- Is the line in the Synapse red? Its formula has a mistake.
- Is the axis on the right line? On **Rotation** it turns, and a circle that turns looks as if it stands still.

**My controller is not in the list.** On Linux, look for a command
[under the icons](StarVizion-Controllers#linux-a-controller-that-does-not-show-up). On Windows, see whether the
controller works in Windows' own game controller window.

---

## OBS

**My Vizlet is not in OBS's list (Linux).** Switch on **Capture window** in its window settings.

**The background is black.** On Windows, set the **Capture Method** to **Windows 10 (1903 and up)**. Or use a
[coloured background and a Color Key](StarVizion-On-Screen#if-the-background-is-not-see-through).

**The Vizlet is gone from over my game since I switched on Capture window (Linux).** A game that fills the screen covers
it. Duplicate the Vizlet and switch on **Capture window** in one of them only.

**There is a thin frame around it.** Switch off **Show outline**.

---

## I cannot click or drag the window

**Click-through** or **Locked** is on. Switch it off on the Vizlet's node or in **Vizlet Window**.

---

## Chat

- **Connect is grey.** Point at it: it says what is missing.
- **YouTube does not connect.** Is the stream live, and is its chat on? Is it this stream's address, and not the last
  one's? Is **YouTube Data API v3** enabled for your key?
- **It stops with a message about quota.** Google's daily allowance for your key is used up. It starts again at midnight,
  Pacific time.
- **Twitch asks me to sign in again.** You took the permission away on Twitch, or changed your password. Press
  **Connect**.
- **Nothing shows although it is connected.** Press **Try chat line**. If that line shows, wait for a real one.

**I hear no sound.** Is the speaker in the top bar muted? Is the volume up, in **Settings** and on the Audio? A sound
plays for an event of your stream only, not for a button of your controller.

---

## What this beta cannot do yet

- Show pictures or videos
- Use data from a game, or plugins made by others. An Elite Intel plugin is planned.
- Read the keyboard or the mouse
- VR on Linux
- Draw over a game in exclusive fullscreen
- Languages other than English

---

## Tell us

Found something that does not work? Come to the [Matrix chat](https://app.element.io/#/room/#krondor:matrix.org)
([new to Matrix?](Matrix-How-To)) or open an
[issue on GitHub](https://github.com/SudoKrondor/StarVizion/issues). Please say:

- your system, and whether you use Wayland or X11 on Linux,
- what you did and what you saw,
- and what the **Output Log** says.

If one Vizlet is the trouble, [export it](StarVizion-Sharing-Backups#share-what-you-made) and send the file along.
