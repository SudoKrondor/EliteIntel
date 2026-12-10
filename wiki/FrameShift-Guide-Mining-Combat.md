# FrameShift Command: Mining and Combat

[FrameShift Command](FrameShift-Command) has a live cockpit for each: **Mining** follows your prospector, refinery and
cargo, and **Combat Operations** follows your ship, your target and your bounties. Both work from the game journal
while you play. Mining can also search for places to mine.

---

## Mining

The **Mining** page has two views: **Live Mining** and **Locations & Searches**. It opens on Live Mining when you
have prospected recently, and remembers the view you used last.

### Live Mining

![Live Mining cockpit during a session](images/fsc-guide-live-mining.png)

The badge next to the heading shows whether the readings are live (**Live status**) or old (**Last reported ·
stale**). The panels show:

- **Current Prospected Asteroid**: the content (High, Medium or Low), what remains, a core (motherlode) if the
  prospector found one, and the ring's reserve level.
- **Prospector Readout**: the materials in the asteroid, in percent.
- **Limpets**: limpets in your hold, and an estimate of how many collectors are still working.
- **Refined Units & Cargo** and **Mining Session**: what you refined and collected this session, asteroids cracked,
  and the **Estimated refined value** in total and per hour.
- **Mining Loadout · Configured**, **Recent Mining Activity** and **Session history**.

A warning banner appears when the ship overheats or is in danger.

**Sessions.** With **Auto-start sessions** on (the default), a session starts by itself when you start mining. You
can also click **Start session**. **Stop** ends it, and **Reset session** starts a fresh one. A mining session also
ends when you leave the spot: jump, enter supercruise, launch an SRV or fighter, swap ships or log out. Past sessions
are listed under **Session history**.

**Price estimates.** The values are estimates, not credits earned. Expand **Price estimates · sources and manual
prices** to improve them:

- **Fetch nearby sell prices** looks up buyers within 100 LY with reports under a day old. It uses the same market
  services as the Commodities page (see [Trade](FrameShift-Guide-Trade#where-market-data-comes-from)) and runs only
  when you click it. **Stop lookup** cancels it.
- Or type your own price in Cr/t for a commodity and click **Save manual prices**. Clear a field to remove your price.

The collector count is a timed estimate. The game does not report heat in percent, refinery bin contents or
fragments, so FrameShift Command does not show them.

### Find a place to mine

**Locations & Searches** searches your own scans and the community's reports.

1. Choose **Asteroid Mining** or **Rhino Surface Mining**.
2. For asteroids, choose **Reported Sites** (hotspots you or others have scanned) or **Prospect Locations** (rings
   whose type can hold the commodity, still to be surveyed). For Rhino surface mining, use **Reported Sites**.
3. Pick the **Commodity** (asteroids) or **Resource coverage** (Rhino).
4. Leave **Reference system** blank to search around your current system, or type one. Set the **Search radius**
   (100 to 5,000 LY).
5. Narrow the search if you like: **Reserve** and **Ring type** (asteroids), **Source** (**Journal + community** or
   **Journal confirmed only**), **Observation age**, the minimum number of hotspots or sites, **Reference system
   only** and **Favorites only**. **Reset filters** clears them.
6. Click **Search Locations**.

The **Mining Locations** table can be sorted by distance, freshness, reserve level or reported count. **View
Details** shows a location, where you can **Copy System**, **Add to Favorites**, or open the Commodities sell search.

Things to know:

- Community searches use Spansh: switch on **Allow Spansh nearby searches** in **Settings → Providers & Privacy →
  Spansh**. Without it, only your own journal scans are searched.
- A hotspot count does not tell you whether hotspots overlap, or what the yield is. A prospect ring is a candidate,
  not a confirmed hotspot.
- Rhino sites are counted per body. FrameShift Command cannot tell which resource a site holds, or where on the body
  it is.
- Community reports can be stale or incomplete. A place missing from the list is not proof that nothing is there.

### Sell what you mined

At the bottom of **Locations & Searches**, **Sell Mining Resources** has a **Sell commodity** picker and **Open
Commodities → Sell**, which runs a sell search for it on the Commodities page. The Commodities page also has a
**Mining → Sell Resources** panel that estimates your revenue from the buyers found.

---

## Combat Operations

**Combat Operations** has four tabs:

| Tab | What it shows |
|---|---|
| **Live Combat** | Your ship, the target you scanned last, this session's totals and recent events. |
| **Targets** | The pilots you scanned recently. |
| **Bounties** | The session's totals, and **Awards & Redemptions**: bounties and combat bonds awarded and cashed in. |
| **History** | **Completed Combat Sessions** with their totals, and **Recorded Operations History**. |

![Live Combat tab](images/fsc-guide-live-combat.png)

On **Live Combat**, **My Ship — Combat Status** sits across the top: hull, shields, hardpoints, fire group, power
distributor pips, fuel, cargo, flight assist, silent running, mass lock and heat, with your weapons and their
ammunition. A banner warns you, for example **UNDER ATTACK**, **SHIELDS DOWN** or **INTERDICTION REPORTED**. Below,
**Current Scanned Target** shows the pilot, rank, legal status, faction and bounty.

These are the last values the game reported. Ammunition does not count down as you fire, shield charge in percent is
not available, and the pips show where you put power, not what is left in the capacitor.

**Sessions.** A combat session starts by itself on combat activity (or click **Start session**). It keeps its totals
through supercruise, docking and jumps, and ends when you log out, change ship or lose your ship, or click **Stop**.
**Reset session** files the current session in **History** and starts a fresh one. Bounty and bond awards are
counted as awards, not as kills.

**Arrange the panels.** Click **Arrange panels**, then drag a panel by its handle or use its arrow buttons. Click
**Done arranging** when you are finished. **Reset panel order** puts them back. The order is kept for each commander.

Combat Operations needs no online service.

---

## Cockpit settings and voice alerts

Each cockpit has its own **Cockpit settings** (in the toolbar), so mining and combat are set up separately:

- **Auto-start sessions**: start a session on mining or combat activity. On at first.
- **Live notifications**: show the cockpit's alerts as pop-ups. Off at first.
- **Eligible voice announcements**: speak the cockpit's alerts. Off at first.
- **Show value estimates**, **Compact density**, **Recent history** (how many events to keep), and switches to hide
  panels you do not use.
- Mining only: **Total collector capacity override** and **Collector lifetime override (seconds)**, to correct the
  collector estimate for your limpet controllers.

Voice alerts need two more switches, in **Settings → Voice Announcements**: voice announcements must be on, with
**Live mining cockpit alerts (opt-in)** or **Combat cockpit alerts (opt-in)**. Mining alerts cover a good prospector
reading, a motherlode, cargo filling up or full, and heat. Combat alerts cover hull damage, shields down and back,
attacks, interdictions, a lost fighter, and bounties and bonds awarded. Each alert waits a while before it repeats.

The Tactical HUD shows mining and combat information over the game itself: see
[Tactical HUD](FrameShift-Guide-Tactical-HUD).

---

## With Elite Intel

Elite Intel can open Mining and Combat Operations by voice, and switch the Tactical HUD on or off: see
[Voice Control](FrameShift-Voice-Control). With **Speak through Elite Intel** on, VEGA speaks the cockpit alerts:
see [One voice for both apps](FrameShift-Elite-Intel#one-voice-for-both-apps).
