# V2.0 site: FrameShift Command pages, build plan

Started 2026-12-02 on `gh-pages-V2.0`. Elite Intel V2.0 and FrameShift Command 2.0.0 launch together, and the site
is where FrameShift gets its first exposure. This file tracks the pages and screenshots that launch needs. It is a
working file like `SCREENSHOTS.md`: delete it once the pages are live.

Sources of truth:

- `../EliteIntel/docs/integration/FrameShiftIntegration.md`: what is built.
- `../EliteIntel/docs/integration/FrameShiftIntegrationPlan.md`: slices 1 to 6, the rest of what will be built.
  If the plan grows, the pages grow with it.
- `../frameshift-command/README.md` and `docs/`: FrameShift Command itself.

## Decisions (2026-12-02)

- **A section of its own, named "FrameShift Command".** Not a generic "Integrations" section. If another partner
  ever comes, we decide then.
- **Only the pages where the apps integrate.** No pages for FrameShift's own workspaces.
- **FrameShift's app icon** (`frameshift-command/src-tauri/icons/icon.png`) is used, with its dark backdrop made
  transparent: `images/frameshift-command.png`. Dominik may later give us a shape that suits the site theme.
- **Reviewers: Krondor and Dominik.** A two-way collaboration: Dominik is a contributor on Elite Intel, Krondor on
  FrameShift.

---

## Done

**Theme.** `css/main.css` uses the app's FrameShift theme (`app/src/main/resources/themes/frameshift.json`):
near-black blue surfaces, orange (`#FF8100`) headings, section labels and active page, cyan (`#59DCF3`) links and
hovers, orange-brown (`#A65A0D`) frames. Each token in `:root` names the theme key it comes from. The tokens were
renamed from colours to roles (`--hud-accent`, `--hud-info`, `--hud-frame`, `--hud-on-accent`), also in
`test/index.html` and `ops-aec9172a/index.html`. Not tuned for colour blindness like the V1.2 palette; all text is
still 4.5:1 or better.

**Section and pages (English).** `build.js`: section `section_frameshift`, the seven page labels in `DEFAULT_NAV`.

| Page | Covers | Built in the apps? |
|---|---|---|
| `FrameShift-Command` | What FrameShift is, Dominik, download, connect, what the pair does, languages, where to get help | n/a |
| `FrameShift-Voice-Control` | Open pages and tabs; show/hide the Tactical HUD (slice 1); FrameShift alerts spoken in the ship's voice | Pages + speech: yes. HUD show/hide: **no** |
| `FrameShift-HGE-Search` | Ask for an HGE material, candidates card, navigate by number | Yes, live test pending |
| `FrameShift-Ship-Builds` | Builds card, parts for a build or this ship, shop choice, shopping list, tick-off | Yes, live test pending |
| `FrameShift-Engineering` | Engineer a saved build (slice 2), find an engineer for a module (slice 3) | **No** |
| `FrameShift-Saved-Routes` | Import from Spansh as JSON, routes card, carrier and neutron routes | Yes (partial), live test pending |
| `FrameShift-Saved-Places` | "Take me there" after a market alert (slice 4), Powerplay targets (slice 5), favourites (slice 6) | **No** |

**Color Themes page:** FrameShift added to the built-in list, with `theme-frameshift.png`.

**HUD Overlay page (English):** **BUILD PARTS** added to the ranked-card table (rank 2, after the commodity card,
as in `NativeHudOverlay.defaultSources()`); **HGE CANDIDATES**, **SHIP BUILDS** and **SAVED ROUTES** added under
"Cards you ask for", titles from `gui.properties`. The cards of slices 2–6 (engineering plan, engineers, power
targets, favourites) are added when they are built, with their real titles and ranks.

**Home launch block (English):** "New in V2.0: Elite Intel + FrameShift Command", under the hero image. Lists only
the built features (ship builds, HGE search, saved routes, voice control); add engineering and saved places if
slices 2–6 ship. Titles: **Elite Intel 2.0**, **FrameShift Command 2.0.0** (Krondor, 2026-12-02); the English Home title is now
`Elite Intel 2.0`. Still owed on Home: the hero image (`V1.2.png`) for 2.0, in the FrameShift theme, and the block
in the five other languages.

---

## Before launch, per page

