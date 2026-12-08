# Image prompts for the V2.0 site

Paste one prompt per chat. Ask for **no text in the image**: the site puts the words on top in
HTML, so they stay translatable, sharp and indexable. Ask for PNG.

**Sizes:** ChatGPT picks its own size (usually 1536×1024 landscape or 1024×1024 square), so the
prompts ask for a shape, not pixels, and keep the subject inside a safe middle band. We crop and
scale afterwards. **Black backgrounds are fine:** a cyan-on-black picture placed with
`mix-blend-mode: screen` drops its black and floats on the page like a hologram, so we never need
ChatGPT to get transparency right.

**3 a day, so in this order:** #1 social card, #2 VEGA emblem, #3 Linux art. The rest can wait;
the page already works without them.

Shared style line (already in every prompt below):
> Style: the "Sudo Krondor" holographic look. Pure black background (#020509), electric cyan
> (#00E5FF) glowing lines, pale ice-blue highlights (#B8F6FF), deep navy haze (#06233F). Thin
> wireframe and HUD-ring geometry, soft bloom, faint dust motes. Clean and sparse, not busy.
> No text, no letters, no numbers, no logos, no watermarks.

---

## 1. Social preview card (replaces images/site-preview.png) — landscape, cropped to 1200 × 630

What Discord, Reddit, Matrix and Google show when someone shares a link. The most important one.

```
A wide landscape image. Keep everything important inside the middle 60% of the height: the top
and bottom will be cropped off. On the right third: a holographic AI presence made of light, a glowing
sphere of concentric cyan rings, some rings broken into arcs at different tilts, with a soft
horizontal audio waveform passing through its centre like a voice. Beneath it, a holographic grid
floor in perspective running to a horizon, with a faint glowing ring on the floor under the sphere.
Left two-thirds: mostly empty black space with a very faint grid and drifting dust, so a title can
be placed over it. Far in the background, the subtle silhouette of a starship cockpit canopy frame,
barely visible. Style: pure black background (#020509), electric cyan (#00E5FF) glowing lines,
ice-blue highlights (#B8F6FF), deep navy haze (#06233F), thin wireframe and HUD-ring geometry, soft
bloom, cinematic, clean and sparse. No text, no letters, no numbers, no logos, no watermarks.
```

## 2. VEGA's emblem (hero accent, favicon source, app-card art) — square

```
A square emblem on a pure black background (#000000), with a wide black margin all round: a holographic AI core seen face-on.
A small bright cyan sphere at the centre, surrounded by three concentric rings of thin glowing
cyan lines; the inner ring is solid, the middle ring is broken into five arcs, the outer ring is a
dashed tick-mark scale like a gauge. A thin horizontal voice waveform crosses the centre. Symmetric,
iconic, readable when shrunk to 32 pixels. Colours: electric cyan (#00E5FF), ice-blue (#B8F6FF)
highlights, soft glow. Flat-on, no perspective. No text, no letters, no logos.
```

## 3. Linux section art — landscape

```
A wide landscape holographic scene: a small home server tower and a desktop PC on a dark desk, both
drawn as glowing cyan wireframes, connected by a single glowing data line that pulses between them.
Above the server floats a faint holographic chip with a neural-network pattern. On the server's
side panel, a small glowing green (#39FF88) status light. Left half of the image is empty dark space
for text. Style: pure black background (#020509), electric cyan (#00E5FF) wireframe lines, accents
of green (#39FF88), deep navy haze, thin lines, soft bloom, clean and sparse. No text, no letters,
no logos, no penguin, no brand marks.
```

(No Tux on purpose: the green tint and the terminal next to it say Linux already, and a
generated Tux tends to come out wrong.)

## 4. LLM Lab banner — landscape, cropped to a 4:1 strip

```
A wide landscape image whose subject sits entirely in a thin horizontal band across the middle
(the top and bottom thirds will be cropped off): a holographic graphics card in exploded view, drawn in thin glowing
violet (#9D7BFF) and cyan (#00E5FF) wireframe lines, floating above a perspective grid floor. Its
cooling fins and memory chips separate slightly in layers. Thin streams of light flow from the card
into a small glowing neural-network cluster on the right. Mostly black background (#020509) with
deep navy haze. Thin lines, soft bloom, clean and sparse, centred subject with empty space on both
sides. No text, no letters, no numbers, no brand names, no logos.
```

## 5. "The fleet" — the three apps together — landscape

```
A wide landscape holographic still life seen at a slight angle: a desktop monitor, a phone standing in
a small stand beside it, and a flight stick (HOTAS joystick), all drawn as glowing cyan (#00E5FF)
wireframes on a dark desk. The monitor and phone screens are blank glowing panels with faint
abstract HUD shapes, no readable content. A thin arc of light links the phone, the monitor and the
joystick, as if they share one signal. One small accent of warm orange (#FF8100) light on the
monitor's frame. Pure black background (#020509), deep navy haze, thin lines, soft bloom, cinematic,
clean and sparse. No text, no letters, no logos.
```

## 6. Community / Matrix art — landscape

```
A wide landscape holographic scene: several small glowing cyan (#00E5FF) wireframe starships flying in a
loose formation across a dark starfield, connected to each other by thin dashed lines of light,
like a network of comms links. One ship in the middle glows slightly brighter. Pure black
background (#020509), deep navy nebula haze (#06233F), ice-blue (#B8F6FF) highlights, thin lines,
soft bloom, clean and sparse, lots of empty space. No text, no letters, no logos, no ships from any
existing game.
```

---

## After generating

- Convert to **WebP** (about a quarter of the PNG size): `cwebp -q 82 in.png -o out.webp`.
  Keep the PNG only for the social card: not every chat app reads WebP previews.
- The emblem (#2) becomes `favicon.ico` (16/32/48) and `apple-touch-icon.png` (180).
