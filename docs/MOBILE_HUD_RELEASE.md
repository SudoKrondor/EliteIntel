# Mobile HUD: Releasing on Google Play

How the phone app ([MOBILE_HUD.md](MOBILE_HUD.md)) gets onto Google Play, with the answers to every form the Play
Console asks. Slice 6.

The app's identity is final: application ID `elite.intel.hud`, name **Elite Intel HUD**. The ID was first set to
`io.github.sudokrondor.eliteintel.hud` (2026-12-06), but the Play Console app was registered as `elite.intel.hud`,
the code's namespace, and refused the bundle. Play never changes a package name, so the app followed it (2026-12-07).

---

## What is in the repository

| What | Where |
|---|---|
| Title, short and full description, nine Play languages | `android/fastlane/metadata/android/<locale>/` |
| Release notes, one file per `versionCode` | `.../<locale>/changelogs/<versionCode>.txt` |
| Icon 512x512, feature graphic 1024x500, five phone screenshots | `android/fastlane/metadata/android/en-US/images/` |
| The site page and the privacy policy | `wiki/Mobile-HUD.md`, `wiki/Mobile-HUD-Privacy.md` and the five locale copies, on the site branch |

The folders follow fastlane's `supply` layout, so the listing can be uploaded with it later, but nothing needs
fastlane: each field can be pasted into the Play Console by hand. The locale folders are Play's codes: `en-US`,
`de-DE`, `fr-FR`, `es-ES`, `it-IT`, `pt-PT`, `pt-BR`, `ru-RU`, `uk`. Play shows the English graphics for every
language without its own.

The screenshots are cut from captures of the release build against the demo server (`./gradlew mobileHudDemo`):
Play refuses a screenshot whose long side is more than twice its short side, and a modern phone's screen is about
2.2:1, so a band of empty starfield was cut out of each portrait one and the landscape one was padded with black.
The icon is the launcher's sight on black, not the desktop app's emblem, which looks too much like Frontier's own.

Every description ends with the disclaimer that the app is not affiliated with or endorsed by Frontier Developments
plc. The listing never uses Frontier's logos or the game's artwork.

---

## The upload key (once)

Play App Signing keeps the key that signs what phones install. The developer signs only the upload, with an
**upload key** that never enters the repository (`android/.gitignore` refuses `*.jks` and `*.keystore`).

```bash
keytool -genkeypair -v -keystore ~/keys/elite-intel-hud-upload.jks -alias upload \
        -keyalg RSA -keysize 4096 -validity 10000
```

Then in `~/.gradle/gradle.properties` (outside the repository):

```properties
eliteIntelHud.uploadStoreFile=/home/<you>/keys/elite-intel-hud-upload.jks
eliteIntelHud.uploadStorePassword=...
eliteIntelHud.uploadKeyAlias=upload
eliteIntelHud.uploadKeyPassword=...
```

`android/app/build.gradle.kts` signs the release build with it when those four properties exist, and with the debug
key otherwise (so CI and a fresh clone still build; Play refuses a debug-signed upload, so the mistake cannot ship).
Keep a copy of the `.jks` and its passwords somewhere other than this PC. A lost upload key is not the end: Play's
support can register a new one, which takes a few days.

---

## Building an upload

From `android/`:

1. Raise `versionCode` in `app/build.gradle.kts` by one (every upload needs a new one) and set `versionName`.
2. Write `changelogs/<versionCode>.txt` in all nine locale folders (500 characters at most).
3. `./gradlew testDebugUnitTest lintRelease bundleRelease`
4. Check the bundle is signed with the upload key, not the debug one:
   `keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab` must name your upload certificate.

The bundle is `app/build/outputs/bundle/release/app-release.aab`. It carries R8's mapping file itself, so crash
reports in the Play Console come out readable without uploading anything else.

---

## Play Console: creating the app (once)

**Create app:** name "Elite Intel HUD", default language English (United States), App, Free. Free cannot later
become paid.

**Store settings:** category **Tools**. Contact details: the address the listing should show publicly, and the
website `https://www.elite-intel.org`.

**Main store listing:** paste each locale's three text files, and upload the en-US images. Add the eight other
languages under *Manage translations* and paste theirs.

### App content

Each declaration, with the answer and why.

- **Privacy policy:** `https://www.elite-intel.org/Mobile-HUD-Privacy.html`. It must be live before the first
  review, closed testing included, because the app asks for the camera.
