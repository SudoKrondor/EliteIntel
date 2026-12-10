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
- **Only the pages where the apps integrate.** No pages for FrameShift's own workspaces. *(Superseded 2026-12-09:
  Dominik agreed that we host a full user guide for FrameShift Command.)*
- **FrameShift's app icon** (`frameshift-command/src-tauri/icons/icon.png`) is used, with its dark backdrop made
  transparent: `images/frameshift-command.png`. Dominik may later give us a shape that suits the site theme.
- **Reviewers: Krondor and Dominik.** A two-way collaboration: Dominik is a contributor on Elite Intel, Krondor on
  FrameShift.

---

## 2026-12-09: integration pages brought up to the built code, user guide added

Dominik has no website, and agreed that we host instructions for FrameShift Command itself, not only the
integration. The section now has two groups (`build.js` SECTIONS):

**About FrameShift Command** (`FrameShift-Command`) and 12 guide pages `FrameShift-Guide-*`: Getting Started,
Dashboard, System Search & HGE Finder (+ Galaxy Map), Materials & Engineering, Ships & Builds, Trade & Market Alerts
(+ Missions), Mining & Combat, Explorer & Exobiology, Route Planner & Carrier, Powerplay, Tactical HUD (+ other
overlays), Settings & Privacy (+ voice, AI Search, what leaves the computer). Written from the code of FrameShift
`2.0.0` at `b4e5db6`, with labels from `src/localization/locales/en-GB`. Only what works in the code is documented.

**With Elite Intel** (`FrameShift-Elite-Intel`, new hub: connect, one voice for both apps, every command, languages,
troubleshooting) and the six integration pages, rewritten against Elite Intel `V2.0` (`5bcf7883d`) and its EN aliases:

| Page | Sidebar label | State in the apps |
|---|---|---|
| `FrameShift-Voice-Control` | Voice Control | Pages, tabs, Tactical HUD on/off: built |
| `FrameShift-HGE-Search` | HGE Search | Built |
| `FrameShift-Ship-Builds` | Build Parts | Built |
| `FrameShift-Engineering` | Build Engineering | Slices 2 and 3: built |
| `FrameShift-Saved-Routes` | Saved Routes | Built |
| `FrameShift-Saved-Places` | Alerts & Powerplay | Slices 4 and 5: built. Favourites (slice 6) shelved, taken off the page |

All built, none tested live with both apps yet. Shared "next page" / "previous page" and "navigate to number N" are
on the pages. Also updated: AllCommands (FrameShift section), UI-HUD-Overlay (BUILD ENGINEERING rank 2, ENGINEERS,
POWERPLAY TARGETS), Privacy, Installation, Navigation-Assistance, English `_Home.md` together bullets.

### Still to do

- Re-read the integration pages after each live test.
- Translations: done 2026-12-09 for de, fr, es, ru, uk (all 20 pages, `_Nav.md`, `_Home.md` together_1/3, and the
  FrameShift parts of AllCommands, UI-HUD-Overlay, Privacy, Installation, Navigation-Assistance, UI-Color-Themes).
  Voice phrases from each language's alias bundle, VEGA's lines from its responses bundle, FrameShift labels from
  its own catalogue (uk keeps them in English: FrameShift has no Ukrainian UI). Every cross-page anchor resolves.
  Redo the translated pages whenever the English changes after a live test.
- Screenshots (below).

### For Dominik (found while writing the guide; none of it is on the site)

- **Tactical HUD runtime:** bundled only in the Preview packages (`tauri.preview.conf.json`). A standard build shows
  "Runtime not bundled". The guide assumes it ships in 2.0.0.
- **Spansh:** with it on, an HGE search still runs after every jump, but nothing shows the results (the Dashboard pane
  is not rendered). The Spansh setting text still promises it.
- **Market Alerts:** the page says popups "follow Settings → Arrival alerts"; that switch does not exist, so alert
  popups cannot be turned off separately. A new alert's price starts at 0.
- **Linux:** the in-app update check is on, but no Linux update files are published. Navigation HUD controls are all
  greyed out, with the header "Available in the desktop application". The carrier overlay says "Windows app" but
  works on Linux. Build Information says "Windows native backend" on Linux.
- **Tactical HUD setup steps** still say to press Start (the switch starts it) and "choose SteamVR or Automatic" (no
  option is called SteamVR).
- **Materials → Traders** says "Enable Spansh system-name sharing in Settings"; the switch is **Allow Spansh nearby
  searches**.
- **Mining → Rhino → Prospect Locations** is always empty. **Galaxy Map** is a list of visited systems.
- Navigation alert switches are stored but have no UI. The Powerplay Vulnerability filter is always "Unavailable".
- Hard-coded English: Elite Intel status labels, AI quick prompts, carrier countdown status, Missions empty state,
  game-overlay position/size options.
- Docs in his repo that are outdated: `USER-GUIDE.md`, `KNOWN-LIMITATIONS.md` (0.2.7), `NAVIGATION.md`,
  `local-ai-voices.md` (says speech is English only).

