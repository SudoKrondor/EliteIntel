# Phone HUD App

**Elite Intel HUD** shows the HUD overlay's cards on your phone or tablet, so your game screen stays clean. Stand
it beside your monitor and it becomes a cockpit display: your mission, route and bookmarks, and what you and Vega
just said, live.

![The phone HUD showing a massacre mission card](images/mobile-hud-cockpit.png)

It is a **display with one button**: the voice button, which puts Vega to sleep and wakes Vega up, or works as
push-to-talk. It never sends commands and never controls your PC or the game. It talks to nothing but Elite Intel
on your own PC, over your home network, encrypted.

## What you need

- Elite Intel 2.0 or later on your Windows or Linux PC.
- An Android phone or tablet, Android 9 or later, on the same network as the PC.
- The app, **Elite Intel HUD**, free from [Google Play](https://play.google.com/store/apps/details?id=elite.intel.hud).

## Getting the app

**[Get Elite Intel HUD on Google Play](https://play.google.com/store/apps/details?id=elite.intel.hud)**

Reading this on your PC? Point your phone's camera at the code to open the store page there, then press
**Install**.

![QR code that opens Elite Intel HUD on Google Play](images/mobile-hud-play-qr.png)

Once it is installed, pair it with your PC as described below. Stuck? Ask in the [Matrix chat](https://app.element.io/#/room/#krondor:matrix.org).

## Pairing

1. On the PC, open the [Vega tab](UI-Vega-Tab), then **OVERLAY SETUP**. The overlay itself can stay off.
2. Under **MOBILE APP**, turn on **Show the HUD on my phone**. On Windows, the firewall asks whether Elite Intel
   may accept connections from your network: choose **Allow**, or your phone cannot connect.
3. Press **Pair a phone**. A QR code appears.
4. Open the app on the phone and point it at the code. The phone's own camera app works too.

From then on the phone connects by itself whenever Elite Intel is running with the switch on. Several phones and
tablets can be paired, and each one can be forgotten on its own with **Forget** in the same section.

## Using it

- **Swipe** between cards. The live card, the one the overlay would show, has a pulsing **LIVE** beacon, and on
  any other card the screen edge pointing to it pulses.
- **Double-tap** anywhere to go back to the live card. Leave the phone alone for 20 seconds and it goes back by
  itself.
- **Long-press** anywhere for the menu: pair again, forget this PC, brightness, and about.
- When the game is not running, the phone shows **STANDBY**.
- Turn the phone sideways for the cards and the conversation side by side.

![The phone HUD in landscape](images/mobile-hud-landscape.png)

The app speaks Elite Intel's language, not the phone's, and uses the overlay's colours. Change either on the PC
and the phone follows.

## The voice button

Between the cards and the conversation (above the conversation when the phone is sideways) is one button for Vega.
What it does follows your setting on the PC:

- **Talking hands-free:** tap **SLEEP** to put Vega to sleep, and **WAKE UP** to wake Vega again, like the button on
  the [Vega tab](UI-Vega-Tab) or saying "go to sleep". Vega answers out loud, and the button shows **LISTENING** or
  **SLEEPING**.
- **Using push-to-talk:** hold **TALK** while you speak, and let go when you are done, like your own push-to-talk
  button. You speak into your PC's microphone as always: the phone never listens.

If the phone loses Wi-Fi while you hold **TALK**, Elite Intel closes the microphone by itself within a few seconds.
The button needs an Elite Intel 2.0 build from December 9, 2026 or later; with an older one it does not appear.

## When it cannot connect

The signal-lost screen says why, in plain words: the phone is not on Wi-Fi, it is on another network than the
PC, Elite Intel is not running or the switch is off, or something on the PC blocks the connection. It keeps
trying by itself; tap to try at once.

![The signal-lost screen naming the reason](images/mobile-hud-signal-lost.png)

- A short dropout keeps the cards on screen, dimmed under **RECONNECTING**, until the link is back.
- If the PC's address changes, after a router restart for example, the phone finds it again by itself.
- **Windows:** if the network is marked **Public**, the Mobile App section says so. Windows' firewall usually
  blocks phones there. In Windows Settings, Network & internet, open that network and set it to **Private**.
- If the PC was reinstalled or replaced, pair again from the menu.

## Privacy

The app sends nothing to us; it tells your PC a few facts for Elite Intel's support report. The details are in its [privacy policy](Mobile-HUD-Privacy).

Elite Intel HUD is not affiliated with or endorsed by Frontier Developments plc. Elite Dangerous is a trademark of
Frontier Developments plc.