- **Phrases of commands not built yet are guesses.** The Tactical HUD, Engineering and Saved Places pages quote
  phrases ("hide the FrameShift HUD", "engineer build 2", "navigate to power target 4", "take me there") that have no
  aliases yet. When each slice is built, copy the real first aliases from `ai_action_aliases.properties` into the
  page.
- **Re-read each page against its live test.** Where a slice changes in the build, the page follows the code.
- **Part and material names:** the pages make no promise about their language until the localization retrofit
  (plan, "Languages") is done.
- **The FrameShift pages list** in `FrameShift-Voice-Control` is copied from `frameshift-command/src/lib/elite-intel.ts`.
  Check it again before launch.
- If a slice is not built by launch, take its part off the site, or mark it as coming.

---

## Existing pages still to update

| Page | Change |
|---|---|
| `AllCommands` | A FrameShift Command section with the phrases, noting they exist only while FrameShift is connected. |
| `Navigation-Assistance` | Carrier and neutron routes: routes saved in FrameShift can be flown too. |
| `Privacy` | The connection stays on the computer (`127.0.0.1`). FrameShift's online providers are FrameShift's consent, not ours. |
| `Installation` | Optional last step: install FrameShift Command, link to `FrameShift-Command`. |

---

## Screenshots

Same conventions as `SCREENSHOTS.md`: window only, PNG, 1720×1080 for app windows, English, a game session loaded,
API keys blanked, overlay shots in the **whole cockpit frame**. Elite Intel shots in the **FrameShift** theme from
now on. Every file below is already referenced by a page, so it shows as a broken image until it exists.

| File | Page | What to capture |
|---|---|---|
| `fsc-and-ei-side-by-side.png` | FrameShift-Command | Both windows on one screen, Elite Intel in the FrameShift theme. The launch image. |
| `fsc-dashboard.png` | FrameShift-Command | FrameShift's Dashboard with a live session: commander, current system, station panels. |
| `fsc-settings-elite-intel.png` | FrameShift-Command | FrameShift **Settings → Integrations → Elite Intel**, connection on, **Connected** showing. |
| `fsc-materials-tab.png` | FrameShift-Voice-Control | FrameShift's Materials page on the Manufactured tab. |
| `fsc-tactical-hud.png` | FrameShift-Voice-Control | FrameShift's Tactical HUD in game, full frame. |
| `fsc-hge-finder.png` | FrameShift-HGE-Search | FrameShift's HGE Finder after a voice search, results listed. |
| `ei-overlay-hge-candidates.png` | FrameShift-HGE-Search | The HGE candidates card, full frame. |
| `fsc-ship-builds.png` | FrameShift-Ship-Builds | Ships & Builds, Saved Builds, two or more builds for one hull. |
| `ei-overlay-ship-builds.png` | FrameShift-Ship-Builds | The numbered builds card, full frame. |
| `ei-overlay-build-parts.png` | FrameShift-Ship-Builds | The shopping list with two stops and one part no stop sells, full frame. |
| `ei-overlay-build-engineering.png` | FrameShift-Engineering | The engineering card with two engineers and a short material. Once slice 2 is built. |
| `fsc-route-planner.png` | FrameShift-Saved-Routes | The Route Planner's saved routes, one carrier and one neutron. |
| `ei-overlay-fsc-routes.png` | FrameShift-Saved-Routes | The FrameShift routes card, full frame. |
| `theme-frameshift.png` | UI-Color-Themes | Elite Intel in the FrameShift theme, as the other `theme-*.png`. |
| `site-preview.png` (retake) | every page's `og:image` | The home page in the new colours: a headless-browser capture of `index.html` at 1335×846, after the home page and its hero image are updated. |

---

## Order of work

1. ~~Theme.~~ ~~Section and seven English pages.~~ ~~Color Themes.~~
2. Review by Krondor and Dominik.
3. ~~Home launch block.~~ The other existing pages above, and the Home hero for V2.0.
4. Screenshots as each feature passes its live test. `site-preview.png` last.
5. Pages for slices 1–6 corrected against the code as each slice is built.
6. Translations into fr, es, de, uk, ru, `_Nav.md` labels included, once the English is final. Until then those
   locales show the English labels and link to the English pages.
7. `node build.js`, `check_docs.py`, delete this file.
