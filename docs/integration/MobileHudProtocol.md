# Mobile HUD Protocol

**Status:** V2.0. The desktop side was built 2026-12-06 (`elite.intel.mobilehud`). Protocol version 1 is frozen
when the Android client ships, so until then anything here may still change. What the feature is for, and how the Android app looks and behaves, is in
[../MOBILE_HUD.md](../MOBILE_HUD.md).

This is how a phone or tablet receives what Elite Intel's HUD overlay shows: the cards, the colours, and the
conversation lines. We build the Android client. This document is also the **API for anyone who wants to build
another client**, for example for iOS. A client written from this document alone should work. We do not build an
iOS client ourselves: what differs on Apple's platforms, and the ground rules for someone else's app, are in
[MobileHudIosClient.md](MobileHudIosClient.md).

**It is a display, plus VEGA's ears.** A client receives and draws. The only things it may change are the two
inputs to VEGA the user has a button for on the desktop: the Sleep/Wake gate (hands-free mode) and the
push-to-talk gate (push-to-talk mode), see [`hud.voice`](#hudvoice). No message a client may send reaches the game,
presses a key or runs a command: the user still has to speak, at the PC's microphone, for anything to happen.
The server ignores everything a client sends except the messages listed in [Client messages](#client-messages), and
closes the connection on anything it does not understand.

These two were added on 2026-12-09, after the Android client's first closed test, without a version change: a
client that does not know `hud.voice` ignores it, and a client only sends `hud.sleep` or `hud.ptt` once a server has
sent `hud.voice`, so neither end can surprise an older other end.

---

## Transport

- **WebSocket over TLS** (`wss://`), on port **7498**, on the PC's LAN addresses.
- The server listens **only while the user has turned it on** ("Show the HUD on my phone", in the overlay settings
  dialog) **and Elite Intel's services are running**. Otherwise nothing listens, and a connection is refused.
  Stopping the services closes every connection with `1001` (going away), not `4005`: to the client it is a lost
  link, and its retries then find nothing listening - Elite Intel not running.
- This is a different socket from the partner integration socket on `ws://127.0.0.1:7497`
  ([README.md](README.md)). That one stays on loopback and is not reachable from a phone.
- Every message is one JSON object, UTF-8, in one text frame, with `"version": 1` and a `type`.
- A client must send `hud.pair` or `hud.hello` within **10 seconds** of connecting, or it is closed with `4004`.
- The server also sends WebSocket ping frames, and drops a connection that has not answered one for 30 seconds: a
  phone that left Wi-Fi range without closing. Every WebSocket library answers those by itself.

### The certificate

The server's certificate is self-signed, with an EC P-256 key, valid for 30 years so it never expires under a paired
phone. Its name means nothing. It is made once, when the user first turns the feature on, and kept. A
client trusts **exactly that certificate**, identified by the SHA-256 fingerprint it got from the QR code, and
nothing else: no system trust store, no hostname check. A connection whose certificate has a different fingerprint
is refused by the client, which tells the user to scan the code again.

---

## Pairing

### The QR code

The **Pair a phone** dialog, opened from the overlay settings dialog, shows a QR code holding one URI:

```
eliteintel-hud://pair?v=1&a=192.168.1.20,10.0.0.5&p=7498&c=K7Q2-9XFM&f=3A:5F:...:C1&n=Battlestation
```

| Field | Meaning |
|---|---|
| `v` | Protocol version the PC speaks |
| `a` | The PC's LAN addresses, comma-separated, in the order to try. A PC can have several (wired, Wi-Fi, VPN). IPv6 addresses are in brackets. Elite Intel sends IPv4 only, but a phone should still read IPv6 |
| `p` | The port |
| `c` | A one-time pairing code, two groups of four from `23456789ABCDEFGHJKMNPQRSTUVWXYZ`. It works once, and only while the dialog showing it stays open |
| `f` | SHA-256 fingerprint of the server's certificate, colon-separated hex |
| `n` | The PC's name, for the client to show the user. URL-encoded |

### The first connection

The client connects to the first address in `a` that answers and sends `hud.pair`:

```json
{"version": 1, "type": "hud.pair", "code": "K7Q2-9XFM", "device": "Pixel 7", "client": "elite-intel-android", "clientVersion": "1.0.0"}
```

`device` is the name the user sees in the list of paired devices, so make it one they recognise. The server answers
`hud.paired` with this device's own token, then continues as for an ordinary connection, starting with
`hud.welcome`:

```json
{"version": 1, "type": "hud.paired", "token": "b64url-32-random-bytes"}
```

Keep the token, the addresses, the port and the fingerprint. The server keeps only a hash of the token. The user
can **forget** a device on the PC, which revokes its token alone.

### Later connections

The client connects and sends `hud.hello` first:

```json
{"version": 1, "type": "hud.hello", "token": "b64url-32-random-bytes", "client": "elite-intel-android", "clientVersion": "1.0.0"}
```

### Diagnostics

`hud.pair` and `hud.hello` may carry a `diagnostics` object: what the client is, and how it got here. The server
keeps the latest per device, with the `client` and `clientVersion` added as `client` and `app`, for the support
bundle (`mobile-hud.txt`), and never acts on it. A hello without it keeps what the device said before, with `client` and
`app` brought up to date, so the bundle always says which program a phone runs. A `client` other than
`elite-intel-android` is marked there as someone else's app. An object over 4096 characters, or a value
that is not an object, is dropped and the message still counts.

```json
{"version": 1, "type": "hud.hello", "token": "b64url-32-random-bytes", "client": "elite-intel-android", "clientVersion": "1.0.0", "diagnostics": {"model": "Google Pixel 7 Pro", "android": "17", "sdk": 37, "tier": "FULL", "shader": true, "screen": "1440x3120 560dpi", "network": ["vpn", "wifi"], "localNetwork": true, "address": "192.168.1.20", "addressIndex": 1, "foundBy": "rediscovered", "failures": {"BLOCKED": 3, "LINK_LOST": 1}, "failingForS": 42}}
```

| Field | Meaning |
|---|---|
| `model` | Maker and model |
| `android`, `sdk` | The OS release and its API level |
| `tier`, `shader` | The effects tier the app draws with, and whether its shader pass built |
| `screen` | Pixels and density |
| `network` | The kinds of network the phone is on now: `wifi`, `ethernet`, `cellular`, `vpn` |
| `localNetwork` | Android 17's local network permission is held (true before Android 17) |
| `address`, `addressIndex` | The address that answered, and its place in the client's list from 0 |
| `foundBy` | Where that list came from: `code` (just scanned), `saved`, or `rediscovered` over mDNS |
| `failures` | Since the last good connection, how many attempts ended for each reason (the client's own names) |
| `failingForS` | For how many seconds they went on |

Nothing in it may name the user: the device's own name travels only in `hud.pair`'s `device`, which the server shows
in its settings dialog and leaves out of the support bundle.

If the PC's address changed, the client may look for it with mDNS before it asks the user to scan again. While it
listens, the server advertises the DNS-SD service type `_eliteintel-hud._tcp`, instance name the PC's name, on its
port, with two TXT records:

| Key | Value |
|---|---|
| `f` | The certificate fingerprint, as in the QR code |
| `v` | The protocol version, as in every message |

It answers on one IPv4 address per /24 subnet, the best one (wired before Wi-Fi), so a PC on the same network twice
answers once. A client takes only a service whose `f` is the fingerprint it pinned, and still checks the certificate
when it connects: the advertisement says where to look, never whom to trust. A server that cannot advertise is still
reachable by the addresses from the QR code.

---

## Server messages

### `hud.welcome`

Sent once, right after a good `hud.hello` or `hud.paired`.

```json
{"version": 1, "type": "hud.welcome", "server": "elite-intel", "serverVersion": "2.0.0000", "language": "DE", "pc": "Battlestation"}
```

`language` is Elite Intel's own language, one of `EN RU UK DE FR ES PT PTBZ IT`. The cards already arrive in that
language. A client should use it for its own words too, so the phone and the PC agree.

The welcome is followed at once by `hud.palette`, `hud.state`, `hud.cards`, and the last few `hud.line`s, so a
client that just connected has a full screen without waiting for anything to change.

### `hud.palette`

The overlay's colours, as `RRGGBB` with no `#`. Sent after the welcome and whenever the user changes them.

```json
{"version": 1, "type": "hud.palette", "colors": {"primary": "FF7100", "success": "4FC56B", "warning": "FFB000", "danger": "D94F4F", "disabled": "6E4A28", "user": "4FC56B", "ai": "72A2B4"}}
```

A role the client does not know can be ignored. A role that is missing keeps its last value, or the default above.

### `hud.state`

What the game is doing, as much as a display needs. Sent after the welcome and whenever it changes.

```json
{"version": 1, "type": "hud.state", "inGame": true}
```

With `inGame` false, the game is not running or is at its main menu. The Android client then shows its standby
screen.

### `hud.voice`

Which voice button the client shows, and how. Sent after `hud.state` in the opening burst, and whenever either value
changes: the user switches push-to-talk on or off in the desktop's settings, or VEGA is put to sleep or woken by
any means (a phone, the AI tab's button, or a spoken "go to sleep").

```json
{"version": 1, "type": "hud.voice", "mode": "handsFree", "asleep": false}
```

- **`mode`** is `handsFree` or `ptt`, and is the desktop's setting: a client never chooses it.
  - `handsFree`: VEGA listens all the time unless asleep. Show a Sleep/Wake button, answered with
    [`hud.sleep`](#client-messages).
  - `ptt`: VEGA hears only while a push-to-talk button is held. Show a push-to-talk button, answered with
    [`hud.ptt`](#client-messages).
  - A mode the client does not know: show no button at all.
- **`asleep`** is whether the Sleep/Wake gate is closed. It means nothing under `ptt`.

A server that never sends `hud.voice` (one older than this message) has no button to offer: show none.

### `hud.cards`

**Every card that has something to show, in rank order, and which one is live.** Sent after the welcome and whenever
any card changes. It always carries the whole set. There are no partial updates, because cards are small.

```json
{
  "version": 1,
  "type": "hud.cards",
  "live": "mission",
  "cards": [
    {
      "id": "mission",
      "title": "MASSACRE",
      "subtitle": "LHS 1234",
      "rows": [
        {"kind": "value", "label": "TARGET", "value": "Pirates", "state": "normal"},
        {"kind": "progress", "label": "KILLS", "current": 18, "max": 40, "state": "warn"},
        {"kind": "track", "label": "STACK", "value": "4", "track": ["good", "good", "warn", "critical"], "state": "normal"}
      ],
      "page": {"first": 0, "size": 3}
    },
    {
      "id": "route",
      "title": "ROUTE",
      "subtitle": "",
      "rows": [{"kind": "value", "label": "NEXT", "value": "Shinrarta Dezhra", "state": "normal"}]
    }
  ]
}
```

- **`id`** is stable for as long as the card exists, so a client can keep its place across updates. A card whose id
  disappears has nothing left to show.
- **`live`** is the card the overlay is showing: one the user called up by voice, if any, and otherwise the
  highest-ranked. It is `null` when there are no cards.
- **The live card comes first**, then the others by rank, highest first.
- **`rows` is the whole list**, even when the overlay shows it a page at a time.
- **`page`** appears only on a card the overlay pages. It says which rows the overlay shows now, `size` rows from
  row `first`: the user turned to them by voice, so a client should bring them into view. A page holds 8 rows, and
  the last page fewer.
- **Text is final.** Labels, values and titles are already localised and formatted, numbers included. Draw them as
  given. Upper-case labels are already upper case.

#### Rows

| `kind` | Fields | Draw it as |
|---|---|---|
| `value` | `label`, `value`, `state` | Label on the left, value on the right, the value coloured by `state` |
| `progress` | `label`, `current`, `max`, `state` | Label, a bar filled `current / max`, and the readout `current / max` |
| `track` | `label`, `value`, `track`, `state` | Label and value with a line of dots between them, one per entry in `track`, the first nearest the label, each coloured by its own state. At most 7 |

#### States

| `state` | Colour |
|---|---|
| `normal` | palette `primary` |
| `good` | palette `success` |
| `warn` | palette `warning` |
| `critical` | palette `danger` |
| `blue` | a fixed bright blue (`3D8BFF`), kept clear of cyan so it never reads as green |
| `white` | a fixed white |

A client that meets a state it does not know draws it as `normal`.

### `hud.line`

One line of conversation, sent as it is said.

```json
{"version": 1, "type": "hud.line", "id": 4127, "speaker": "ai", "name": "", "text": "Docking granted at Jameson Memorial, pad 12."}
```

```json
{"version": 1, "type": "hud.line", "id": 4126, "speaker": "user", "name": "CMDR", "text": "request docking"}
```

- **`speaker`** is `ai` (VEGA, the ship's AI) or `user` (what the speech recognition heard, word for word). Colour
  each with the palette role of the same name. Radio and NPC lines are never sent.
- **`id`** rises with every line, so a client that reconnects can tell the replayed lines it already has.
- **`name`** is what to label the line with. It may be empty.
- **`text`** is at most 900 bytes of UTF-8. Longer text was cut and ends with `…`.

### `hud.ping`

Sent every 5 seconds. Answer with `hud.pong`. A client that hears nothing from the server for 15 seconds should
treat the link as lost and reconnect.

```json
{"version": 1, "type": "hud.ping", "t": 1765000000000}
```

---

## Client messages

These are the only messages a client may send. Anything else closes the connection.

| `type` | When |
|---|---|
| `hud.pair` | The first message of a pairing connection, optionally with [diagnostics](#diagnostics) |
| `hud.hello` | The first message of every other connection, optionally with [diagnostics](#diagnostics) |
| `hud.pong` | In answer to `hud.ping`, echoing its `t` |
| `hud.sleep` | The Sleep/Wake button was pressed: `asleep` is the state asked for. Only after `hud.voice` said `handsFree` |
| `hud.ptt` | The push-to-talk button: `held` true on the press and **again every second while it stays down**, false on the release. Only after `hud.voice` said `ptt` |

```json
{"version": 1, "type": "hud.pong", "t": 1765000000000}
```

```json
{"version": 1, "type": "hud.sleep", "asleep": true}
```

```json
{"version": 1, "type": "hud.ptt", "held": true}
```

- **`hud.sleep`** works exactly like the AI tab's button: VEGA says "Sleeping." or "I am listening.", and every
  client hears the new state in a `hud.voice`. A `hud.sleep` for the state VEGA is already in, or one sent under
  `ptt`, is ignored. Send the state wanted, never a toggle, so two phones pressing at once cannot cancel out.
- **`hud.ptt`** is one more push-to-talk button beside the user's controller and mouse button: the same beep,
  the same cut to what VEGA is saying. A press while another button already holds the microphone open changes
  nothing, and a client's release never closes a microphone a controller holds.
- **The press is a lease.** The server lets go of a press it has not heard again for **2.5 seconds**, and of every
  press when the client disconnects. So a phone that drops off the Wi-Fi mid-press closes the microphone within
  seconds, rather than after the 30 seconds the socket takes to notice. Repeat `held: true` every second while the
  button is down.
- A `hud.sleep` with no boolean `asleep`, or a `hud.ptt` with no boolean `held`, closes the connection with `4004`.

---

## Refusals

The server closes the connection with a WebSocket close code and a reason a client can show:

| Code | Reason | What the client tells the user |
|---|---|---|
| `4001` | `unknown token` | This device was forgotten on the PC. Scan the code again |
| `4002` | `pairing code expired` | Open the settings dialog on the PC and scan its code again |
| `4003` | `version` | The two sides speak different protocol versions. The reason names both, so the client can say which one to update |
| `4004` | `bad message`, or `no hello` | (A bug in the client) |
| `4005` | `turned off` | The user turned the feature off while the client was connected |
| `1001` | `services stopped` | The user stopped Elite Intel's services (or is restarting them). Treat it as a lost link and keep retrying |

A close with no code, or a connection that cannot be made at all, is a network problem. The Android client works
out which one from what it can see and says so. See
[Signal lost, and why](../MOBILE_HUD.md#signal-lost-and-why).

---

## Versions

`version` is the protocol version, 1 for everything in this document. It changes only when a message changes in a
way an older client would misread. Adding a field, a row `kind`, a state or a palette role does **not** change it:
a client must ignore fields it does not know, draw an unknown state as `normal`, and skip a row whose `kind` it does
not know.

---

## Test fixtures

Every example message in this document also exists as a JSON file in
[`mobile-hud-fixtures/`](mobile-hud-fixtures/) (the hello with diagnostics as `hello-diagnostics.json`), plus
`cards-empty.json` for a HUD with nothing to show. The
desktop's tests build each server message and compare it with its file (`MobileHudMessagesTest`), and parse the
client ones. The Android app's tests read the same files. A client in another language can use them to test its
parser.
