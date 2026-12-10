# FrameShift Command: Trade, Market Alerts and Missions

[FrameShift Command](FrameShift-Command) finds where to buy and sell a commodity, plans one-commodity trade routes,
values your cargo, watches the markets for a price you want, and keeps track of your accepted missions.

---

## Commodities

The **Commodities** page has four tabs: **Buy**, **Sell**, **Trade Routes** and **My Cargo**. The search toolbar at the
top is shared by all of them.

![Commodities page with Sell search results](images/fsc-guide-commodities-search.png)

### Find a buyer or a seller

1. Open the **Buy** tab to find where to buy, or **Sell** to find where to sell.
2. Pick the **Commodity**. **Goods type** narrows the list to **Rare commodities** or **Standard commodities**.
3. Check the **Reference System**. It follows your current system as you jump, until you type one yourself. The
   magnifier button (**Use current journal system**) sets it back to following you.
4. Set **Search Radius** (25 to 500 LY), **Max market age** (1 to 720 hours) and **Cargo amount** in tonnes. Only
   markets with enough supply or demand for that amount are listed. On **Sell** you can also set **Minimum demand**.
5. **Large pads only** is on and **Planetary ports** is off at first. Change them to suit your ship.
6. Click **Search Markets**.

The results list the station, price, supply or demand, distance, landing pads and **Market age** (a green dot means
under an hour old, cyan under a day, amber older). **Copy System** copies the system name for the galaxy map. The
arrows page through the rows. **More reports** fetches the next page of reports from the provider.

When you are docked in the reference system, the station's own market, as the game recorded it, is merged in. A
newer reading of your own replaces an older community report.

### Plan a trade route

1. Open **Trade Routes**, pick the commodity and set the radius and **Cargo amount**.
2. Check **Buying budget Cr** (filled in from your credits) and set a **Minimum gross margin Cr**.
3. Click **Search Routes**. FrameShift Command searches for sellers, waits a couple of seconds, searches for buyers,
   and pairs them where your ship can land.
4. **Sort** the list by margin, margin per tonne, distance, fewest jumps or freshest reports.
5. Click a route to load it into the **Trade Route Planner** card. **Add to Route Planner** saves it (up to 20),
   **View Market Details** shows both markets, and **Copy Systems** copies both names. **Saved routes** lists the
   ones you saved: click one to load it, or **Remove** it.

FrameShift Command needs your cargo space, which it reads from the game journal: if it says the space is unknown,
load the game in that ship while FrameShift Command is running. Distances are straight
lines, and **Jump lower bound** is the fewest jumps your unboosted range allows, not a plotted route. Gross margin
leaves out running costs and the price drop when you sell a lot at once.

### My Cargo

**My Cargo** lists what is in your hold, with **Acquisition cost**, **Estimated sale revenue** and **Gross margin**.
**Find Best Buyers** switches to **Sell** and searches for that commodity. Mission cargo and stolen cargo are marked
and cannot be searched this way. The cost is shown only when FrameShift Command saw you buy all of it, so mined cargo
has none. The revenue is filled in once a **Sell** search has found a buyer with enough demand.

### The docked station

Under the tabs, **Docked Station Commodities** shows the station you are docked at and its market. Pick a commodity
there and click **Find Buyers**, **Find Cheapest Source** or **Search Trade Route** to search for it. If the station
has no market yet, open the station's Commodities screen in the game once.

### Where market data comes from

Market prices come from two community services. Expand the **Market source, consent & offline settings** panel below
the results to choose:

| **Provider** | What it does |
|---|---|
| **Automatic fallback** | Tries Spansh, then EDData, using only the ones you allowed. |
| **Spansh** or **EDData** | Uses only that service. |
| **Local journal only (offline)** | Shows only the market of the station you are docked at. |

- Spansh is switched on in **Settings → Providers & Privacy → Spansh** with **Allow Spansh nearby searches**.
- EDData is switched on here, on the Commodities page, with **Allow EDData queries (system and filters)**. It is not
  in Settings.
- Only the search itself is sent: system, commodity, radius and filters. Your journal and commander name are not.
- **Refresh** runs the search again without the stored results.

