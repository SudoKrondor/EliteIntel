# StarVizion: Build Your First Vizlet

In ten minutes you build a dot that follows your stick and lights up when you press the trigger. On the way you meet
every kind of part that StarVizion has.

![Building the whole Vizlet in the editor, from an empty window to a dot on a radar grid](images/sv-tutorial-build.png "player")

The whole build, from an empty window to a finished Vizlet, takes 80 seconds here. There is no sound. Open it full screen to
read the labels; every step is explained below.

---

## How it fits together

You build by connecting **nodes**, from left to right:

| Node | In one sentence |
|---|---|
| **Device** or **Plugin** | Where live data comes from: your stick, or your stream. |
| **Engram** | *What* is drawn: a shape, a text or a sound. |
| **Synapse** | Connects the two: *what changes* when the data changes. |
| **Kinesis** | *Where* it is, and how it moves. |
| **Glia** | How it *glows*, blurs and fades. |
| **Vizlet** | The window it all ends up in. |

Every connection is a puzzle piece. Pieces that fit have the same shape, and if something cannot go where you drop it,
a line above the graph says why. You cannot break anything: **Ctrl+Z** takes every step back.

---

## 1. Make the window

Open **EDITOR** and press **+ New Vizlet**. An empty window with an outline opens at the top right of your monitor. In
the graph there is one node, the Vizlet.

## 2. Make a dot

Press **+ Engram**. An orange circle appears in the graph, with its name open for typing. Type `Dot` and press
**Enter**.

## 3. Make the Synapse

1. Press **+ Synapse**, type `Follow Stick` and press **Enter**.
2. Drag the **Dot** piece, at the top right of the Engram, onto **drop here to attach** on the Synapse.
3. Drag the Synapse's own piece onto **drop an Engram or Synapse here** on the Vizlet node.

The dot is now in the middle of your window.

![The Dot attached to the Synapse, and the Synapse on the Vizlet](images/sv-tutorial-dot.png)

## 4. Bring in your stick

1. On the left, under **DEVICES**, find your stick and drag its icon onto the graph.
2. Move the stick sideways and watch the bars under **AXES**. The one that moves is the one you want.
3. Drag that axis onto **drop here to attach** on the Synapse. It gets a line of its own that says **Left/right**.
4. Do the same with the axis for forwards and backwards. It becomes **Up/down**.

Move the stick. The dot follows it to the edges of the window.

- **It goes the wrong way?** Press the small round button beside **Left/right** or **Up/down**.
- **It is the wrong direction altogether?** Open the list on that line and pick another one.

You did not add a **Kinesis**, and yet there is one now. StarVizion added it, because moving is what a Kinesis does.

![Two axes of a stick on the Synapse, and the dot off centre](images/sv-tutorial-axes.png)

## 5. Light it up with the trigger

1. Press your trigger and watch the lamps under **BUTTONS**. Open the other groups of eight if you do not see it.
2. Drag that button onto the Synapse. It goes onto **WHEN PRESSED**.
3. **Fill in** is on already: the dot is an outline now, and fills when you press. Click **Light up** and **Grow**
   as well.

The two small pictures show the dot **Released** and **Pressed**. Press the trigger and watch it in the window.

![WHEN PRESSED with Fill in, Light up and Grow on](images/sv-tutorial-when-pressed.png)

## 6. Put rings behind it

1. Press **+ Engram** again and type `Rings`.
2. On the node, under **WHAT IT DRAWS**, open the shape and pick **Radar**.
3. Drag its piece straight onto the Vizlet node. What does not move needs no Synapse.

The list on the Vizlet node is the order of the layers: **the top line is in front**. Drag a line up or down to
change it.

![The Rings Engram, connected straight to the Vizlet node below Follow Stick](images/sv-tutorial-finished.png)

## 7. Finish

1. Double-click the tab and give the Vizlet a name.
2. Drag its window where it belongs.
3. Switch off **Show outline** on the Vizlet node, and switch on **Click-through** if it goes over a game.

---

## Ideas to go on with

- Drop a third axis, such as your rudder, on the Synapse: it turns the drawing.
- Press **+ Glia**, drop it on the Synapse and try **Outer glow**.
- Drag the piece beside **BUTTONS** onto a new Synapse that has a circle on it. You get a light for every button, which
  you can [arrange in a ring or a grid](StarVizion-Synapses#many-buttons-at-once).
- Open a [template](StarVizion-Library#the-templates) and look at how it is made.
