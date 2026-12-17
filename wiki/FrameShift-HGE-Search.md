# FrameShift Command: HGE Search

High grade emissions (HGE) are where the rarest manufactured materials drop. Which material a system's HGEs give
depends on its faction state and allegiance. [FrameShift Command](FrameShift-Command)'s **HGE Finder** knows those
rules. Ask by voice, and VEGA puts the systems it finds on Elite Intel's overlay, ready to fly to.

---

## Ask for a material

- *"Use FrameShift to find pharmaceutical isolators."*
- *"Use FrameShift to find military grade alloys within 200 light years."*
- *"Find HGE for proto heat radiators in FrameShift."*
- *"Search FrameShift for imperial shielding."*

VEGA says she is asking FrameShift Command. FrameShift Command runs the search on its HGE Finder page, where you see
it as if you had typed it in. It can take up to half a minute, because FrameShift Command asks Spansh at a polite
pace.

![FrameShift Command HGE Finder](images/fsc-hge-finder.png)

The materials FrameShift Command searches for:

- Imperial Shielding
- Core Dynamics Composites
- Proto Heat Radiators
- Proto Radiolic Alloys
- Improvised Components
- Pharmaceutical Isolators
- Military Grade Alloys
- Military Supercapacitors

**Range.** FrameShift Command searches within 100, 250, 500, 1,000 or 5,000 light years. Name a range, and it
searches the smallest of those that covers it, and VEGA keeps only the systems within the range you named. Name
none, and FrameShift Command uses the range set on its HGE Finder page.

---

## Pick a system

VEGA does not read the list aloud: a run of star names is noise. She says the range she searched, and puts the
systems on the overlay, numbered, eight to a page, in the order FrameShift Command lists them, each with its
distance. The material is named on the card as your game names it.

![HGE candidates on the overlay](images/ei-overlay-hge-candidates.png)

| Say | What happens |
|---|---|
| *"Navigate to candidate 3"*, or *"navigate to number 3"* | Plots the route to system 3. |
| *"Next page"*, *"previous page"* | Turns the page. |
| *"Close the candidate list"* | Puts the card away. The numbers still work. |
| *"Show the HGE list"*, *"show FrameShift results"* | Brings the card back. |

The list stays until your next search replaces it, even when the card closes by itself after two minutes.

If the overlay is off, the systems are still on FrameShift Command's HGE Finder page, and VEGA says so.

> A predicted HGE is a likely place, not a promise. The faction state that makes it can change at the next tick.

---

## When it does not work

| You hear | What to do |
|---|---|
| FrameShift found no candidate systems | Ask again with a larger range. |
| FrameShift has its Spansh searches turned off | Switch on Spansh in FrameShift Command's **Settings → Providers & Privacy**. |
| FrameShift does not know where we are yet | Let FrameShift Command catch up with the journal: jump once, or reload the game. |
| FrameShift cannot search for that material | It is not one of the materials above. |
| FrameShift could not run the search | FrameShift Command refused. It says why on its HGE Finder page. |
| FrameShift did not answer, or is not connected | See [With Elite Intel](FrameShift-Elite-Intel#when-it-does-not-work). |
