# FrameShift Command: Ship Builds

You plan a ship in [FrameShift Command](FrameShift-Command)'s **Ships & Builds** and save it. Then you need the parts.
VEGA asks FrameShift Command what is still missing, finds where to buy it, plots the route and keeps a shopping list
on the overlay, crossing parts off as you buy them.

![FrameShift Command, Ships & Builds, Saved Builds](images/fsc-ship-builds.png)

---

## Pick a build

| Say | What happens |
|---|---|
| *"Show my ship builds"* | Your saved builds on the overlay, numbered. Builds made from the ship you are flying come first. |
| *"Get parts for build 2"*, *"where can I buy the modules for build 2?"* | Shops for build 2. |
| *"Get parts for this ship"*, *"what modules is this ship still missing?"* | Shops for the build you made from the ship you are flying. With several builds for this hull, they go on the numbered card for you to pick from. |
| *"Next page"*, *"previous page"* | Turns the card. |
| *"Close the builds list"* | Puts the card away. The numbers still work. |

Builds are picked by number, not by name. Two builds for one hull are normal ("Anaconda core mining", "Anaconda
laser mining"), and a number is never misheard.

![Ship builds on the overlay](images/ei-overlay-ship-builds.png)

Only builds you **saved** count. An unsaved draft in the Build Planner is not touched.

---

## What VEGA works out

FrameShift Command compares the build with the ship it was made from, or with the ship you are flying, and sorts each
part into one of three:

- **To buy:** not fitted, and not in storage.
- **In storage:** you own it already. VEGA tells you, and does not send you shopping for it.
- **Engineering only:** fitted, but not yet engineered as the build asks. See [Engineering](FrameShift-Engineering).

Then VEGA finds the shops, for the ship you are flying now: its landing pad and its jump range. You do not have to fly
the ship the parts are for. Buy and store a module where it is sold, then transfer it to your ship or your carrier.

She plans up to three stops, in this order:

1. **Pledged to a power?** That power's nearest stronghold carrier, if it is within six jumps.
2. **Elite in any rank?** Jameson Memorial in Shinrarta Dezhra, if it is within six jumps.
3. **Then** the stations with the most of the remaining parts, within 500 light years, nearest first. Only
   stations with outfitting data from the last seven days count.

---

## What you hear and see

One summary: how many parts, what they cost in all (and your balance, when it is short), the first stop and how
many parts it has, how many more stops, and anything no stop sells. Then the parts already in storage, the modules
that need engineering only, and that you need the hull first if you own none.

VEGA plots the route to the first stop and sets a reminder for outfitting there.

The shopping list goes on the overlay: each stop, the parts to buy there, then the parts no stop sells. It shows
while you are heading for a stop, or are in a stop's system, so it does not hide your other cards the rest of the
time.

![Shopping list on the overlay](images/ei-overlay-build-parts.png)

**Buy a part, and it comes off the list**, whether you fit it or store it, even while the card is hidden. Nothing to
say.

To see what is left, ask for the build's parts again: that also makes a fresh list. *"Clear the shopping list"* drops
it.

Then engineer it: *"engineer build 2"*. See [Engineering](FrameShift-Engineering).

---

## Guardian and Powerplay modules

- **Guardian** modules have to be unlocked first, at a Guardian Technology Broker. Once unlocked, they are sold at
  stronghold carriers, at Jameson Memorial, and at stations with a Guardian broker. Elite Intel cannot tell whether
  you unlocked one, so VEGA reminds you.
- **Powerplay** modules are sold only at that power's stronghold carriers, to commanders pledged to it with enough
  merits. VEGA says the purchase depends on your Powerplay rank.

---

## When it does not work

| You hear | What to do |
|---|---|
| FrameShift is following a different commander | Load the same commander in both apps. |
| There are no saved ship builds in FrameShift | Make one in **Ships & Builds** and save it. |
| FrameShift has no build for this ship | FrameShift Command opens its Build Planner, ready to start one. |
| FrameShift has no recorded loadout for this ship yet | Board the ship, or open its outfitting, so the journal records it. |
| FrameShift cannot read that build | Open it in **Ships & Builds**: something in it no longer fits the catalogue. |
| FrameShift has not loaded the journal yet | Wait for FrameShift Command to finish reading your journals. |
| FrameShift is showing simulated data | FrameShift Command is in its simulated replay. Reconnect your journal folder there. |
| Nothing is left to buy | You have every part. VEGA still tells you what is in storage and what needs engineering. |
| You do not own this hull yet | Buy the ship at a shipyard first. The parts can wait in storage. |
| FrameShift did not answer, or is not connected | See [With Elite Intel](FrameShift-Elite-Intel#when-it-does-not-work). |
