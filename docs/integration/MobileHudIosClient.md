# Building an iOS Client for the Mobile HUD

**Status:** V2.0. A guide for someone else's project. **We do not build, test, sign, publish or support an iOS
client.** None of us owns Apple hardware or an Apple developer account, and we will not buy either. If you want the
Mobile HUD on an iPhone or iPad, the app is yours: your code, your developer account, your App Store listing, your
users' bug reports.

What we do provide:

- **The protocol**, [MobileHudProtocol.md](MobileHudProtocol.md). It is the contract. A client written from it alone
  should work, and this guide adds nothing to it.
- **The test fixtures**, [`mobile-hud-fixtures/`](mobile-hud-fixtures/): every message as a JSON file. Our desktop and
  Android tests read the same files, so a parser that passes them parses what the PC sends.
- **The Android app as a working reference**, in `android/` (Kotlin, GPL-3.0 like the rest of this repository).
  How it looks and behaves is in [../MOBILE_HUD.md](../MOBILE_HUD.md). You do not have to copy it; it shows one way
  that works.
- **A demo server** that needs no game (see [Testing without the game](#testing-without-the-game)).
- **A stable protocol.** We keep to the version rules in the protocol spec. A bug on the PC's side of the protocol is
  ours to fix.

What we do not provide: answers about Swift, Xcode or App Store review, an iOS build in our CI, or a place for your
users to report bugs in your app.

---

## Ground rules

These keep users from confusing your app with ours, and keep everyone clear of Frontier's trademarks.

- **Do not call it Elite Intel HUD**, or anything that reads as ours or as official. "An iOS client for the Elite
  Intel HUD" in the description is fine. Saying who made it is better.
- **Send your own `client` name** in `hud.pair` and `hud.hello`, for example `yourname-ios`. Never
  `elite-intel-android`.
- **No Frontier names, logos, fonts or HUD art.** Say in the app and in its listing that it has no link with
  Frontier Developments.
- **A display, plus VEGA's ears.** The protocol's only controls are the Sleep/Wake and push-to-talk buttons
  ([`hud.voice`](MobileHudProtocol.md#hudvoice)). Nothing reaches the game, and the server closes the connection on
  any message it does not list. Do not look for a way around that.
- **Nothing that names the user** in `diagnostics` (see [Diagnostics](#diagnostics)).

---

## iOS equivalents

The Android app's parts, and what usually does the same job on iOS. Version numbers are the lowest iOS that has the
API.

| Job | Android app | On iOS |
|---|---|---|
| WebSocket over TLS | OkHttp | `URLSessionWebSocketTask`, or Network.framework (`NWProtocolWebSocket` over TLS) |
| Trust exactly one certificate | `PinnedCertificate` (custom `X509TrustManager`) | `URLSessionDelegate` auth challenge, or `sec_protocol_options_set_verify_block` (see [Pinning](#pinning-the-certificate)) |
| Read the QR code | CameraX + ZXing | `AVCaptureMetadataOutput` with `.qr`, or VisionKit's `DataScannerViewController` (16) |
| Open the pairing link | Intent filter on `eliteintel-hud://pair` | `CFBundleURLTypes` with the scheme `eliteintel-hud` |
| Find a PC that moved | `NsdManager` (`NsdPcFinder`) | `NWBrowser` for `_eliteintel-hud._tcp`, with TXT records (13) |
| Local network permission | `ACCESS_LOCAL_NETWORK` (Android 17) | Local Network privacy (14), see [below](#local-network-privacy) |
| Keep the pairing | DataStore, kept out of backups | Keychain, `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly` |
| Parse the messages | kotlinx.serialization | `Codable` |
| Drawing | Compose `Canvas` | SwiftUI `Canvas`, or Core Animation layers |
| Bloom, scanlines, fringing | `RenderEffect` + AGSL | SwiftUI `.layerEffect` / `.colorEffect` with Metal shaders (17), or Core Image |
| Screen stays on | `FLAG_KEEP_SCREEN_ON` | `UIApplication.shared.isIdleTimerDisabled = true` while connected |
| Full screen | Immersive mode | Hidden status bar, `persistentSystemOverlays(.hidden)` |
| Font | Exo 2 in the APK | Exo 2 in the bundle (SIL Open Font License, it may be bundled), `UIAppFonts` |

---

## The parts that differ on iOS

### Pinning the certificate

The PC's certificate is self-signed, and its name means nothing. Trust it by its fingerprint only:

1. Take the **leaf** certificate, the first in the chain the server presents.
2. Hash its DER bytes (`SecCertificateCopyData`) with SHA-256 (CryptoKit's `SHA256`).
3. Write the hash as upper-case hex pairs joined by colons, and compare it with the `f` you saved from the QR code.
   Upper-case `f` before comparing, as the Android app does.
4. Equal: accept. Anything else: refuse, and tell the user this PC has changed and to scan its code again.

Do not run the system's trust check first. It refuses a self-signed certificate, and the user cannot fix that. Do
not check the hostname either. With `URLSession`, answer the `NSURLAuthenticationMethodServerTrust` challenge
yourself: `.useCredential` when the fingerprint matches, `.cancelAuthenticationChallenge` when it does not.

App Transport Security can refuse a connection to a bare LAN IP address before your delegate sees it. If it does, set
`NSAllowsLocalNetworking` in `NSAppTransportSecurity`, and never `NSAllowsArbitraryLoads`. The server speaks TLS 1.2+
with an EC P-256 key, which ATS accepts.

### Pings

The server sends WebSocket ping frames and drops a client that has not answered one for 30 seconds.
`URLSessionWebSocketTask` answers them by itself. **Network.framework does not by default:** set `autoReplyPing =
true` on `NWProtocolWebSocket.Options`, or the link drops every 30 seconds.

This is apart from the protocol's own `hud.ping` every 5 seconds, which you answer with `hud.pong` echoing `t`. Treat
15 seconds of silence from the server as a lost link, as the protocol says.

### Local network privacy

Since iOS 14, an app needs the user's permission to reach the LAN. Without it a connection to the PC does not fail
cleanly: it waits and times out, which looks exactly like a firewall on the PC. Android 17 has the same trap, and the
Android app checks for it before it blames the firewall (`SignalDiagnosis`). Do the same.

- Put `NSLocalNetworkUsageDescription` in `Info.plist`, saying it is for reaching Elite Intel on the user's PC.
- Put `_eliteintel-hud._tcp` in `NSBonjourServices`. Without it, `NWBrowser` finds nothing, with no error.
- iOS asks the first time the app touches the LAN, and has no call that tells you whether the user allowed it. An
  `NWBrowser` that goes to `.waiting` with a policy-denied DNS error (`kDNSServiceErr_PolicyDenied`) is the usual
  sign of a refusal. Then send the user to the app's page in Settings.

### Finding a PC that moved

Browse for `_eliteintel-hud._tcp` with `NWBrowser.Descriptor.bonjourWithTXTRecord`. Take only a result whose TXT
`f` equals the fingerprint you pinned, connect to it, and **still check the certificate**. The advertisement says
where to look, never whom to trust. The Android app browses for 4 seconds, at most once every 30, and only after the
saved addresses stop answering. It then saves the found addresses first, the old ones after them, six at most.

### The device name

`hud.pair`'s `device` is the name the user sees in the PC's list of paired phones. Since iOS 16,
`UIDevice.current.name` returns only "iPhone" or "iPad" unless Apple grants an entitlement. Let the user type a name
at pairing, or use the model name ("iPhone 15").

### Keeping the token

Keep the token, the addresses, the port, the fingerprint and the PC's name in the Keychain with
`kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`. It stays out of iCloud backups and does not move to a new phone,
so a new phone pairs afresh and the PC can forget the old one alone. The Android app does the same.

### In the background

iOS suspends an app that leaves the screen, and its socket with it. Connect while the app is on screen, and
reconnect when it comes back, through the saved addresses and then mDNS. The HUD is a screen to look at, so it needs
no background mode.

---

## Behaviour worth keeping

None of this is required by the protocol. Users who know the Android app will expect it, and some of it is there for
their safety.

- **Nothing flashes faster than three times a second.** The Android app holds every brightening and dimming period to
  this in a test (`Motion`), for photosensitive players. Please keep that rule.
- **Burn-in.** Most iPhones since the X have OLED screens, and a four-hour session of static lines will mark them.
  The Android app moves the whole frame a few points every few minutes, draws the static frame dimmer than the data,
  and keeps the background true black (see [OLED burn-in](../MOBILE_HUD.md#oled-burn-in)).
- **The PC's language.** Use `hud.welcome`'s `language` for your own words, not the phone's, so the phone and the PC
  agree. The cards already arrive in it. The Android app's own strings, in every language of Elite Intel's, are in
  `android/app/src/main/res/values-*/strings.xml`, GPL-3.0 licensed. Keep European (`PT`) and Brazilian (`PTBZ`)
  Portuguese apart.
- **Say why the link is down.** The table in [Signal lost, and why](../MOBILE_HUD.md#signal-lost-and-why) and the
  close codes in the protocol's [Refusals](MobileHudProtocol.md#refusals) say what to tell the user for each cause. A
  user who sees the reason fixes it.
- **Keep the last cards through a blip.** The Android app keeps them on screen, dimmed, for up to 8 seconds while it
  reconnects.
- **The live card.** Swipe between cards, show which one is live, and go back to it by itself after about 20 seconds
  with no touch (see [Swiping and the live card](../MOBILE_HUD.md#swiping-and-the-live-card)).

---

## Diagnostics

`diagnostics` in `hud.pair` and `hud.hello` is optional. Your `client` name and `clientVersion` reach the support
bundle either way, marked as someone else's app, so we can tell your users' reports from ours. It goes into the PC's support bundle, which is how we see
what happened when a user reports a problem. The server stores it as given and never acts on it. Users
reporting a problem with your app to us may send a bundle that holds it, so it helps you too.

Use the protocol's field names where they mean the same thing (`model`, `screen`, `network`, `localNetwork`,
`address`, `addressIndex`, `foundBy`, `failures`, `failingForS`). In place of `android` and `sdk`, send `ios` with
the OS version, for example `"ios": "18.2"`. Keep the whole object under 4096 characters, or the PC drops it, and put
nothing in it that names the user.

---

## Testing without the game

`./gradlew mobileHudDemo`, from the repository root, runs the real phone server with made-up cards and conversation.
It needs a JDK 21 and nothing else: no game, no Elite Intel install. It prints the pairing QR code in the terminal and
the pairing link, and takes typed commands to start and stop the game, recolour, turn a page, make a new code, and
change the language (see [The Android project](../MOBILE_HUD.md#the-android-project)).

We run it on Linux. It is plain Java and should run on macOS, but we have not tried. The iOS Simulator shares the
Mac's network, so a pairing link with `a=127.0.0.1` reaches a demo server on the same Mac. Test on a real phone over
Wi-Fi before you ship, since the Simulator has no Local Network permission and no camera.

Run your parser against every file in [`mobile-hud-fixtures/`](mobile-hud-fixtures/), and against the rules the
fixtures cannot show: ignore unknown fields, draw an unknown `state` as `normal`, skip a row whose `kind` you do not
know.

---

## Versions

Protocol version 1 is frozen once the Android app ships. Adding a field, a row `kind`, a state or a palette role does
not change it, so a client that ignores what it does not know keeps working. A change an old client would misread
raises `version`, and the PC refuses an older client with close code `4003`, naming both versions so your app can say
which side to update.
