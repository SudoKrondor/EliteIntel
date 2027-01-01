# StarVizion: Shapes, Text and Sound

An **Engram** is what is drawn: a shape, a text, a grid, or a sound that is played. Press **+ Engram** to make one. It
can go straight onto the Vizlet, or onto a [Synapse](StarVizion-Synapses) when something should change it.

![An Engram's node with its groups open](images/sv-engram-node.png)

---

## On the node

- **Visible** shows or hides it.
- **WHAT IT DRAWS** has the shape and its measures.
- **LOOK** has the fill and the outline. Each has a colour and how see-through it is. An outline can be **Inside**,
  **Centre** or **Outside**, and **Solid**, **Dashed** or **Dotted**.
- **STARCALC** is for [formulas](StarVizion-Formulas).
- **Edit** opens the [Engram editor](#the-engram-editor).

The chain beside **Width** and **Height** keeps the two in proportion.

The **In Synapse** switch beside a setting decides whether a Synapse shows a line for it. Switch it on for what you
want your stick or a button to change.

---

## The shapes

| Group | Shapes |
|---|---|
| Round | Circle, Ellipse, Half circle, Ring, Pie wedge, Arc, Arc band |
| Straight | Square, Rectangle, Rounded rectangle, Capsule, Bar, Diamond, Hexagon, Polygon, Trapezoid, Parallelogram |
| Triangles and stars | Triangle, Equal-sided triangle, Right triangle, Star, Heart |
| Lines | Line, Dashed line, Curve, Polyline, Path, Closed outline |
| For instruments | Arrow, Chevron, Cross, X, Crosshair, Tick marks, Bracket corners |
| Grids | Grid, Dot grid, Polar grid, Radar |
| Text | Text box, Text canvas |
| More | Custom formula, Audio |

Each is a starting point. A **Bar** is a rectangle with other numbers, so you can go from one to the other. **Bitmap**
is there but grey: pictures come later.

---

## The Engram editor

Press **Edit** on the node. The editor opens in a tab of its own.

![The Engram editor with the shape tiles and a Path in the preview](images/sv-engram-editor.png)

On the left you pick a shape, in the middle are its settings, and the preview shows it large.

**Drawing a Line or a Path,** in the preview:

| To | Do this |
|---|---|
| Add a point at the end | Click |
| Add a point in between | **Ctrl**+click on the line |
| Move a point | Drag it |
| Bend a stretch | Drag the diamond in its middle |
| Remove a point | Right-click it |

**Back to …** puts the shape back as it was when you picked it.

---

## Text

There are two kinds:

- **Text box** is for words you type, such as a label.
- **Text canvas** is for words that come from elsewhere, such as your chat. Put it on a Synapse and attach
  [YouTube or Twitch](StarVizion-Live-Chat).

| Setting | What it does |
|---|---|
| **Font**, **Font size** | StarVizion offers the fonts on your computer. |
| **Direction** | Which way the text runs: across, upside down, up, down, or upright letters under each other. |
| **Lines align** | Left, centre or right. |
| **Lines grow** | Where new lines go. **Up** keeps the last line at the bottom, as in a chat. |
| **Wrap width** | Where a line breaks. 0 breaks it at the edge of the window. |

For text over a game, switch the outline on and make it black. White letters with a dark edge can be read on anything.

---

## Sound

Pick **Audio**, press **Choose file**, and then **Listen**. StarVizion takes WAV, MP3, Ogg Vorbis and
FLAC files up to 10 MB. It makes its own copy, so you can move or delete yours.

An Audio plays **once when something happens on your stream**, such as a follow or a Super Chat. Put it on a Synapse,
and drop the event on **WHEN PRESSED**. See [Alerts](StarVizion-Live-Chat#make-an-alert).

**A button on your controller does not play a sound.** The node says "stays silent" when only a controller's button is
there.

Each Audio has a **Volume**. The one for everything is in **Settings**, and the speaker in the top bar mutes all of
them.