Community reports are incomplete and can be hours or days old: check the **Market age**, and the price in the game.
Fleet carrier markets are not included. You can run one search every two seconds. **My Cargo** and **Docked Station
Commodities** work without any online service.

### The question box

The **AI Search / Assistant** panel has a question box, such as "Where can I sell 120t of Platinum within 100 LY?".
This box is not AI. FrameShift Command picks out the commodity, buy or sell, the range and the tonnes, runs a normal
market search and lists up to three stations. Its replies are in English only.

**Ask configured AI** is the AI part: it sends your question to OpenAI. It works only once you have set up the
OpenAI assistant with your own key in **Settings → Providers & Privacy** (see
[Settings, Voice and Privacy](FrameShift-Guide-Settings)) and a search has returned results.

---

## Market Alerts

A market alert is a saved Commodities search that FrameShift Command runs again on a timer, and that tells you when
a market reaches your price.

![Market Alerts page with one alert](images/fsc-guide-market-alerts.png)

### Create an alert

1. On **Commodities**, set up a **Buy** or **Sell** search: commodity, reference system, radius, filters and **Cargo
   amount**. On **Market Alerts**, **Create from Commodities search** takes you there.
2. Expand **Market source, consent & offline settings** and click **Save search alert**.
3. Open **Market Alerts**. The new alert is there, switched off.
4. Set **Price Cr/t**. A Buy alert matches **Buy at or below** that price, a Sell alert **Sell at or above** it. The
   price starts at 0, so set it first: a Sell alert at 0 matches every buyer.
5. Check **Minimum supply t** (Buy) or **Minimum demand t** (Sell). It starts at your cargo amount.
6. Pick a **Check interval**: 5, 15, 30 or 60 minutes.
7. Tick **Scheduled checks** to switch the alert on. Untick it to stop the alert.

You can rename an alert, and keep up to 30 per commander. **Check now** runs it at once, **Open search** opens the
search on Commodities, and **Remove** deletes it. Each alert shows when it was last checked and how many markets
matched.

### How checks run

Checks run only while FrameShift Command is open: close it, and nothing is checked. It runs at most one alert every
30 seconds, so with many alerts the checks can come later than the intervals you chose. An alert uses the same market
sources as Commodities, so it needs Spansh or EDData switched on. An alert saved with **Local journal only
(offline)** never finds anything.

### The pop-up

When the list of matching markets changes, a **New market report** pop-up appears in FrameShift Command for a few
seconds. It names the alert, the station and system, and the reported price. **View saved alerts** opens the page.
Pop-ups appear while the alert is switched on. **Check now** updates the alert without a pop-up.

A report can be delayed, so a match is not a guaranteed current price. Check it in the game before you fly.

---

## Missions

The **Missions** page lists the missions you have accepted, from the game journal. Missions on offer at a mission
board are not in the journal, so they do not appear.

### Mission Log

- **Search missions…** searches every field. **Destination** or **Type** groups the list.
- **Include history** adds completed, failed and abandoned missions.
- Each mission shows its faction, destination, reward, expiry and status. A mission past its deadline stays
  **Active** and is marked **Past expiry; awaiting game status** until the game reports how it ended.

### Destination planner

Expand **Destination planner** to order your mission stops.

1. Each destination of an active mission has a tick box. Untick the ones you want to leave out.
2. If a destination's position is unknown, click **Resolve missing coordinates via EDSM**. This needs **Allow EDSM
   system lookups** in **Settings → Providers & Privacy → EDSM**.
3. The planner lists the stops in order, with the distance from the previous one.

It orders up to 20 destinations by straight-line distance. It does not plot jumps, or check fuel, permits, cargo space
or deadlines: check those in the game.

---

## With Elite Intel

Elite Intel can open Commodities, its tabs, Missions and Market Alerts by voice: see
[Voice Control](FrameShift-Voice-Control). When an alert's pop-up names a station in another system, say
*"take me there"* and VEGA plots the route: see
[Take me there, after a market alert](FrameShift-Saved-Places#take-me-there-after-a-market-alert).
