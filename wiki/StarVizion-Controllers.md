# StarVizion: Controllers

StarVizion shows every joystick, throttle, set of pedals, wheel, gamepad and button box that your computer knows. It
only reads them, so it gets in the way of no game and no other program.

---

## Put a controller in your graph

Under **Input sources → DEVICES**, drag its icon onto the graph. A green dot means that it is connected.

![A device node with its axes and buttons](images/sv-device-node.png)

- **AXES** has a bar for each axis, which fills from the middle. Move something and see which bar moves.
- **BUTTONS** has a lamp for each button, in groups of eight. The four directions of a hat are the last buttons.
- **In use only** hides everything that is not connected.
- **DEVICE INFO** has the details, and lets you choose another icon.

Double-click the title to give the device a name of your own, such as `Left stick`. Click the name of an axis or a
button to name that, such as `Yaw` or `Trigger`. The names are used in every Vizlet, and in
[formulas](StarVizion-Formulas).

---

## What to do with an axis or a button

Drag it onto a [Synapse](StarVizion-Synapses):

- **An axis** on **drop here to attach** moves or turns the drawing. On one of the lines, such as **Width**, it changes
  that.
- **A button** goes onto **WHEN PRESSED**, and you choose what happens.
- **The piece beside BUTTONS**, or beside a group of eight, brings all of those buttons at once.

An axis runs from −1 to 1, with 0 in the middle. A throttle is usually −1 at one end and 1 at the other.

---

## Pick another device

You got a new stick, or a template or a friend's Vizlet was made with another one. You do not need to rebuild anything:

1. Open the picker at the top of the device's node and choose yours. Or drop your device's icon on the node.
2. If the two are not the same model, **MATCH SIGNALS** opens, with a line for each axis and button that is in use.
3. Press **Move it** and move the axis, or **Press it** and press the button. Or pick it from the list. **Esc** stops.

![MATCH SIGNALS with one axis still to match](images/sv-match-signals.png)

The question mark on the node's title says what is going on:

| It says | Meaning |
|---|---|
| **unplugged** | The device was here before. Plug it in, and everything goes on. |
| **missing** | The Vizlet was made with a device that this computer never had. Pick yours. |
| **2 to match** | Two axes or buttons still need a place on the new device. |

---

## The same model twice

Two identical sticks are told apart by their serial number. If yours have none, StarVizion may ask which one is
which: move one, watch the small bars, and answer **Yes** or **No**.

---

## Linux: a controller that does not show up

Linux does not take every device for a joystick, such as some handbrakes, pedals and button boxes. When StarVizion
sees one like that, its name is under the icons in **Input sources**, with a command:

1. Press **Copy**.
2. Paste the command in a terminal and run it. It asks for your password. You do this once.
3. The device appears at once, without a restart.

![The command for a controller that Linux hides](images/sv-linux-hidden-controller.png)

StarVizion never runs the command itself. The command gives you access to that one model only.

---

## Not there yet

Keyboard and mouse are not input sources in this version.
