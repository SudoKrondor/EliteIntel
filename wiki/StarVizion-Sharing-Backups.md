# StarVizion: Sharing, Backups and Settings

Give a Vizlet to a friend, keep what you made safe, and set StarVizion up as you like it.

---

## Share what you made

**To give:** choose **Export…** in the **···** menu of a Vizlet or a HoloFrame, or in the right-click menu of a node or
a Cortex. You get one file, with its sounds in it.

**To get:** press **Import…** in **LIBRARY**, or drop the file on StarVizion's window.

![The Import… button and an imported Vizlet, switched off](images/sv-import.png)

| You share | The file ends in |
|---|---|
| A Vizlet | `.svvizlet` |
| A HoloFrame with its Vizlets | `.svholoframe` |
| A Cortex | `.svcortex` |
| A single node | `.svengram`, `.svsynapse`, `.svkinesis`, `.svglia` |

- An imported Vizlet or HoloFrame is **OFF**. Look at it first, then switch it on.
- If it was made for a controller, [pick yours](StarVizion-Controllers#pick-another-device).
- The serial number of your controllers is **not** in the file, and neither are your YouTube key and your Twitch sign-in.
- A file cannot run a program. It holds only shapes, settings and formulas.

---

## Backups

StarVizion makes a backup at the first start of each day, and keeps the last seven. Change the number under **Settings →
Backups → Automatic**. **Back up now** makes one that stays until you delete its file.

![A backup opened in Settings](images/sv-backup.png)

Click a backup to see what is in it, and then:

- **Put back** brings back one thing you no longer have. If you still have it, the button says **Put back a copy**, and the
  one from the backup goes beside yours.
- **Put everything back…** makes all of it as it was. What you have now is backed up first. This cannot be undone with
  **Undo**.

A backup does not hold your theme, the layout of the window, your YouTube key or your Twitch sign-in.

The backups are in a folder beside your data, which is named under **Backups**. A broken disk takes both, so copy one to
another place now and then.

---

## Settings

The gear in the top bar opens them.

![The Settings window](images/sv-settings.png)

| Setting | What it does |
|---|---|
| **Theme** | **Dark**, **Light**, **Colour-blind friendly** or **High contrast**. It changes StarVizion, never your Vizlets. |
| **Text size** | From 90 to 150%. **Ctrl** with **+** or **−** changes it too, and **Ctrl+0** puts it back. |
| **Moving dashes on Signal wires** | Shows on the wires which way the data goes. |
| **Volume** | How loud all sounds are. |
| **Updates** | See [Updates](StarVizion-Getting-Started#updates). |
| **Backups** | See above. |

---

## Where your data is

| | Windows | Linux |
|---|---|---|
| What you made | `%APPDATA%\StarVizion` | `~/.local/share/StarVizion` |
| Settings | `%APPDATA%\StarVizion` | `~/.config/StarVizion` |

Start StarVizion with `--data-folder` and a folder to keep a second, separate set:

```bash
./StarVizion-x86_64.AppImage --data-folder ~/StarVizion-test
```

---

## What leaves your computer

| When | What | To whom |
|---|---|---|
| At the start, if you did not switch it off | A question for the newest version. GitHub sees your IP address, as any website does, and nothing about what you do. | GitHub |
| Once a day, if you did not switch it off | The version, and whether it is Windows or Linux, under a random ID that says nothing about you, so that we see how many use StarVizion. Google sees your IP address, as any website does. | Google (Firebase) |
| While YouTube is connected | Your API key and your stream's id | Google |
| While Twitch is connected | Your sign-in | Twitch |

That is all. What you do and what you make is never counted or sent to us, and there is no account with us and no
advertising. To switch the daily count off, open **Settings** and take the tick off **Count this installation**.

The key and the sign-in are saved in files
on your computer, and never written to the log. They are not encrypted, so do not give your data folder to anyone.
