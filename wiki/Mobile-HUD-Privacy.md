# Elite Intel HUD Privacy Policy

This policy covers **Elite Intel HUD**, the Android app that shows Elite Intel's HUD on a phone or tablet. The
desktop app has [its own policy](Privacy).

*Last Updated: December 6, 2026*

## In short

The app sends nothing to us or to anyone else. It talks only to Elite Intel running on your own PC, on your own
network. It tells your PC a few facts about the phone and its connection, so that Elite Intel's support report can
explain a phone that would not connect. That report leaves your PC only if you send it to us.

## What the app talks to

Only the PC you paired it with, over your local network, encrypted with TLS. It checks the PC's certificate
against the one it saw when you paired, so it talks to no other computer. It has no account, no analytics or
advertising service and no crash reporting, and it uses no service on the internet.

To find your PC again when its address changes, it asks the local network for Elite Intel's PC by its
certificate (mDNS). That question never leaves your network.

## What the app keeps on the phone

- **The pairing**: your PC's network addresses, its port, its name and certificate fingerprint, and the token the
  PC gave this phone.
- **How the PC last looked**: Elite Intel's language and the overlay's colours, so the app looks right before
  the PC answers.
- **Your brightness setting.**

This stays in the app's private storage on the phone. It is left out of phone backups and device-to-device
transfers. **Forget this PC** in the app's menu deletes the pairing and the language and colours; uninstalling the
app deletes everything.

## What the PC receives

When it pairs, the phone tells your PC the name it has in its own settings, or its model if it has none (for example "Pixel 7"), so you can tell your phones apart in
Elite Intel's list. Elite Intel keeps that name, a hash of the phone's token, and when the phone paired and last connected,
on your PC only. **Forget** in Elite Intel's Mobile App section deletes them.

Each time it connects, the phone also tells your PC its model, its Android version and API level, its screen size,
how it draws the HUD, what kind of network it is on (Wi-Fi, mobile data, VPN), whether it has the local network
permission, which of the PC's addresses answered and how it found it, and how many attempts to connect had failed
since the last one that worked, and why. Elite Intel keeps the latest of these for each phone, on your PC, and puts
them in its support report, with the phone numbered instead of named. The report leaves your PC only when you send
it to us (**Send Report** in Elite Intel); we use it only to fix what went wrong, and delete it once that is done. **Forget** deletes these too.

<a id="delete"></a>
## Deleting your data

- **On the phone:** **Forget this PC** in the app's menu deletes the pairing, the language and the colours. Uninstalling the app deletes everything it kept.
- **On your PC:** **Forget** next to the phone in Elite Intel's Mobile App section deletes everything the PC kept about it: its name, the hash of its token, when it paired and last connected, and its diagnostics.
- **A support report you sent us:** we keep it only until the problem it reports is resolved, then delete it, along with the messages about it. To have it deleted sooner, ask on [Matrix](https://app.element.io/#/room/#krondor:matrix.org) or open an issue on [GitHub](https://github.com/SudoKrondor/EliteIntel/issues), with the day you sent it. We hold nothing else about you.

## Permissions

- **Camera**: only to read the pairing QR code. The picture is read on the phone and never stored or sent.
- **Local network** (Android 17 and later), **network access** and **network state**: to reach your PC on your
  own network, and to tell you when the phone is not on Wi-Fi.

## Children

The app sends us nothing from anyone, children included. Only a support report you choose to send reaches us.

## Changes to This Policy

Changes are noted here with a new date, and in the GitHub repository:
[github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel).

## Questions

Open an issue on GitHub, or ask in the [Matrix chat](https://app.element.io/#/room/#krondor:matrix.org).
