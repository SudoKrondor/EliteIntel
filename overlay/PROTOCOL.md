# Overlay wire protocol (v1)

The EliteIntel app spawns the overlay binary as a child process and writes commands to its **stdin
**, one per line. The overlay writes back on **stdout
** only the few things the app cannot derive for itself (see [Reverse channel](#reverse-channel)); everything else it has to say goes to stderr as diagnostics.

Why stdin rather than a socket: no port to pick, nothing listening that a web page or another process can reach, and the overlay's lifetime is tied to the app's by the OS. The app is the only producer and the overlay the only consumer, so a discovery mechanism would be pure overhead.

Lines are **tab-separated**,
`\n`-terminated, UTF-8. Both ends ship from this repo in the same release, so the format is deliberately trivial to parse in C rather than self-describing. The
`V` handshake guards against a stale binary left behind by an older install.

## Commands

```
V <version>
```

Protocol version. Sent once, first. The overlay exits non-zero if it does not recognise the version, so the app can detect a stale binary.

```
CFG <key>=<value> [<key>=<value> ...]
```

Configuration. Any subset, any order, at any time.

| key     | meaning                                    |
|---------|--------------------------------------------|
| `alpha` | background alpha, `0.0`-`1.0`. Text is unaffected. |
| `scale` | font scale, `1.0` is calibrated for 1440p |
| `move`  | move the desktop card to a section of the monitor it is on now: `nw`, `n`, `ne`, `w`, `e`, `sw`, `s`, `se` (`c` is accepted too). With `x`,`y` it is the anchor point the commander last left in that section, used only if it lies on that monitor. See [Placement on the desktop](#placement-on-the-desktop) |
| `restore` | put the desktop card back where it was last left, at startup: a section plus its anchor point in `x`,`y` |
| `x`,`y` | with `move` or `restore`, an anchor point in screen pixels. On their own, a window top-left corner stored before sections existed: placed as given, then classified and reported, which converts it |
| `width` | window width in pixels; height follows content |
| `vrpos` | where the card hangs in the headset: `top`, `top_right`, `right`, `bottom_right`, `bottom`, `bottom_left`, `left`, `top_left`. Ignored by the desktop shells; an unknown name leaves the card where it is |
| `hidden` | `1` takes the overlay off screen, `0` puts it back. See [Hiding](#hiding) |
| `col_<role>` | text colour for one role, as `RRGGBB` — no `#`, no alpha. Roles: `primary`, `success`, `warning`, `danger`, `disabled`, `user`, `ai`, `radio`. An unknown role, or a value that is not six hex digits, leaves that colour as it was |

The colours are the commander's, set in the overlay settings dialog, and the app sends **all eight every time
** — there is no "back to default" verb, so a reset is an ordinary palette line carrying the shipped colours. Sending them one line at a time would work equally well; one line is used because a CFG line is read as at most 16 tab-separated fields and eight colours plus the verb is nine.

The card's
**background** is not in that list. Its colour is fixed in the binary and `alpha` is the control over it, so a card cannot be made opaque and bright enough to hide the cockpit behind it.

An overlay built before colours existed ignores every `col_` key, exactly as it ignores any other key it does not know, and draws the palette it was compiled with. That is why adding them did not bump the protocol version.

### Hiding

`CFG hidden=1` is the app's auto-hide (Commander → Global Ship Settings): the galaxy or system map is open, station services are up, or another window than the game has the focus — each the commander's own setting, all off by default. The process keeps running and keeps applying every line, so the card and the conversation are current the moment `hidden=0` brings it back. The desktop shells unmap (X11) or hide (Win32) the window, and a drag the hide cuts short is settled and reported as if it had been let go. The VR shell hides its SteamVR overlay and submits no frames while hidden, so its stall recovery never mistakes our own hide for a dead overlay.

**Capture mode ignores it**: that window is a texture another tool has pinned, and a window that vanishes from under the tool may not be found again when it returns.

The app sends it only on a change, and a fresh process starts shown, so a restart while hidden is told again on the next check. An overlay built before it ignores the key and stays visible, which is why it did not bump the protocol version.

```
OBJ <title> <subtitle>
ROW <label> <value> <state> [<track>]
BAR <label> <current> <max> <state>
END
```

Replaces the objective card atomically. `OBJ` opens it, `ROW`/`BAR` add lines in order,
`END` commits and triggers a resize+repaint. An empty `subtitle` is allowed. `state` is one of `normal`, `good`, `warn`,
`critical`, `blue`, `white` and drives the value colour only, never the layout. `blue` and `white` are fixed colours, not palette roles; an overlay built before them draws those as `normal`.

`track` is optional: a comma-separated list of states, e.g. `good,good,critical`, drawn as dots on a line between the label and the value, nearest stop on the left, each dot in its own state's colour. The route card uses it for the next stars ahead — green where the star can be scooped, red where it cannot, blue for a neutron star, white for a white dwarf. At most 7 stops (`MAX_TRACK`), laid out on a fixed pitch of 7 slots, so a route running out draws a shorter line rather than spreading its last dots across the card; extras are dropped.

It is a trailing field on `ROW` rather than a verb of its own so that an overlay built before tracks existed, which reads a `ROW`'s first four fields and ignores the rest, still draws the plain label/value row instead of losing it. That is why it did not bump the protocol version.

```
CLR
```

Clears the objective card. The window shrinks to just the conversation.

```
SAY <speaker> <kind> <text>
```

Appends a conversation line. `kind` says who is speaking and selects the colour: `0` commander (green), `1` ship AI (blue), `2` radio traffic — station control, carriers, other commanders (violet). An unrecognised value is drawn as the AI, so a newer app never loses a line on an older overlay.

Since V2.0 the app sends only `0` and `1`: radio traffic is no longer shown on the HUD, and the app no longer sends `col_radio` either. The overlay still draws a `2` line, and still takes `col_radio`, so a hand-driven feed (`test-feed.sh`) keeps working.

`kind` extends the `0`/`1` flag it replaced instead of redefining it, which is why adding radio did not bump the protocol version: an overlay built before `2` existed reads it as a non-zero "is AI" and colours the line exactly as it used to.

The overlay owns the typewriter animation - the app sends whole lines and never streams characters, so the animation never depends on pipe timing.

```
QUIT
```

Exits cleanly.

## Command line

```
elite-intel-overlay [--vr[=on|auto|off]] [--capture] [--managed]
```

| flag         | meaning                                                                     |
|--------------|-----------------------------------------------------------------------------|
| *(none)*     | Desktop overlay. Identical to every version before VR support existed.      |
| `--capture`  | Desktop shell drawn for a **VR capture tool** to pin — flat, opaque, and in a window Desktop+ / OVR Toolkit / Virtual Desktop will actually list. Never touches SteamVR, so it overrides `--vr`. See below. |
| `--vr=off`   | Same as passing nothing. SteamVR is never even probed.                      |
| `--vr=auto`  | SteamVR overlay **only when a headset is actually connected**, desktop otherwise. |
| `--vr=on`    | SteamVR overlay whenever the runtime is installed, headset awake or not. `--vr` is a synonym. |
| `--vr=only`  | SteamVR overlay or **nothing** — never a window. Waits and retries for SteamVR for as long as the app is running; exits `3` only when SteamVR is not installed at all. |
| `--managed`  | X11 only: let the window manager manage the window, for debugging.          |

Unknown flags are ignored, for the same reason unknown commands are.

**Every VR failure falls back to the desktop overlay except `--vr=only`
** — no runtime, no headset, a SteamVR that will not start. A commander who asks for VR and cannot have it still gets an overlay, and the reason arrives on the reverse channel.

`--vr=only` is the exception because of the "both at once" setting, where the app runs **two children
**: a desktop overlay and a VR one, fed identical lines. If the VR child fell back there, its window would land exactly on top of the desktop child's — the commander would drag one and watch the other stay put. So it exits instead, and the desktop child is the whole overlay.

## Capture mode

`--capture` is for commanders who would rather let a purpose-built tool put the HUD in their headset than have this binary talk to SteamVR. It draws the ordinary desktop card, with three differences, each of which exists because something else is going to be looking at the window:

| | desktop | `--capture` |
|---|---|---|
| lean | sheared by position on screen | flat — the shear reads as depth only in the plane of a monitor |
| background | `CFG alpha` | opaque — a capture tool composites transparency against black, or against the desktop behind the window |
| window | tool window, always-on-top, `override_redirect` on X11 | a normal, listed window titled `EliteIntel HUD (VR capture)` |

That last row is the reason this is a mode and not advice. Capture pickers enumerate ordinary top-level windows; the desktop overlay is deliberately not one, so it never appears in the list and cannot be pinned at all.

Placement, curvature and opacity in the headset belong to the capture tool in this mode — `CFG vrpos=` is ignored, because there is no SteamVR overlay to place.

## Placement on the desktop

The card's monitor is cut into a 3x3 grid named for the compass: `nw n ne / w c e / sw s se`. **The monitor is always
the one the card is on
now.** The overlay never stores or names monitors: a card dragged onto a second screen is measured against that screen from then on.

The card is pinned to its section by an
**anchor**, the corner or edge midpoint facing the screen edge: `ne` holds the card's top-right corner, `s` its bottom-centre, `w` its left-middle, `c` its centre. When the card changes size - a row arrives, the lean makes it taller, the width changes - it grows away from that edge, so a card low on the screen grows upward instead of off the bottom. If the card is too big for the room around its anchor it is pushed back onto the monitor without moving the anchor, so it returns to the exact spot when it shrinks.

A drag ends by classifying the card's centre into a cell and reporting `PLACE`. The app keeps one point per section and sends it back with the next `move` to that section. A `move` whose point is on a different monitor, or that has no point, goes to the section's default spot on the card's monitor: its corner or edge midpoint, inset by 4% of the monitor's height.

A card with no history opens at the top centre of the primary monitor.

Requests resolve in the next layout pass, once the card's size is known. A `restore` and a `move` that arrive together resolve in that order, so "move the overlay" while it is closed is judged against the monitor the card was last on, not the one the fresh window opened on.

## Placement in VR

There is no window to drag in a headset, so the card is placed in two parts.

`CFG vrpos=` chooses a
**direction** — one of eight points around the centre of the forward view, 30° to either side and 18° above or below, always 1.5 m out and turned to face the commander. It applies live, so a commander wearing the headset sees each choice land.

Which way is **ahead** is not the app's to set: the overlay's transform is expressed in SteamVR's
*seated* universe, so "Reset Seated Position" — and the game's own view recentre, which goes through the same call — is what places the card, exactly as it places the cockpit. That is the one control reachable with a headset on, and it means there is no VR pose for the app to store: the seated origin is SteamVR's to remember.

The card is
**not** parented to the HMD. A panel welded to the gaze cannot be glanced at or looked away from, and every earlier version that followed the head was reported as unreadable.

## Reverse channel

Lines the overlay writes to **stdout
**, same tab-separated format. The app ignores anything it does not recognise, so an older binary that reports less and a newer one that reports more both work.

```
PLACE <section> <x> <y>
```

Which section the desktop card is pinned to and where its anchor point is, in screen pixels. Sent when a drag ends, and after a `move` or a bare `x`,`y` has been applied. Not sent after a `restore`, which the app already knows. Never sent in VR mode, where there is no window to place.

```
MODE <desktop|vr|waiting|none> [<reason>]
```

Which shell actually came up, and why it is not what the app asked for, so a settings UI can explain itself instead of silently showing the wrong thing.

| value | meaning |
|---|---|
| `desktop` | A window. With a `reason` when VR was asked for and could not be had. |
| `vr` | Drawing in the headset. Sent on every attach, so a re-attach after SteamVR restarts is visible. Also sent **with** a `reason` when the compositor starts refusing frames, and again without one when it starts taking them - an attached overlay that cannot get a frame through looks identical to a frozen app from the outside, and this is the only thing that tells the two apart. |
| `waiting` | `--vr=only` could not attach and is retrying — e.g. `SteamVR is not running`. A later `vr` line follows if it succeeds. |
| `none` | A `--vr=only` child giving up on its way out. |

Reasons are plain text meant for a commander: `no headset detected`, `SteamVR runtime not installed`,
`SteamVR is not running`, `SteamVR closed`, `SteamVR would not start an overlay`. A refused frame reports SteamVR's own error name (`VROverlayError_...`) instead, since that one is for us, not for them.

## Drawing in VR

The card is one texture, uploaded whole, plus a
**crop** (`SetOverlayTextureBounds`) that trims the unused tail off the bottom. The texture height is rounded up to a 128px step so an ordinary change - a reply one row taller, a mining row appearing - reuses the texture the compositor already has and only moves the crop.

Two rules keep that pair honest, and both exist because breaking either one strands the card on a stale frame while the app goes on talking to it:

- **Texture first, crop
  second.** The crop only means anything as a description of the texture it is cropping. Sent the other way round, the compositor holds a new crop against the old texture, and a new texture can arrive with its crop reset under it.
- **Upload, then
  re-assert.** Every write is checked, a refused frame is retried rather than dropped, and the whole card is re-sent every two seconds regardless. Everything else here is edge-triggered; this is the level trigger underneath it, so a single lost write costs a frame rather than the rest of the session.

Frames are paced with `WaitFrameSync`, not with the typewriter. Free-running, the shell hands over forty full textures a second with no idea whether the compositor has finished with the last one; waiting for the frame lands each upload in exactly one compositor frame, and lands the texture and its crop in the
*same* one.

The two-second re-assert is measured from the last
**re-assert**, never from the last frame drawn. Measured from the last frame it would reset on every typed character, so it would fire only while the HUD was idle and never during the conversation it exists to protect.

## Holding an overlay handle

An OpenVR overlay is not just a texture sink. The runtime queues events against the handle - shown, hidden, focus, dashboard, mouse, standby - and it does so whether or not anyone reads them.
**`PollNextOverlayEvent` must be drained to empty every
pass.** An overlay whose events are never collected falls progressively further behind and then stops updating, and closing and reopening the HUD empties the queue and buys another while, which is exactly the shape it gets reported in. Taking the headset off to use the desktop fills that queue fastest.

This is a
*different* queue from the `IVRSystem` one that carries `VREvent_Quit`. Draining either does nothing for the other, so both are drained.

Two more level triggers sit on top of it, for the same reason as the crop:

- `ShowOverlay` is a one-shot declaration of intent. If the overlay's own events say it went hidden, the intent is stated again on the next re-assert - and only then, so this never argues with a hide the runtime means to keep.
- If the compositor refuses frames without a break for five seconds, the overlay is destroyed and rebuilt. That is the automated form of the workaround commanders find for themselves, and the threshold is long enough that a hiccup or a waking headset never spends one.

## Notes

- Tabs inside `text`/`title`/
  `value` must be replaced with spaces by the producer; the overlay splits on tabs and does not unescape.
- Unknown commands are ignored, so the app may send newer verbs to an older binary without breaking it.
- A line must stay under
  `MAX_LINE` (8192 bytes). The producer bounds spoken text well below that, since the renderer keeps only
  `MAX_TEXT` (1024 bytes)
  per line anyway. A longer line is **dropped whole
  ** and parsing resumes at the next newline: reaching that limit means the producer has a bug, and losing one line beats either exiting or feeding the parser the tail of a command.