---

## Screenshots

Same conventions as `SCREENSHOTS.md`: window only, PNG, 1720×1080 for app windows, English, a game session loaded,
API keys blanked, overlay shots in the **whole cockpit frame**. Elite Intel shots in the **FrameShift** theme. Every
file below is referenced by a page, so it shows as a broken image until it exists. Krondor re-cuts all of them close
to release, once the UI stops changing.

| File | Page | What to capture |
|---|---|---|
| `fsc-and-ei-side-by-side.png` | FrameShift-Elite-Intel | Both windows on one screen, Elite Intel in the FrameShift theme. |
| `fsc-dashboard.png` | FrameShift-Command | FrameShift's Dashboard with a live session. |
| `fsc-settings-elite-intel.png` | FrameShift-Elite-Intel | **Settings → Integrations → Elite Intel**, connection on, **Connected**. |
| `fsc-materials-tab.png` | FrameShift-Voice-Control | Materials on the Manufactured tab. |
| `fsc-tactical-hud.png` | FrameShift-Voice-Control | The Tactical HUD in game, full frame. |
| `fsc-hge-finder.png` | FrameShift-HGE-Search | HGE Finder after a voice search, results listed. |
| `ei-overlay-hge-candidates.png` | FrameShift-HGE-Search | The HGE CANDIDATES card, full frame. |
| `fsc-ship-builds.png` | FrameShift-Ship-Builds | Saved Builds, two or more builds for one hull. |
| `ei-overlay-ship-builds.png` | FrameShift-Ship-Builds | The SHIP BUILDS card, full frame. |
| `ei-overlay-build-parts.png` | FrameShift-Ship-Builds | BUILD PARTS with two stops and one part no stop sells. |
| `ei-overlay-build-engineering.png` | FrameShift-Engineering | BUILD ENGINEERING with two engineers and a short material. |
| `fsc-route-planner.png` | FrameShift-Saved-Routes | Route Planner's saved routes, one carrier and one neutron. |
| `ei-overlay-fsc-routes.png` | FrameShift-Saved-Routes | The SAVED ROUTES card, full frame. |
| `fsc-guide-welcome.png` | Guide: Getting Started | First-run welcome card, **Journal folder detected on this computer.**, **Import detected journals**. |
| `fsc-guide-dashboard.png` | Guide: Dashboard | Whole Dashboard while docked, station services, Current System Discoveries filled. |
| `fsc-guide-system-search.png` | Guide: System Search | Systems mode, a result selected, the system panels on the right. |
| `fsc-guide-hge-candidates.png` | Guide: System Search | HGE Finder after a search, predicted candidate cards. |
| `fsc-guide-materials.png` | Guide: Materials | Inventory with a material's dialog open on Best locations. |
| `fsc-guide-engineering-planner.png` | Guide: Materials | Engineering Planner with the blueprint planner filled, combined material budget. |
| `fsc-guide-build-planner.png` | Guide: Ships & Builds | Build Planner with Module Configuration open on a slot. |
| `fsc-guide-saved-builds.png` | Guide: Ships & Builds | Saved Builds with Compare With chosen. |
| `fsc-guide-commodities-search.png` | Guide: Trade | Commodities, Sell tab, with results. |
| `fsc-guide-market-alerts.png` | Guide: Trade | One alert with a price set and **Scheduled checks** ticked. |
| `fsc-guide-live-mining.png` | Guide: Mining & Combat | Live Mining in a session, a prospected asteroid shown. |
| `fsc-guide-live-combat.png` | Guide: Mining & Combat | Live Combat with a scanned target. |
| `fsc-guide-explorer-overview.png` | Guide: Explorer | Overview in a system with biological signals. |
| `fsc-guide-exobiology.png` | Guide: Explorer | Exobiology tab with a tracked species and samples. |
| `fsc-guide-route-planner.png` | Guide: Route Planner | Tracking a route: Saved routes, NEXT SYSTEM, Route stops. |
| `fsc-guide-carrier-overlay.png` | Guide: Route Planner | Carrier jump countdown overlay over the game, **Show services** on. |
| `fsc-guide-powerplay-targets.png` | Guide: Powerplay | Targets tab, a saved target with **My priority** and **My target notes**. |
| `fsc-guide-tactical-hud.png` | Guide: Tactical HUD | Live Tactical HUD over the cockpit, Mining layout. |
| `theme-frameshift.png` | UI-Color-Themes | Elite Intel in the FrameShift theme. |
| `site-preview.png` (retake) | every page's `og:image` | Home page, headless capture at 1335×846, last. |

---

## Order of work

1. ~~Theme, section, pages, Color Themes, Home launch block, existing pages.~~ ~~User guide.~~
2. Review by Krondor and Dominik. Send Dominik the list above.
3. Screenshots, close to release.
4. Pages corrected against each live test.
5. ~~Translations.~~ Re-translate what changes after the live tests.
6. `node build.js`, delete this file.
