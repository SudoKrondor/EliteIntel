# StarVizion: Formulas

You can build a lot without a single formula. When you want more, every line of a Synapse has an **ƒ** that opens one.
The language is called **StarCalc**, and it reads like the formulas of a spreadsheet.

![A formula open on a Synapse's line](images/sv-formula.png)

---

## Start with what is there

Take a shape that is 300 pixels wide. Switch on **In Synapse** beside its **Width**, drop your throttle on that line in
the Synapse, and press **ƒ**. StarVizion has written the formula for you:

```text
(Axis1 + 1) / 2 * 300
```

**`Axis1` is only an example.** Every controller calls its axes `Axis1`, `Axis2` and so on, and its buttons `Button1`,
`Button2`. To find yours, move it and watch which bar moves on the device node.

An axis runs from −1 to 1. Plus 1, and halved, it runs from 0 to 1. Times 300, it runs from 0 to 300 pixels. Change the
300, and see what happens.

Delete the whole formula to get the first one back. While a formula has a mistake, **ƒ** is red, a message says what is
wrong, and the drawing stays as it was.

## Size or position?

The formula above is for a **size**. On **Left/right** and **Up/down** it does not work: a tiny movement throws the drawing out
of the window. There, in **Fit**, 1 is already the edge of the window, 0 is the middle and −1 is the other edge, just like the axis.

| On Left/right or Up/down, in Fit | Write |
|---|---|
| From edge to edge | `Axis1` |
| Almost to the edges | `Axis1 * 0.8` |
| From the middle to one edge | `(Axis1 + 1) / 2` |
| The other way round | `-Axis1` |

In **Pixels**, 1 is one pixel from the middle, so there you do multiply: `Axis1 * 100`.

---

## Recipes

| You want | Write |
|---|---|
| A bar as high as the window | `(Axis1 + 1) / 2 * VizletHeight` |
| A slow, heavy needle | `smooth(Axis3, 3) * 90` |
| To ignore a stick that is not quite centred | `deadzone(Axis1, 0.05)` |
| To keep turning while the stick is held | `spin(Axis3, 180)` |
| To turn all the time | `time * 90` |
| To swell and shrink | `20 + sin(time * 3) * 5` |
| Green at rest, red at full | `lerp(#00FF00, #FF0000, (Axis1 + 1) / 2)` |
| Red while a button is pressed | `Button1 ? #FF0000 : #FFFFFF` |
| The throttle in per cent, as text | `format((Axis1 + 1) * 50, 0) + "%"` |
| Two texts together | `YouTubeChatAuthor + ": " + YouTubeChatMessage` |
| How far the stick is from the middle | `length(Axis1, Axis2)` |

Use the names on your own pieces. If you [name an axis yourself](StarVizion-Controllers), your formulas change with it.

---

## The rules

- **Capitals count.** `Axis1` and `axis1` are two different names.
- **`a ? b : c`** means: if `a` is on, then `b`, or else `c`.
- **Text** is in double quotes. Join texts with `+`. `\n` starts a new line.
- **A number in a text** needs `format(number, decimals)`.
- **Colours** are `#RRGGBB`, or `#RRGGBBAA`, where `00` at the end is invisible and `FF` is solid.
- **Decimals** take a point, in every language: `0.5`, not `0,5`. A comma separates the values of a function.
- **Signs:** `+ - * / %` and `^` for powers. `== != < <= > >=` compare. `&&` is and, `||` is or, `!` is not.
- **The names of choices** are written without quotes: `OutlineStyle = Button1 ? Dashed : Solid`.

---

## What you can read

| Name | What it is |
|---|---|
| The name on a piece | An axis (−1 to 1), a button (on or off), or an item of a plugin |
| `VizletWidth`, `VizletHeight` | The size of the window in pixels |
| `SynapseWidth`, `SynapseHeight`, `SynapseX`, `SynapseY` | The part of the window the Synapse draws in |
| `time`, `deltaTime` | Seconds since the Vizlet started, and since the last picture |
| `engram.Width`, `kinesis.Rotation`, `glia.Opacity` | What is set on the node itself |
| `pi`, `e` | The two constants |

The list beside the formula in the editors has all of them. Drag one into the formula, or double-click it.

**Variables:** under **STARCALC** in the Synapse editor, a line with a new name, such as `Speed = (Axis1 + 1) / 2`,
gives a calculation a name. Every line of that Synapse can use it.

---

## All functions

| Function | What it gives |
|---|---|
| `abs(x)`, `sign(x)` | Without its minus sign; −1, 0 or 1 |
| `round(x)`, `floor(x)`, `ceiling(x)` | Rounded, rounded down, rounded up |
| `min(a, b)`, `max(a, b)` | The smallest, the largest. Takes more than two as well. |
| `clamp(value, min, max)` | Never below or above these |
| `map(value, from min, from max, to min, to max)` | From one range to another: `map(Axis1, -1, 1, 0, 300)` |
| `lerp(a, b, how far)` | Between two numbers or two colours. 0 is the first, 1 the second. |
| `smooth(value, speed)` | Follows slowly. 0 is at once, 10 is very slow. |
| `deadzone(value, size)` | 0 near the middle. Full stick stays full. |
| `spin(value, speed)` | An angle that goes on turning, this many degrees a second |
| `rising(on/off)` | On for just the moment something is switched on |
| `format(number, decimals)` | A number as text |
| `rgba(red, green, blue, alpha)` | A colour from four numbers from 0 to 1 |
| `dark(colour, amount)` | A darker shade. 1 is black. |
| `length(x, y)` | The distance from the middle |
| `sin`, `cos`, `tan`, `atan2(y, x)` | In radians. `rad()` and `deg()` turn degrees into radians and back. |
| `sqrt`, `exp`, `ln`, `log10` | Square root, and the powers and logarithms |
| `pick(which, first, second)` | The one at that place, counting from 1 |
| `spread(which, how many, distance)` | Even spaces, for [copies](StarVizion-Synapses#copies) |
| `walkx(how far, x1, y1, x2, y2)`, `walky(…)` | A place on the way along these points |

---

## A shape from a formula

The shape **Custom formula** draws what you calculate. `t` runs from 0 to 1 along the outline, and `x` and `y` say
where it is. This is a flower:

```text
Size = 60
r = Size * (1 + 0.3 * sin(t * 5 * 2 * pi))
x = cos(t * 2 * pi) * r
y = sin(t * 2 * pi) * r
```

![A flower drawn by a Custom formula](images/sv-custom-formula.png)

The formula of a shape cannot read your controller or the time. To make the shape move, put it on a Synapse.
