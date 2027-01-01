# StarVizion: Getting Started

StarVizion turns live data into small animated windows called **Vizlets**: a dot that follows your stick, a bar that
fills with your throttle, your stream chat, a Super Chat that lights up the screen. Put them in OBS, over your game,
on a second monitor or in VR.

StarVizion **only reads** your controllers and shows what they do. It never sends or changes input, and it never
touches your game's files. It works with any game, or with none.

> **This is a beta.** Version 0.5.0 is the first one to download. The app is in English for now, so these pages use
> its English labels. Tell us what does not work in the
> [Matrix chat](https://app.element.io/#/room/#krondor:matrix.org).

![A Vizlet with a moving dot and a throttle bar over a game](images/sv-hero-in-game.png)

---

## Download

**[Get StarVizion from its releases page](https://github.com/SudoKrondor/StarVizion/releases)**

| Your computer | File |
|---|---|
| Windows 10 or 11, 64-bit | `StarVizion-Setup.exe` |
| Linux, 64-bit, a distribution from 2022 or later (Ubuntu 22.04, Debian 12, Fedora 36 and newer) | `StarVizion-x86_64.AppImage` |

Until version 1.0, every version is marked **Pre-release** on that page. Take the one at the top, and open **Assets**
if you do not see the files.

### Windows

1. Open `StarVizion-Setup.exe`. Your browser may say that the file is not often downloaded: keep it.
2. Windows may show **Windows protected your PC**, because StarVizion has no paid certificate. Click **More info**, then
   **Run anyway**.
3. Follow the setup. It installs for you alone and does not ask for an administrator.

If Windows says that **Smart App Control** blocked it, a single program cannot be let through. StarVizion cannot run
on that computer while Smart App Control is on.

### Linux

1. Put `StarVizion-x86_64.AppImage` where you want to keep it. It is the whole program; nothing is installed.
2. Make it executable, in the file's properties or in a terminal:

   ```bash
   chmod +x StarVizion-x86_64.AppImage
   ```

3. Open it. If it says that FUSE is missing, install `fuse3` with your package manager.

### Check the download (optional)

`SHA256SUMS.txt`, on the same page, has the checksum of both files. Compare it with what this prints:

```bash
# Windows
certutil -hashfile StarVizion-Setup.exe SHA256
# Linux
sha256sum StarVizion-x86_64.AppImage
```

---

## Your first Vizlet in two minutes

StarVizion comes with ready-made Vizlets, called templates. This one needs a joystick or a gamepad. No controller at
hand? Use **Dot Grid** or **YouTube Chat** instead, and skip steps 2 to 5.

1. Open the **EDITOR** tab, press **+ New Vizlet from template** and pick **Stick Radar**. Its window appears at once
   at the top right of your main monitor, and its graph opens in the editor.
2. Find the node that says **missing**. That is the stick the template was made with.
3. On that node, open the picker at the top and choose your own stick.
4. If the node asks you to match, press **Move it** beside **Roll** and move your stick sideways. Do the same for
   **Pitch** and move it forwards.
5. Move the stick. The dot follows.

![Stick Radar in the editor with the device node's picker open](images/sv-first-vizlet.png)

Drag the window where you want it. There is nothing to save: StarVizion saves every change by itself, and the top bar
says **✔ All changes saved**.

**Where next?**

| You want to | Read |
|---|---|
| Show it in OBS, over your game or in VR | [OBS, Games and VR](StarVizion-On-Screen) |
| Build one of your own, step by step | [Build Your First Vizlet](StarVizion-First-Vizlet) |
| Show your stream chat, or an alert with a sound | [Chat and Alerts](StarVizion-Live-Chat) |

---

## Around the window

![The LIBRARY tab with Vizlets, HoloFrames and the Library](images/sv-library.png)

- **LIBRARY** has everything you made, and the templates. You switch Vizlets on and off here. See
  [Library](StarVizion-Library).
- **EDITOR** is where you build. See [The Editor](StarVizion-Editor).
- **The top bar** also has **Undo**, **Redo**, a speaker button that mutes every sound, and the gear that opens
  **Settings**.
- **The bottom bar** has the **Output Log**, which is a record of what happened, and **Problems**, which lists only
  what needs fixing now. **Show in graph** beside a problem takes you to it.

---

## Updates

StarVizion looks for a new version when it starts. When there is one, the top bar names it:

- **What is new** shows what changed.
- **Update and restart** downloads it, checks that it really comes from us, installs it and starts StarVizion again.

Nothing is ever installed by itself. A restart closes your Vizlets for a moment, so **do not update in the middle of
a stream**. If an update fails, StarVizion says why, and nothing was changed.

In **Settings** you can switch off **Look for a new version at start**. **Also offer beta versions** is on until 1.0.

An older StarVizion cannot open what a newer one has saved, so going back to an older version means going back to a
[backup](StarVizion-Sharing-Backups#backups) too.

---

## Uninstall

- **Windows:** uninstall StarVizion in Windows **Settings → Apps**.
- **Linux:** delete the AppImage.

What you made stays. To remove that too, delete these folders:

| System | Folders |
|---|---|
| Windows | `%APPDATA%\StarVizion` |
| Linux | `~/.local/share/StarVizion` and `~/.config/StarVizion` |