- **Ads:** No.
- **App access** (the setup checklist calls it *Sign-in details*): **Yes**. Its list names QR codes and "actions to
  be carried out on another device", and the app's real screen needs a code scanned from the PC, so answering No
  invites a rejection for an app the reviewer cannot get into. The form is built for logins. Fill it in as:
  - *Instruction name:* `Demo mode (no PC or account needed)`
  - *Username* and *Password:* `Not required` (or tick a "none needed" box if the form offers one)
  - *Any other information* (468 characters; the button and menu text are the app's own English strings):

  > There is no account or login. The app is a second screen for Elite Intel, a free desktop app for Windows and
  > Linux (https://www.elite-intel.org), and normally pairs with it by scanning a QR code shown on the PC. To review
  > it without a PC: on the first screen (the camera; its permission can be refused), tap "No PC yet? Tap here to see
  > a demo". The demo shows the HUD with made-up data. Long-press anywhere for the menu. Back, or END DEMO in the
  > menu, leaves the demo.

  The demo exists for this review (see [MOBILE_HUD.md](MOBILE_HUD.md#demo)).
- **Content rating** (IARC questionnaire): category *All other app types*. No violence, sexuality, language,
  controlled substances, gambling or horror. Users do not interact or exchange content with each other, the app
  shares no location, sells nothing, and has no web browser. Expect the lowest rating everywhere.
- **Target audience:** tick **13-15, 16-17 and 18 and over** (the groups are checkboxes). Nothing under 13: that
  would bring the app under the Families policy, which it has no reason to meet. The teen groups are honest, because
  the game is rated for teenagers. If asked whether the app could unintentionally appeal to children: **No**, it is a
  utility for a desktop program, with no characters or artwork aimed at children.
- **Data safety:**
  - *Does your app collect or share any of the required user data types?* **Yes.**
  - *Is all of the user data collected by your app encrypted in transit?* **Yes** (TLS, pinned certificate).
  - *Account creation:* **My app does not allow users to create an account.** *Can users log in with accounts
    created outside the app?* **No** (pairing with the commander's own PC is not an account).
  - *Do you provide a way for users to request that their data is deleted?* **Yes**: forgetting the phone in Elite
    Intel deletes what the PC kept. A support bundle sent to the team is kept only until its issue is resolved, then
    deleted with its posts (Matrix storage is limited), and sooner on request. That is not a fixed 90 days, so not
    the "deleted within 90 days" answer. The URL Play asks for
    is the policy's deletion section, `https://www.elite-intel.org/Mobile-HUD-Privacy.html#delete` (the anchor is a
    raw `<a id="delete">`, because the site's headings get no ids).
  - Data types: **App info and performance → Diagnostics**, and nothing else. Collected, not shared. Not processed
    ephemerally. Required (the app always sends it). Purpose: **Analytics** (how the app performs, to fix it).
  - The reasoning, for when Play asks: Play counts data as collected when it leaves the phone. What leaves goes over
    the local network, encrypted, to the commander's own PC and to nothing else: no server of ours, no third party,
    no SDK. It is the pairing code the commander scanned, a token the PC itself issued, the phone's name (as set in
    its settings, else its model) so the PC can list it, and the diagnostics of the protocol spec (model, Android
    version, screen, network kind, which PC address answered, failed attempts by reason). The PC puts the
    diagnostics, never the name, in its support bundle, and a bundle reaches the developers only when the commander
    sends one. The camera image is processed on the phone and never leaves it.
  - Why declared at all: Play exempts data that is end-to-end encrypted with only the sender and recipient holding
    the keys, which the link to the PC arguably is. But the diagnostics exist so that they can reach the developers
    in a support bundle, so declaring them is the honest answer.
- **Government apps, financial features, health, news:** none.
- **Permissions:** the camera is declared for scanning the pairing code. `ACCESS_LOCAL_NETWORK` (Android 17) needs no
  declaration form.

---

## Closed testing

A personal developer account must run a closed test with **at least 12 testers opted in for 14 days in a row**
before it may apply for production.

1. *Testing → Closed testing → Create track.* Testers by email list (the Matrix testers send the Google account
   address their phone uses) or by a Google Group, which is easier to grow.
2. Countries: all.
3. Create a release, upload the bundle, paste the release notes, send for review. The first review can take
   several days.
4. Once approved, share the opt-in link in the Matrix testers channel. A tester must open it, accept, and install
   from Play; an opted-in tester who never installs does not count toward the twelve.
5. Keep at least twelve opted in for fourteen days without a break. Uploads during the test are fine and expected.

Testers need an Elite Intel desktop build with the phone server, which is V2.0, so the closed test runs on V2.0
development builds.

## Production

After the fourteen days, *Apply for production* asks how the test went: how many testers, what they reported, what
changed. Answer from the Matrix channel's reports. Production should go out together with the desktop's V2.0
release, because the phone app is useless with V1.2.

---

## Every later update

The steps in *Building an upload*, then a new release on the track. Play requires the app to target a recent
Android version, so it needs at least one update a year (raise `targetSdk` and test).
