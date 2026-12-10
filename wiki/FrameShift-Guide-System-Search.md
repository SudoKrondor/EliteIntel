# FrameShift Command: System Search, HGE Finder and Galaxy Map

These three pages sit under **GALAXY INTELLIGENCE** and **UTILITIES** in [FrameShift Command](FrameShift-Command)'s
menu. **System Search** finds systems, stations, services and module sellers around a system you choose. **HGE
Finder** shows high grade emissions in your current system and predicts where to look for a chosen material.
**Galaxy Map** is a list of the systems you have visited.

---

## Online lookups

Both search pages use community data. Each service has its own switch, and both are off until you turn them on:

- **Settings → Providers & Privacy → EDSM → Allow EDSM system lookups**: exact system names, and the details of a
  selected system (overview, stations, factions, bodies).
- **Settings → Providers & Privacy → Spansh → Allow Spansh nearby searches**: nearby system and station searches
  with all filters, module sellers, and the HGE candidate search.

Only the system names, radius and filters you search with are sent. Your journal and commander name never are. With
both switches off, System Search still works on the systems you have visited and the places you saved. Community data
can be days old: each result shows where it came from and how old it is.

> Turning on Spansh also starts an automatic HGE search after each jump, at the HGE Finder's range.

---

## System Search

Pick what you are looking for in the **Search mode** dropdown: **Systems**, **Stations & Services**, **Outfitting**
or **Saved Destinations**.

![FrameShift Command, System Search, a selected system](images/fsc-guide-system-search.png)

### Find systems or stations

1. Leave **Reference system** blank to search around your current system, or type another.
2. Choose a **Search radius**: 10, 25, 50 or 100 LY.
3. Narrow it down with **Allegiance**, **Economy**, **Landing pad** and the services menu. In that menu, **Match**
   decides whether one station must have **ALL services at one station**, or any of them will do.
4. For more, open **Advanced Filters**: **System Power presence**, **Government**, **Security**, population, **Permit
   requirement**, **Faction state** and **Exclude planetary ports (known records only)**. Close with **Apply Filters**.
5. Press **Search Systems** (or **Search Stations** in **Stations & Services** mode).

To find one system by name, type its exact name in **Search systems (exact name with EDSM)**. It is not a
partial-name search. **Local / saved records only** searches without going online. **Refresh** runs the last search
again; **Clear filters** starts over.

**Search Results** shows 20 rows at a time; **Sort by** sorts them by distance, name or population. Spansh answers in
pages of up to 50 reports: **Next 50** and **Previous 50** load more. Filters and sorting apply within the page you
loaded, not across the whole galaxy, and a system with an unknown value never matches a filter. With EDSM only,
**Stations & Services** covers the stations of the reference system alone.

### Read a system

Click a result. The right side fills with the system's **System Overview**, **Stations & Services**, **Local Factions
(BGS)** and **Bodies & Exploration**, then **Quick Links / Nearby Support**: the **Closest known engineer**, and tiles
for a material trader, a technology broker and outfitting, which open a known station or search for one. Click any
panel item for its details:

- A station: **Open Commodities Here**, **Open Outfitting Search**, **Add Destination / Route**.
- A faction: **Check HGE Potential** opens the HGE Finder on the material that faction's state and allegiance give.
- A body: **Open in Mining**, or **Engineering Materials** to see a material on the
  [Materials](FrameShift-Guide-Materials-Engineering) page.

The bar at the bottom has **Copy for Galaxy Map** (paste the name into the game's galaxy map search), **Open
Commodities**, **Add to Route** and **Bookmark System**.

### Find the nearest seller of a module

1. Choose **Outfitting** mode.
2. Search the catalogue (**Search modules…**) or filter by **Category**, **Size** and **Rating**. Tick **Large landing
   pad only** if you fly a large ship.
3. On the module, press **Find nearest**. It finds the nearest station reported to sell it, within the toolbar's
   radius. **Search next 50 reports** looks further down the list.
4. **Copy System** copies the system name; **Station details** shows the station.

This needs **Allow Spansh nearby searches**. **Reset search scope** clears the filters. The
[Build Planner](FrameShift-Guide-Ships-Builds) sends you here with the module already chosen.

### Saved Destinations and the itinerary

The star on a system or station bookmarks it. **Saved Destinations** mode lists your bookmarks, with **Filter saved
destinations** to find one. Each has a **Local note** (up to 500 characters, saved as you type), **Add to Route** and
**Remove**.

**Add to Route** puts a place on the **Local Destination Itinerary**, a list of up to 20 stops. **Order by Travel
Distance** puts them in a sensible order. It is a plan for you to read: it does not set a route in the game.

Bookmarks, notes, the itinerary and your last filters are kept for each commander.

---

## HGE Finder

### Confirmed in current system

When the game journal records a high grade emission in the system you are in, a card shows it under **Confirmed in
current system**: its threat, the faction that spawned it, and how long it has left. The material is unknown until you
drop in. Click the card for the details. Tick **Include expired observations** to see ones that have run out. This
part works offline. A jump clears it.

### Find candidate systems

1. Switch on **Allow Spansh nearby searches**. Without it, **Search** stays greyed out.
2. Choose the **Desired material**: one of the eight high grade emission materials.
3. Leave **Reference system** blank to follow your current system, or type one. The crosshair button (**Follow current
   journal system**) goes back to your current system.
4. Choose the **Radius**: 100, 250, 500, 1,000 or 5,000 LY.
5. Choose the **Suggested state**. It lists only the faction states that give that material, and the allegiance is
   set by the material.
6. Under **Additional filters**, **Exclude permit systems** is on from the start.
7. Press **Search**.

![FrameShift Command, HGE Finder, predicted candidate systems](images/fsc-guide-hge-candidates.png)

**Predicted candidate systems** shows four cards at a time: the system, its distance, the faction that matches and how
old the report is. **Sort by** offers **Nearby & recent** (the default: close and freshly reported), **Distance** or
**Observation age**. **Next provider page** loads the next 50 reports. If you change a filter, press **Search** again.

On a card, **Copy System** copies the name for the in-game galaxy map. **View Details** shows the matching factions
with their influence, the population and whether a permit is needed, with **Open System Search** to read the system.

Fly there and look for the signal sources. A candidate is a faction match, not a sighting: **Faction conditions
suggest candidates; no HGE or drop guarantee.** States can change at the next tick. The **Prediction rules & sources**
panel at the bottom lists which state and allegiance give which material.

---

## Galaxy Map

Despite its name, this page is not a map. It is a list of the systems your game journal has recorded you visiting,
each with its x / y / z coordinates, a **Copy System** button and **Search markets here**, which opens
[Commodities](FrameShift-Guide-Trade) with that system as the reference. There is no search, filter or sort. It works
offline.

---

## With Elite Intel

Ask VEGA for a high grade emission material, and FrameShift Command runs the search on its HGE Finder while the systems
go on Elite Intel's overlay, numbered, ready to fly to. See [HGE Search](FrameShift-HGE-Search). You can open any of
these pages by voice: see [Voice Control](FrameShift-Voice-Control).
