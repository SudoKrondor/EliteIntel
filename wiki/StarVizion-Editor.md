# StarVizion: The Editor

The **EDITOR** tab is where you build. Each Vizlet opens in a tab of its own with its graph, and its real window on
your desktop changes while you work. There is no OK and no Apply.

![The editor with its three panes](images/sv-editor.png)

---

## The parts of the screen

**Left: Input sources.** Everything that brings in live data. **DEVICES** are your controllers, **PLUGINS** are
YouTube, Twitch and Streaming. Drag an icon onto the graph to use it. The search box finds a device, an axis, a button
or an item by name.

**Middle: the graph.** A tab for each open Vizlet or HoloFrame. Drag a tab to an edge to see two side by side, or out
of the bar to let it float. Double-click it to rename the Vizlet.

**Right: the pane that starts folded.** It has three tabs:

- **Library** has the templates and the parts you saved. Drag one onto the graph.
- **Selected Node** has every setting of the node you clicked.
- **Vizlet Window** has the settings of the [window](StarVizion-On-Screen#the-vizlets-window).

**The toolbar** has **+ New Vizlet**, **+ New Vizlet from template**, then **+ Engram**, **+ Synapse**, **+ Glia** and
**+ Kinesis**, and **Make Cortex**.

---

## Moving around

| To | Do this |
|---|---|
| Move the graph | Mouse wheel, or drag the empty graph |
| Zoom | **Ctrl** + mouse wheel, or the buttons at the bottom right |
| See everything | **Fit all** |
| Find a node | **Ctrl+F**, type a part of its name, **Enter** for the next one |
| Make a node smaller | Double-click its title bar |
| Make a node wider | Drag its edge |

---

## Connecting

- **Drag a piece** by its name onto a slot, or onto a line that says **drop here**.
- One piece can go into as many slots as you like.
- **Take it off** by dragging it away from its slot, or with the **×** beside it.
- When a piece cannot go somewhere, nothing changes, and a line above the graph says why.
- **Click a piece's name** to rename what it stands for. Formulas that use the name change with it.

---

## Selecting, copying and deleting

| To | Do this |
|---|---|
| Select several nodes | **Ctrl**+click, or hold **Ctrl** and drag a box. **Shift** works too. |
| Duplicate, with the same connections | **Ctrl+D** |
| Copy to this or another Vizlet | **Ctrl+C**, then **Ctrl+V** in the other graph |
| Delete | **Delete** or **Backspace** |
| Undo and redo | **Ctrl+Z**, and **Ctrl+Y** or **Ctrl+Shift+Z** |
| Everything else | Right-click the node |

Undo goes back up to 500 steps, until you close StarVizion.

---

## Number boxes

Drag a number left or right to change it, press the arrow keys, or click it and type. Hold **Shift** for bigger steps
and **Alt** for finer ones.

---

## Cortexes: folding a part away

When a graph gets large, put a part of it into a **Cortex**, a frame with a name.

1. Select the nodes.
2. Press **Make Cortex** and type a name.
3. **Collapse** makes it one small node, and **Expand** opens it again.

![A Cortex, expanded and collapsed](images/sv-cortex.png)

Everything in it goes on working. **Ungroup** removes the frame and leaves the nodes. You can copy a whole Cortex to
another Vizlet, save it to the Library, or [export it](StarVizion-Sharing-Backups#share-what-you-made). The Vizlet node
cannot go into a Cortex, and neither can another Cortex.

---

## When something is wrong

**Problems**, in the bottom bar, shows how many things need fixing: a formula with a mistake, or a controller that is
unplugged. **Show in graph** opens the right Vizlet and selects the node. Until you fix a formula, the drawing stays
as it was when the formula last worked.
