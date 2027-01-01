# StarVizion: Library

The **LIBRARY** tab shows everything you made in three columns: your **Vizlets**, your **HoloFrames**, and the
**Library** with the templates and the parts you saved.

![The LIBRARY tab, with Vizlets that are on, off and hidden](images/sv-library.png)

---

## Your Vizlets

Each Vizlet has a card with its picture and name.

| On the card | What it does |
|---|---|
| **▶** | Switches the Vizlet on or off. On, its window is on your desktop. |
| **OFF**, **ON**, **ON, hidden** | What it is doing now. A hidden Vizlet is running but cannot be seen. |
| Double-click | Opens it in the [editor](StarVizion-Editor). |
| **···** | Rename…, Duplicate, Save to Library, Export…, Delete… |

![A Vizlet card with its menu open](images/sv-vizlet-card.png)

- **+ New Vizlet** starts an empty one and opens it in the editor.
- **Import…** brings in a file somebody gave you. See [Sharing and Backups](StarVizion-Sharing-Backups).
- Two Vizlets cannot have the same name. OBS finds a window by its name, so each needs its own.
- A Vizlet that was on when you closed StarVizion is on again the next time, unless you switch off **Open when
  StarVizion starts** in its [window settings](StarVizion-On-Screen#the-vizlets-window).

**Delete…** is final once you close StarVizion. Until then, **Undo** brings the Vizlet back.

---

## The Library column

Filter it by **Vizlets**, **Nodes** or **Cortexes**, and by **Template** (ours) or **User** (yours), or search by name.

To use something, press its **+**, double-click it, or drag it where you want it. You always get **a copy**: changing
it never changes the one in the Library.

To keep something of yours here, use **Save to Library**. It is in the **···** menu of a Vizlet, and in the
right-click menu of a node or a Cortex in the editor.

---

## The templates

| Template | What it shows | What it needs |
|---|---|---|
| **Stick Radar** | A dot that follows your stick over rings. | A stick |
| **Throttle Gauge** | A marker that moves along a bar. Make the window wider than it is tall, and it lies down. | A throttle |
| **Throttle Bar** | A bar that fills with the throttle. | A throttle |
| **Button Lights** | Eight lights, one for each button. | Any controller with buttons |
| **YouTube Chat** | Your live chat on YouTube. | [YouTube](StarVizion-Live-Chat#youtube) |
| **Twitch Chat** | Your live chat on Twitch. | [Twitch](StarVizion-Live-Chat#twitch) |
| **Streaming Chat** | Both chats in one, in the order the lines came. | YouTube, Twitch or both |
| **Super Chat on Top** | Super Chats one after the other, above your YouTube chat. | YouTube |
| **Range Rings** | Rings and spokes that fill the window. | Nothing |
| **Dot Grid** | Dots that fill the window. | Nothing |

There are two HoloFrame templates as well: **Flight Deck** (Stick Radar, Throttle Bar and Button Lights) and
**Streaming** (Streaming Chat, Stick Radar and Button Lights).

![The list of + New Vizlet from template](images/sv-templates.png)

A template with a controller says **missing** until you [pick your own device](StarVizion-Controllers#pick-another-device)
on its node.

---

## HoloFrames

A **HoloFrame** is a group of Vizlets that you switch on, off or out of sight together: one for flying, one for
streaming. A Vizlet can be in as many as you like.

- **+ New HoloFrame** makes an empty one. Or drop a Vizlet on that button, and the HoloFrame starts with that one in it.
- Drag more Vizlets onto its card.
- **▶** on the card switches all of its Vizlets on or off.
- **Hide** takes them out of sight without closing them, and **Show** brings them back. The windows stay open, so OBS
  does not lose them. Their sounds fade out too.

![A HoloFrame card with three Vizlets in it](images/sv-holoframe-card.png)

Switching a HoloFrame off closes only the Vizlets it switched on itself, and leaves the ones another HoloFrame that is
on still needs. A Vizlet in two HoloFrames hides only when both are hidden.

### The HoloFrame editor

Double-click a HoloFrame's card, or choose **Edit** in its menu. In the graph you see the HoloFrame and a node for
each Vizlet in it. Drag Vizlets in from the left, or take one out with **×**. Taking one out does not delete it.

You can also drag in **YouTube** or **Twitch**, and then choose on the HoloFrame's node:

- **Show while** connected: the whole set appears when you go live.
- **Hide while** connected: it disappears when you go live.

![The HoloFrame editor with YouTube shown while connected](images/sv-holoframe-editor.png)
