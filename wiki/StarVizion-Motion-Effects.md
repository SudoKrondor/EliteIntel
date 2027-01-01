# StarVizion: Motion and Effects

Two nodes make a drawing come alive. A **Kinesis** says where it is and how it moves. A **Glia** makes it glow, blur
and fade. Press **+ Kinesis** or **+ Glia**, and drop it on a [Synapse](StarVizion-Synapses). One of them can serve
several Synapses.

**0 means off.** Every effect starts at 0 and works as soon as you give it a number.

---

## Kinesis: place and motion

![A Kinesis's node](images/sv-kinesis-node.png)

### Place

| Setting | What it does |
|---|---|
| **Position X**, **Position Y** | Where the drawing is. In **Fit**, 100% is the edge of the window. |
| **Rotation** | Turns it clockwise, in degrees. |
| **Scale X**, **Scale Y** | How large it is. Below 0 it is mirrored. |
| **Pivot X**, **Pivot Y** | The point it is placed by, turns around and grows from. |

**The pivot is worth knowing.** A bar that should grow upwards needs its pivot at its bottom edge, and a needle needs
it at its foot. Left in the middle, a bar grows both ways and a needle spins like a propeller.

### Transitions

They play when a drawing or a text comes, such as the next Super Chat.

| Setting | What it does |
|---|---|
| **Typewriter** | Types a text, this many letters a second. |
| **Fade in** | Seconds it takes to appear. |
| **Slide in**, **Slide from** | Seconds it takes to come in, and from which side. |
| **Leave same way** | It goes out as it came in. |

### Animations

They go on all the time.

| Setting | What it does |
|---|---|
| **Wave**, **Wave speed** | Bobs up and down. In a text, each letter does. |
| **Shake** | Jumps about. |
| **Scroll long** | A line too long for the window runs past, like a news ticker. |

---

## Glia: glow, blur and colour

![A Glia's node, and what it does to a shape](images/sv-glia-node.png)

| Group | What it does |
|---|---|
| **Opacity and blending** | How see-through it is, and how it mixes with what is behind it in the same Vizlet: **Normal**, **Add**, **Screen** or **Multiply**. |
| **Outer glow** | Light around it. |
| **Inner glow** | Light inside its edge. |
| **Drop shadow** | A shadow behind it. |
| **Blur** | Makes it soft. |
| **Gradient** | Runs from one colour to another, in a line or from the middle. |
| **Edge fade** | Fades it out towards its edges. |
| **Colour tint** | Colours everything over. |
| **Pulse and flicker** | Makes the light swell, or flicker like a broken lamp. |

On the **Gradient** bar, click to add a colour, drag one to move it, and drag it down off the bar to remove it.

> **Flicker and photosensitive epilepsy.** Fast flicker can cause seizures in some people, among your viewers too. Keep
> it slow and small, or leave it off.

---

## Let your controller drive it

Everything here can follow an axis or a button. Switch on **In Synapse** beside the setting, and the Synapse gets a
line for it. Drop your throttle on **Outer glow**, and the further you push it, the brighter it shines.
