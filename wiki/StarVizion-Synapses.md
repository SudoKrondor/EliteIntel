# StarVizion: Synapses

A **Synapse** is where your data meets your drawing. Attach a shape to it, drop an axis or a button on it, and the
shape moves, grows, turns or lights up.

![A Synapse's node with its parts](images/sv-synapse-node.png)

---

## Attach things

Everything goes onto **drop here to attach**:

| Drop | What happens |
|---|---|
| An **Engram** | It is drawn. You can attach several. |
| An **axis** | The first moves the drawing **Left/right**, the second **Up/down**, and the third is **Rotation**. Pick another in the list on the line. |
| A **button** | It goes onto [WHEN PRESSED](#when-pressed). |
| A **Kinesis** or a **Glia** | It [moves](StarVizion-Motion-Effects#kinesis-place-and-motion) or [glows](StarVizion-Motion-Effects#glia-glow-blur-and-colour). One of each. |
| A **plugin** | Its items can be used in texts and formulas. |
| Another **Synapse** | Its whole drawing is moved and changed along with this one. |

Then drag the Synapse's own piece onto the Vizlet node.

---

## The lines

Below the group **WHEN PRESSED** is a line for everything the Synapse can change, grouped by the node it comes from. Drop an axis
on a line, and that is what it changes.

| On a line | What it is for |
|---|---|
| The small round button | Turns the direction round. |
| The box with **°** or **px** | How far a full axis goes. |
| **Fit** and **Pixels** | In **Fit**, a full axis reaches the edge of the window, however large that is. In **Pixels**, 1 is one pixel. |
| A box with **only here** | You changed a value in this Synapse only. The **×** puts it back. |
| **ƒ** | Opens the [formula](StarVizion-Formulas). Red means that it has a mistake. |

Is the line you need not there? Go to the Engram, the Kinesis or the Glia, and switch on **In Synapse** beside that
setting.

**Filled only** hides every line that is not in use.

---

## When pressed

Drop a button on the Synapse and choose what it does. You can switch on several at once.

| Effect | Released | Pressed |
|---|---|---|
| **Fill in** | An outline | Filled |
| **Change colour** | Its own colour | The colour you pick, red at first |
| **Light up** | As it is | Glows |
| **Brighten** | Faint | Bright |
| **Grow** | As it is | 1.3 times as large |
| **Appear** | Not there | There |

![WHEN PRESSED with two effects on](images/sv-when-pressed.png)

The lines that an effect uses get two boxes, **Released** and **Pressed**, where you set your own values. A grey effect
says why when you point at it.

An event of your stream, such as a follow, works exactly like a button. See
[Alerts](StarVizion-Live-Chat#make-an-alert).

### Many buttons at once

Drag the piece beside **BUTTONS** on a device, or beside a group of eight, onto the Synapse. The shape is drawn once
for each button, and each copy answers to its own.

Under **Arrange**, lay them out as a **Ring**, **Row**, **Column** or **Grid**.

To put each one exactly where it is on your real controller, press **Edit** on the Synapse, and in the preview choose
**Place buttons**.

![Buttons placed like the real controller, one pressed](images/sv-place-buttons.png)

---

## Drawing size and place

Under **DRAWING SIZE AND PLACE** you give the Synapse a part of the window, such as the left half. The nine dots
choose which corner or edge it holds on to. What lies outside that part is cut off.

---

## Copies

**Copies** draws the same shape many times. Switch it on and write how many:

| You write | You get |
|---|---|
| `Dot * 4` | Four dots on the same place |
| `Dot * (5, 3)` | Five across and three down |

On the lines under it you say how each copy differs, with the words `copy`, `copies`, `column`, `columns`, `row` and `rows`:

```text
Dot * (5, 3)
  OffsetX = spread(column, columns, SynapseWidth)
  OffsetY = spread(row, rows, SynapseHeight)
```

This spreads fifteen dots evenly over the drawing. There can be 100 copies at most.

---

## The Synapse editor

Press **Edit** on the node, or double-click an empty part of it, for more room.

![The Synapse editor with the preview and TRY IT](images/sv-synapse-editor.png)

- **PREVIEW** shows the drawing **In the Vizlet window** or **Close up**. Drag its frame to move or resize it.
- **TRY IT** plays with the drawing without touching your controller: slide an axis, or hold a button. **Back to real**
  ends it.
- The tabs have the formulas, all in one place, and the buttons.
