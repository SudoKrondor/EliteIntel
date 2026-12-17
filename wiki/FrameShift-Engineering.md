# FrameShift Command: Engineering

[FrameShift Command](FrameShift-Command) knows the blueprints, the engineers, where they work, which ones you have
unlocked, and the materials you hold. Ask by voice, and VEGA turns that into a trip: which engineer first, what to
craft there, and which materials you are still short of.

---

## Engineer a saved build

The step after [buying the parts](FrameShift-Ship-Builds): your build asks for engineering that your modules do not
have yet.

| Say | What happens |
|---|---|
| *"Engineer build 2"*, *"which engineers do I need for build 2?"* | The engineering plan for build 2 from your [builds list](FrameShift-Ship-Builds#pick-a-build). |
| *"What engineering is left on this ship?"*, *"use FrameShift to engineer this ship"* | The plan for the build made from the ship you are flying. With several builds for this hull, they go on the numbered card for you to pick from. |
| *"Find a trader for my engineering materials"* | Plots to the nearest material trader for the trades the plan suggests. |
| *"Clear the engineering plan"* | Drops the plan. |

FrameShift Command opens its **Engineering Planner** while it answers. It only reads: it pins no blueprint and
changes nothing.

### What FrameShift Command works out

It compares the build with the ship it was made from, or with the ship you are flying. A module is left out when the
same module in that slot already has the blueprint, at the grade or higher, with the experimental effect when the
build asks for one. For every module that is left, it picks the engineer: one who offers that module at that grade,
the ones you have unlocked first, then the nearest.

### What you hear and see

VEGA says how many modules need work, at how many engineers, and the first stop: the nearest engineer you have
unlocked who has work for you, with how many modules there. Then, where they apply:

- that engineers the plan needs are still locked, and that **Engineering → Unlock Tree** in FrameShift Command shows
  how to unlock them (*"open the unlock tree in FrameShift"*);
- a module no engineer can take to the grade the build asks;
- how many materials you are short of, and how many of them a trade covers.

She plots the route to the first stop and sets a reminder there with the blueprints and grades to craft.

The plan goes on the overlay as **BUILD ENGINEERING**: a heading for each engineer with their system, the modules
to craft there with blueprint and grade, then the modules no engineer can do, the materials you are short of with
how many you hold, and the trades. Like the shopping list, it shows while you are heading for one of its engineers,
or are in that system, so it does not hide your other cards the rest of the time.

![Engineering plan on the overlay](images/ei-overlay-build-engineering.png)

**Craft a module to its grade, and it leaves the plan.** Nothing to say.

### Short of materials

FrameShift Command suggests trades from materials you hold in surplus and the plan does not need, at most one for
each material you are short of. Say *"find a trader for my engineering materials"*, and VEGA plots to the nearest
material trader of the right kind (raw, manufactured or encoded), with the trades in the arrival reminder.

---

## Find an engineer for one module

- *"Who can engineer my FSD to grade 5?"*
- *"Nearest engineer for my shields."*
- *"Find an engineer for my thrusters."*
- *"Which engineers work on power distributors?"*

VEGA knows which module you mean from what your ship has fitted. Short names work: FSD, AFMU, SCB, HRP, MRP, DSS.
*"Shields"* is the shield generator, not the shield cell bank. Name no grade, and you get every engineer who works on
it.

FrameShift Command answers with the engineers who offer it, the ones you have unlocked first, then the nearest, up to
twelve. VEGA says how many there are and which unlocked one is nearest, and puts them on the overlay as
**ENGINEERS**, numbered: each with the grade they offer, their system and distance, and **LOCKED** on one you have
not unlocked yet.

| Say | What happens |
|---|---|
| *"Navigate to engineer 2"*, or *"navigate to number 2"* | Plots the route and sets a reminder at the engineer's base, naming the module and grade. |
| *"Next page"*, *"previous page"* | Turns the card. |
| *"Close the engineer list"* | Puts the card away. The numbers still work. |

If only one engineer can do it, VEGA plots straight away. A locked engineer is said to be locked as she plots.

For a module you have not fitted, look it up on FrameShift Command's **Engineering** page instead.

---

## When it does not work

| You hear | What to do |
|---|---|
| Nothing is left to engineer | Every module is engineered as the build asks. |
| No engineer offers it at that grade | Ask for a lower grade, or check the blueprint in FrameShift Command. |
| No engineer works on it | That module cannot be engineered. |
| There is no such module fitted on this ship | Name a module you have fitted. |
| I do not know the modules on this ship yet | Open outfitting, or reload the game, so the journal records the loadout. |
| FrameShift is following a different commander | Load the same commander in both apps. |
| FrameShift did not answer, or is not connected | See [With Elite Intel](FrameShift-Elite-Intel#when-it-does-not-work). |

Experimental effects are named in English, whatever your language: there is no translation for them yet.
