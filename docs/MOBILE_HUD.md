# Mobile HUD (Android App)

**Status:** V2.0. Spec written 2026-12-06 from a brainstorm, nothing built. The wire protocol, which is also the
API for anyone who wants to build an iOS client, is [integration/MobileHudProtocol.md](integration/MobileHudProtocol.md).
We build no iOS client: that is someone else's project, and [integration/MobileHudIosClient.md](integration/MobileHudIosClient.md)
is the guide for it.

An Android app that shows the HUD overlay's cards full screen on a phone or tablet next to the commander's
controls. It is for commanders who like what the overlay tells them but want a clean HUD in the game. It
**displays, and has one voice button**. It never sends a command, never presses a key, never reaches the game.

**The voice button** (added 2026-12-09, at the first closed testers' demand) works VEGA's input, not the game: in
hands-free mode it is Sleep/Wake (a tap), in push-to-talk mode it is push-to-talk (held while speaking). Which one is
the desktop's setting, never the phone's; the desktop has no new setting for it. It sits between the cards and the
transcript in portrait and above the transcript in landscape, and is always shown once the PC says which one it is.
A press from another room does nothing useful: the commander still has to speak at the PC's microphone. It is drawn
like the rest (`VoiceKey`): a cut-corner glass panel with spinning rings, ripples and sparks on a press, a flare when
it changes, and light running round its rim while a tap waits for the PC's answer. Wire format:
[`hud.voice`](integration/MobileHudProtocol.md#hudvoice).

---

## Why

Many commanders love the overlay. Some want nothing drawn over the game, and today they have to choose between a
clean HUD and the information. An old phone in a drawer, mounted by the HOTAS, gives them both.

---

## What it looks like

It must look like part of a cockpit, not like an app. **No stock Android widgets anywhere**, the pairing screen and
the app's own menu included. Everything is drawn on a Compose `Canvas`: a black background, glowing text and lines,
and animation everywhere it helps. We are building this for gamers, and they expect flashy visuals. The target is
a ship's display from two thousand years in the future.

It is our own look, inspired by a cockpit. It ships no Frontier font, logo or HUD art.

### Font

**Exo 2** (SIL Open Font License), bundled in the APK. It covers Latin and Cyrillic, so all nine app languages
render the same on every phone, whatever fonts the phone has. We never depend on a font the device provides.

### Colours

The phone uses the **overlay's palette** (`HudOverlayColor`: primary, success, warning, danger, disabled, user, ai),
sent by the desktop when the phone connects and again whenever the commander changes it. A commander who recoloured
the overlay sees the same colours on the phone. The radio role is not sent, because radio lines are not shown.

### Effects by Android version

Android 9 (API 28) is the lowest the app installs on. Each tier is the fallback of the one above it, so an older
phone shows the same screen with less light on it.

| Android | Example phones | Effects |
|---|---|---|
| 13 and up (API 33+) | Pixel 5 (its last update is 14), Pixel 7, most phones since 2021 | Full set: an AGSL shader pass for bloom, scanlines, faint flicker, noise and colour fringing at the edges |
| 12 (API 31-32) | | Bloom from `RenderEffect` blur, no shader pass |
| 9 to 11 (API 28-30) | Drawer phones from 2018-2020 | Glow from `BlurMaskFilter` on text and lines |

How it is built (slice 4, `ui.fx`): the tier is chosen once at start (`Effects`). On 12 and up the bloom is the
screen blurred and added back over itself, on one layer that draws its own black, so black stays true black. On 13 and
up the AGSL pass chains after it; everything in it multiplies the picture, so the grain never lights the black. A
phone whose driver will not build the shader keeps the bloom. A debug build can be started on a lower tier to see the
fallbacks on a new phone: `adb shell am start -n <package>/elite.intel.hud.ui.MainActivity --es tier glow` (or
`bloom`). The app asks for 60 Hz, so a 120 Hz phone does not draw every frame twice for nothing anyone could see.

### Animation

A blank cheque, within one rule: **nothing flashes faster than three times a second**, so the app is safe for
photosensitive players. Every period that brightens and dims lives in `Motion`, and a test holds each of them to the rule. The list to build from:

- **Boot.** A start-up sequence when the app opens, then "LINK ESTABLISHED" when the desktop answers.
- **Card arrival.** A scan-line wipe draws a card in. A swipe between cards is a holographic shear or a colour split,
  not a slide.
- **Values.** Numbers roll to their new value. Bars fill, with a spark at the leading edge. A track's stops light up
  one after another.
- **State changes.** A row that turns WARN pulses once. A row that turns CRITICAL keeps a slow pulse.
- **The live card.** A pulsing "LIVE" beacon in its header. See [Swiping](#swiping-and-the-live-card).
- **Ambient.** A slow sweep line, faint noise, and a barely moving star field behind the cards, so the screen looks
  alive when nothing changes.
- **Transcript.** VEGA's lines type in.
- **Signal lost.** Static and glitch, then a reconnect sweep. See [Signal lost](#signal-lost-and-why).

### OLED burn-in

Static lines in one colour for a four-hour session will burn into an OLED screen. So:

- the whole frame drifts a few pixels every few minutes (`BurnInDrift`: a loop of spots at most 3 dp out, one
  every 150 seconds, gliding there over 4);
- the frame and other static chrome draw dimmer than the data;
- the background is true black, which also saves battery.

### Screen

Full screen with the system bars hidden (immersive), and the screen kept on while connected. Landscape and portrait
both work, with a layout for each. Brightness is set inside the app, because a dark room wants the display dimmer
than the phone's own setting allows: the menu steps it through 100, 75, 50 and 30 percent by laying black over the
cockpit, and the phone remembers it.

---

## What it shows

### Cards

**Every card that has something to say**, not only the one the overlay shows. The overlay picks one card, the
temporary card if one is open and otherwise the highest-priority source. The phone gets all of them from the same
ranking (`HudFeed`): the live card first, the one the overlay shows, then the rest by priority.

A card the commander called up by voice (`TemporaryHudCard`: bookmarks, ship builds, HGE candidates, FrameShift
routes) is the live card for as long as it is open, exactly as on the overlay.

### Swiping and the live card

Swiping is easier than aiming at a button on a touch screen in the middle of a fight. So:

- **Horizontal swipe** moves between cards. **Vertical scroll** moves within a card.
- **A card has no pages on the phone.** The overlay pages bookmarks and ship builds because it is small. On the
  phone the whole list is one scrolling column. When the commander pages a numbered list by voice ("next page",
  "scroll down"), the phone scrolls to the same rows. That works with the overlay closed too, as long as the phone is
  connected.
- **The live card is marked.** It has a pulsing "LIVE" beacon in its header, and its dot glows in the page strip at
  the bottom.
- **The way back is shown.** On any other card, the screen edge facing the live card pulses with a slow chevron.
- **It goes back by itself.** After about 20 seconds with no touch, the pager glides back to the live card. When
  the live card changes while the commander is not touching the screen, the pager moves to the new one with the
  card-arrival animation. If they touched it recently, only the edge pulses, so the card is never pulled out from
  under them.
- **Double-tap anywhere** goes to the live card at once. It needs no aim.
- **There is no setting** for the delay. We pick a good one.

### Transcript

A strip along the bottom that stays in place across swipes:

- **VEGA's lines**, so the commander can read back the name of the port to dock at.
- **The commander's own lines**, dimmer, exactly as the speech recognition heard them. When Parakeet gets a word
  wrong, seeing what VEGA was actually sent is the quickest way to know why it answered as it did.
- **No radio or NPC lines.** The overlay drops them too, in V2.0 (see [Related change](#related-change-no-radio-lines-on-the-overlay)).

The newest line stays until another replaces it rather than fading, because the commander comes back to it. It is
shown whole, taking as much of the strip as it needs (cut only if even the whole strip cannot hold it); older lines,
dimmed and two lines each at most, fill what is left above it.

A card's value never loses its end to "…" either: a long one ("Frame Shift Drive (SCO): Increased range G5 + Mass
Manager") wraps onto up to three lines and its row grows to hold them.

### Standby

Connected, but the game is not running: the phone shows a standby screen, the ship's display at rest, instead of an
empty pager.

### The menu

A long press anywhere opens the menu, drawn like the rest of the HUD in rows big enough to hit without aiming:
**pair again** (opens the camera, keeping the current PC until a new one is paired), **forget this PC** (needs a
second tap within 4 seconds, because only the PC can undo it), **brightness**, **about**, and close. A tap off the
rows closes it too, as does Back. **About** shows the version, the disclaimer that the app has no link with
Frontier, and the licences of what it is built from (Apache 2.0, and the SIL Open Font License for Exo 2), with
their full texts. In the demo, **end demo** takes the place of pair again, and forget this PC is not offered.

### Demo

The camera screen offers a demo ("No PC yet? Tap here to see a demo"), for whoever has no PC to pair: Play's
reviewers, and a commander deciding whether the app is worth setting up. It works without the camera permission. The
demo draws the real cockpit from made-up cards - a massacre mission counting kills, a route, bookmarks - and a
conversation typing in; within each two-minute loop the shields go down for a while (a critical row) and the route
becomes the live card (the pager follows it). Its words are the app's, in the app's language (`demo_*` strings), and
**DEMO · MADE-UP DATA** stays on screen above the page dots, so no screenshot of it passes for the real thing. Back
or end demo goes to the camera; it never connects to anything, and a pairing link opened from the phone's camera
app ends it. Built from a pure script (`demo.DemoScript`, a function of the step) so a test walks it.

---

## Turning it on and pairing

It is **off by design**. Nothing listens on the network until the commander turns it on.

**Where:** a **Mobile App** section in the overlay settings dialog (`HudOverlaySettingsDialog`), next to the options
already there. The dialog must be reachable with the overlay turned off, because the commanders this is for are the
ones who turned the overlay off.

**The section holds** (`MobileHudSection`, built in slice 2):

- **A switch**, "Show the HUD on my phone", off by default.
- **On Windows, while the switch is off,** one sentence on the firewall prompt to come (see
  [Windows Firewall](#windows-firewall)).
- **Its status**, in plain words, while the switch is on: that it waits for the services while they are stopped (a
  phone then sees Elite Intel as not running), the addresses and port phones can connect to, which phones
  are connected now, and any problem it can see: the port taken by another program, no network address, or the last
  phone it turned away and why (see [Signal lost](#signal-lost-and-why)).
- **A Pair a phone button**, while the switch is on, which opens the pairing dialog with the QR code.
- **A Get the phone app button**, always, which opens the site's Mobile-HUD page in the app's language (English
  for a language the site lacks). It points at the site, never at Google Play: while the app is in Play's closed
  test, getting it means joining the tester group first, and the page can say whichever is true without a desktop
  update (decided 2026-12-12, so V2.0 could ship before Play's approval).
- **The paired devices**, by the name each phone gave, with when each last connected and a **Forget** button.

The QR code lives in a dialog of its own (`MobileHudPairingDialog`) rather than in the section, so the pairing code
inside it lives exactly as long as that dialog: opening it makes a code, closing it withdraws the code. It also keeps
a large QR code out of a settings form most commanders open for other things.

**Pairing:**

1. The commander turns the switch on, and presses **Pair a phone**. The dialog shows a QR code.
2. They open the app on the phone. Its first screen is a camera view drawn in the HUD's frame. They point it at the
   code.
3. The phone connects, and the dialog shows "Pixel 7 is paired" with a fresh code, so a second phone can pair without
   opening the dialog again. From then on the phone connects by itself whenever Elite-Intel is running with the
   switch on.

The QR code holds the PC's addresses, the port, a one-time pairing code that expires when the dialog closes, and the
fingerprint of the desktop's certificate. Pairing gives each phone its own token, so one phone can be forgotten
without the others. The details are in the [protocol spec](integration/MobileHudProtocol.md#pairing).

Several phones and tablets may be connected at once.

---

## Signal lost, and why

When the phone cannot connect, it says **why**, in plain words, on its signal-lost screen. A commander who sees
the reason fixes it instead of reporting a bug we cannot trace.

| What the phone sees | What it says |
|---|---|
| No Wi-Fi on the phone, or only mobile data | Connect the phone to the same Wi-Fi as your PC |
| Android 17+ and the local network permission refused | Allow the app to find devices on the local network (a tap asks again, or opens its settings) |
| The phone's network does not match any of the PC's addresses | The phone is on a different network than the PC (a guest Wi-Fi?) |
| The PC answers, but nothing listens on the port | Elite-Intel is not running, or "Show the HUD on my phone" is off |
| No answer at all | Something on the PC is blocking the connection, usually Windows Firewall, or the router keeps Wi-Fi devices apart |
| The certificate does not match the one it paired with | This PC has changed. Scan the code again |
| The token is refused | This phone was forgotten on the PC. Scan the code again |
| The protocol version differs | Update the app, or update Elite-Intel (it names which) |
| The PC closed the link: switch off, or a pairing code that expired | The switch is off / Scan a fresh code |
| A link that was up went quiet (no ping for 15 s) | The link was lost, trying again |

The phone works the reason out in that order (`SignalDiagnosis`): what it knows of itself first, then what the PC's
answer proves (a different certificate, a refusal), and only then guesses from silence. A refused permission on
Android 17 looks exactly like a firewall, a connection that times out, so it is checked before the firewall is
blamed. A reason the commander has to act on (forgotten, PC changed, expired, versions) stops the retries; the others
keep trying by themselves (1, 2, 4, 8 seconds, then every 10) while the app is on screen, and a tap tries at once.
The signal-lost screen stays up between attempts rather than going back to the connecting screen each time, and a
phone that joins Wi-Fi tries at once rather than at the end of its pause.

**A blip keeps the cockpit.** When a link that was up drops (silence, or the socket failing), the phone keeps the
last cards on screen, dimmed under a RECONNECTING band, for up to 8 seconds while it tries again (`Reconnect`). That
covers Elite-Intel restarting and Wi-Fi roaming between access points. Only after that, or at once for a reason the
commander must act on, does the signal-lost screen say why. A deliberate close by the PC (the switch turned off) shows
at once.

**A PC that moved is found again.** When the PC does not answer where it used to (silence, nothing listening, another
network, or another certificate at the old address, which two PCs in one house swapping leases would give), the phone
looks for it with mDNS before the screen changes (`Rediscovery`, `NsdPcFinder`): Android's own DNS-SD, 4 seconds, at
most every 30. It takes only the service whose fingerprint it pinned at pairing, and the connection still checks the
certificate, so a stranger advertising the same name gets nowhere. The addresses it was found at go first in the
saved pairing, the old ones after them, six at most. The PC advertises while the switch is on (`MobileHudAdvertiser`,
JmDNS, one responder per subnet on its best address); the details are in the
[protocol spec](integration/MobileHudProtocol.md#later-connections).

**The desktop side** shows what it can see in the Mobile App section:

- whether it is listening, and on which addresses;
- **on Windows, a network marked Public**, which a firewall rule for private networks does not cover, named, with
  where in Windows Settings to make it Private (`WindowsNetworkProfiles`: PowerShell's `Get-NetConnectionProfile`,
  asked on the server's own thread when it starts, when the PC's addresses move, and every two minutes);
- the last failed attempt it saw, for example a phone that tried a forgotten token.

**The support bundle** gets `mobile-hud.txt` (`MobileHudReport`): the switch, the port, the addresses in the QR code
and those mDNS answers on, any Public networks, the last ten phones turned away and why, and each paired phone with
the program it runs (its `client` and version, a client not ours marked as someone else's app) and what it last said
about itself. A phone that fails cannot report anything, so it counts its failed attempts by
reason and tells the PC in its next hello, with its model, Android version, effects tier, network and which address
answered (the protocol's [Diagnostics](integration/MobileHudProtocol.md#diagnostics)). The PC keeps the latest per
phone (`mobile_hud_device.diagnostics`, migration `20004`). Phones are numbered in the bundle, never named: the name
a phone gives itself is often its owner's.

### Windows Firewall

The first time Elite-Intel listens on the network, Windows asks whether to allow it. That happens only at the
moment the commander turns the switch on, so a commander with no phone never sees the prompt and never gets a rule
they did not want. It is opt-in without any installer change.

Before the switch turns on, the dialog says what is coming in one sentence: Windows will ask whether Elite-Intel may
accept connections from your network; choose **Allow**. A commander who clicked Cancel anyway gets a signal-lost
screen that names the firewall.

The alternative, kept in reserve: install4j has an **Add a Windows firewall rule** action (since install4j 10; we
use 12.0.5), which could sit behind an installer checkbox with an explanation. It needs administrator rights, and
our installer installs per user without asking for them. Only consider it if the prompt confuses commanders in
practice.

---

## Desktop changes

The phone needs the cards **whether or not the overlay is on**, and the ranking and the poll used to live inside
`NativeHudOverlay`, which runs only while the overlay does. So (slice 1, built 2026-12-06):

- **A shared HUD feed, `HudFeed`.** It holds the source list (`HudFeed.defaultSources()`), the poll, the temporary
  card and the ranking, and runs while at least one display listens. It publishes a `HudDeck`, every card with
  something to show, live card first, and the conversation as `HudLine`s, the commander's and VEGA's, never radio.
  The overlay takes the live card from it. The phone server takes everything.
- **Cards give the whole list.** The four paged cards (bookmarks, ship builds, HGE candidates, FrameShift routes) used
  to cut their rows into pages themselves. They now give every row, plus the page the commander turned to
  (`HudPage`), and the overlay cuts that page out (`HudPage.overlayView`), so it looks exactly as before. A card that
  does not page is unchanged.
Slice 2, built 2026-12-06:

- **The feed carries the colours and the last lines.** `HudFeed.palette()` is every colour role, the commander's
  choice or the shipped one, and the overlay tells the feed when the commander changes one (`publishPalette`).
  `HudFeed.recentLines()` keeps the last 6 lines, each with a rising id, for a phone that has just connected.
- **The phone server, `MobileHudServer`** (package `elite.intel.mobilehud`), separate from `IntegrationSocket`, which
  stays on loopback. It listens on every interface, port 7498, over TLS, only while the switch is on and the services
  run: it is a service (`AppController`'s `MOBILE_HUD`), so Start/Stop Services starts and stops it, and with the services
  stopped the phone shows as Elite Intel not running. Stopping the services closes each phone with `1001`, not
  `4005`, so the phone keeps the cockpit through a restart and otherwise says Elite Intel is not running. It carries only the messages in the protocol spec, and closes any connection
  that sends anything else. It subscribes to the feed only while a paired phone is connected. The message format is
  `MobileHudMessages`, tested against the protocol's example files.
- **The certificate, `MobileHudIdentity`.** EC P-256, self-signed, valid 30 years, made the first time the switch is
  turned on. BouncyCastle's builder lays it out and the JDK signs it; no BouncyCastle security provider is installed.
- **Stored in the shared database**, migration `20003__mobile_hud.sql`, so a settings backup carries it and a restored
  PC keeps its paired phones: `mobile_hud` (the switch and the certificate as a PKCS12 keystore) and
  `mobile_hud_device` (name, the SHA-256 of the token, never the token itself, when it was paired and last seen).

---

## The Android project

- **In this repo, in `android/`, as its own Gradle build** with its own wrapper. It is not in the root
  `settings.gradle`. A developer who never touches the phone app needs no Android SDK. An Android Gradle Plugin
  upgrade can never force the desktop build onto a new Gradle version (today 8.14.6) before we choose to move.
- **Kotlin and Jetpack Compose**, one activity, all drawing on `Canvas`.
- **Shared fixtures.** The protocol's example messages live as JSON files that both test suites read, the desktop's
  to check what it writes and the phone's to check what it parses, so the two ends cannot drift. This is the same
  reason `OverlayProtocol` is tested apart from the C renderer.
- **The app's own words** (pairing, signal lost, standby, the menu) are in all nine app languages and follow
  **Elite-Intel's language**, which the desktop sends when it connects, not the phone's. Before the first pairing it
  uses the phone's language if the app has it, and English otherwise. The cards arrive already in the right language.
  Built in slice 5: `res/values-xx` for each language, European Portuguese in `values-pt` and Brazilian in
  `values-pt-rBR`, as Elite-Intel keeps PT and PTBZ apart. `InLanguage` gives the screens a context in the PC's
  language, and `PcLookStore` keeps the PC's language and colours, so the next start speaks and looks like the PC
  before it answers. Scanning a different PC's code forgets them. Where the phone names something on the PC (the Vega
  tab, the overlay settings button, the Mobile App section, its switch, Pair a phone), it quotes the desktop's own
  label in that language, and `AppStringsTest` reads the desktop's `gui*.properties` to keep them the same. Google
  Play's language split is off, or a phone in English would never get the other languages.
- **CI**: `.github/workflows/android.yml` runs the unit tests and a debug build only when `android/`, the fixtures or
  the workflow change. Its push branch list rolls with `tests.yml`'s.
- **Toolchain** (slice 3): Android Gradle Plugin 9.5 with its built-in Kotlin, Kotlin 2.5, Gradle 9.9.3 (its own
  wrapper, checksum pinned), Compose BOM 2026.12, CameraX for the camera, ZXing core to read the QR code, OkHttp for
  the WebSocket, kotlinx.serialization for the messages. `compileSdk` is **37.2** (current Compose needs 37.1 or
  later), `targetSdk` 37, `minSdk` 28. Kotlin package `elite.intel.hud`.
- **Local network permission.** Android 17 (API 37) makes an app that targets it ask for `ACCESS_LOCAL_NETWORK`
  (in the Nearby devices group) before it may open a connection to the LAN; without it the connection just times
  out. The app targets 37, so it asks at runtime, once, the first time it connects, and the signal-lost screen
  names a refusal. Phones on Android 16 and older are not asked.
- **The pairing link.** The QR code holds an `eliteintel-hud://pair?...` link, and the app takes that link too, so
  a commander who scans with the phone's own camera app lands in the app paired. A start from the link never shows
  the camera screen, so it never asks for the camera permission it does not need.
- **Tokens stay on the phone**: the pairing is kept out of cloud backups and device transfers, so a new phone pairs
  afresh rather than arriving with a copy of the old one's token.
- **The demo server.** `./gradlew mobileHudDemo` (from the repo root) runs the real phone server with made-up cards
  and conversation, no game and no Elite-Intel needed, with its own database under `app/build/`. It prints the
  pairing QR code in the terminal and the link for `adb shell am start -d '<link>'`; typed commands start and stop
  the game, recolour, turn a page, make a new code, and move to the next language (the server restarts, so the
  phones hear it in their welcome). With the phone on USB, `adb reverse tcp:7498 tcp:7498` and
  the link with `a=127.0.0.1` test everything but the Wi-Fi.
- **Open it in Android Studio** as the `android/` folder, never the repo root, which is the desktop's Gradle build.
- **Its own version number.** The phone and the desktop release separately. The protocol version decides whether
  they can talk.

---

## Distribution

**Google Play.** Testers install it from Play's closed testing track, so nobody sideloads:

- A new personal developer account must keep a closed test running with **at least 12 testers opted in for 14
  days in a row** before it can apply for production. The Matrix testers channel supplies them. More Android
  testers get recruited if the current pool is short.
- **Open the Play Console account early.** Identity verification and the 14-day clock are the slow parts, and they
  can run while the app is being built.
- **Developer verification.** Google is rolling out a rule that certified phones install only apps from verified
  developers: four countries since September 2026, everywhere in 2027. A Play account is verified, and an app
  published through it is registered, so this costs us nothing. It is one more reason not to hand out loose APKs.
- **The store listing** must not suggest any link with Frontier. **The data safety form** declares one thing: the
  diagnostics the phone tells the PC for its support bundle (see the protocol's *Diagnostics*). The app talks only to
  the commander's own PC. Every answer is in [MOBILE_HUD_RELEASE.md](MOBILE_HUD_RELEASE.md).
- **A yearly update** at least, because Play requires apps to target a recent Android version.

---

## Build slices

1. **Shared HUD feed.** Move the ranking and the poll out of `NativeHudOverlay`. Paged cards give their whole list.
   Drop radio lines from the overlay. The overlay behaves exactly as before, and its tests prove it. **Built
   2026-12-06.**
2. **Phone server.** The LAN listener, TLS, pairing, device tokens, the migration, the messages, the protocol
   fixtures, and the Mobile App section of the settings dialog with its QR code and status. The palette and the
   last few lines join the feed here. **Built 2026-12-06.**
3. **Android skeleton.** `android/`, its CI, pairing by camera, connecting, and plain drawing of the cards and the
   transcript with no effects. The signal-lost screen with its reasons. Tested on real phones: a Pixel 7 and a
   Samsung on Android 13, both in the top effects tier. No phone at hand runs Android 9-11, so an API 28 emulator
   (or an old phone) is used once, only to check the fallback glow. **Built 2026-12-06**, English only, and checked
   against the demo server on the Samsung (Galaxy A53, Android 13) and a Pixel 7 Pro (Android 17), both over Wi-Fi
   at once: pairing by link, cards, paging, recolouring, standby, the transcript in both orientations, signal lost
   and reconnecting by itself, and on the Pixel the local network permission asked, refused for good (the screen
   names it and a tap opens the app's settings page) and allowed again. Pairing by camera, from the QR code the
   demo server prints in a terminal, checked by hand. (A long press went back to the camera until slice 6 gave it
   the menu.)
4. **The cockpit look.** The font, the three effect tiers, the animations, the live beacon, the edge pulse, going
   back by itself, double-tap, burn-in drift. **Built 2026-12-06** (`ui.fx`, `CockpitScreen`, `Ceremony`,
   `Ambient`), and checked against the demo server on the Pixel 7 Pro, with each tier forced in turn, and on the
   Samsung: the boot sequence, the three tiers, card arrival, the colour-split swipe, the edge chevron, going back
   by itself after 20 seconds, double-tap, typing, a WARN row's one pulse and a CRITICAL row's slow one, signal lost
   and "LINK ESTABLISHED", in both orientations, keeping the card on screen as the phone turns. The full tier holds
   60 frames a second on the Samsung's mid-range GPU (median 11 ms of GPU time a frame, 1.5% janky). Brightness inside the
   app came with the menu in slice 6.
5. **Staying connected.** Finding the PC again with mDNS when its address changes, the Windows Public-network
   warning, polishing reconnection, and the nine languages. **Built 2026-12-06**, and checked against the demo server:
   on the Pixel 7 Pro, a saved address made dead by hand was replaced by the PC's real one, found over mDNS, within
   5 seconds of the app starting; both phones switched to Russian and Ukrainian with the PC's welcome; a server
   killed outright left the cockpit dimmed under RECONNECTING, then the signal-lost screen at 8 seconds, and on the
   Samsung a server back within 8 seconds went straight back to live cards. Not checked: trying again at once when
   Wi-Fi comes back (turning Wi-Fi off would have cut the wireless debugging), and the Public-network warning, which
   needs Windows.
6. **Release.** Play App Signing, the listing, the closed test, the gh-pages page, then production. Opening the
   account can start at any time, and should start early. The steps and every Play Console answer are in
   [MOBILE_HUD_RELEASE.md](MOBILE_HUD_RELEASE.md). **In progress.** The Play Console account was opened 2026-12-06,
   its identity check pending. Built 2026-12-06: the menu (pair again, forget this PC, brightness, about with the
   licences), release signing with an upload key kept outside the repository, phone backups excluded, the listing
   in nine languages with its icon, feature graphic and screenshots, and the site's page and privacy policy in six
   languages (on the V2.0 site branch). Checked on both phones with the R8-shrunk release build against the demo
   server: the menu in both orientations, brightness stepping and kept across a restart, About scrolling through the
   licences, Back from About to the menu to the cockpit, and forgetting the PC then pairing again. The demo, built
   the same day for Play's reviewers, checked on the Pixel in both orientations and in Russian: its button on the
   camera screen, kills counting, the shields' critical row, the route going live and the pager following it, the
   conversation typing in, the DEMO tag, end demo and Back to the camera, and Back from there to the paired PC.
   Also built the same day: the diagnostics a phone tells the PC for the support bundle (see *Signal lost, and
   why*), which the listing, the privacy policy and the data safety form now declare. Left: the upload key, the Play Console forms, the closed test and production.

---

## Related change: no radio lines on the overlay

The overlay stops showing radio (NPC) lines in V2.0, as part of slice 1. Only the commander's lines and VEGA's are
shown, on the overlay and on the phone. The `radio` colour role in the overlay settings goes with them.

---

## Open questions

Settled 2026-12-06: the name is **Elite Intel HUD** and the application ID `elite.intel.hud` (2026-12-07, to match
the Play Console app; it was `io.github.sudokrondor.eliteintel.hud` for a day), with debug builds as
`elite.intel.hud.debug` (2026-12-09: a sideloaded debug copy under the Play ID, even in Private space, made Play refuse
to install); the menu was built in slice 6; and a demo answers Play's review of an app that
needs a desktop program (see Demo).
