# FrameShift Command: Engineering

[FrameShift Command](FrameShift-Command) knows the blueprints, the engineers, where they are, which ones you have
unlocked, and the materials you hold. Ask by voice, and VEGA turns that into a route: which engineer first, what to
craft there, and which materials you are still short of.

---

## Engineer a saved build

The step after [buying the parts](FrameShift-Ship-Builds). Your build asks for engineering that your modules do not
have yet.

| Say | What happens |
|---|---|
| *"Engineer build 2."* | The engineering plan for build 2 from your builds list. |
| *"What engineering is left on this ship?"* | The plan for the build made from the ship you are flying. |

VEGA says how many modules need work, at how many engineers, the first stop, and how many materials you are short.
If one of the engineers is still locked to you, she says so: **Engineering → Unlock Tree** in FrameShift Command
shows how to unlock them (*"open the unlock tree in FrameShift"*).

She plots the route to the nearest engineer you can use who has work for you, and sets a reminder with the
blueprints to craft there.

The plan goes on the overlay: a row for each engineer with the modules and grades, then the materials you are
short of and the trades that cover them.

![Engineering plan on the overlay](images/ei-overlay-build-engineering.png)

**Craft a module to its grade, and it leaves the card.** Nothing to say.

### Short of materials

FrameShift Command suggests trades from what you hold in surplus. Say *"trade for the wake exceptions"*, and VEGA
plots to the nearest material trader of the right kind, with the trade in the arrival reminder.

---

## Find an engineer for one module

- *"Who can engineer my FSD to grade 5?"*
- *"Nearest engineer for my shields."*

VEGA knows which module you mean from what your ship has fitted. FrameShift Command answers with the engineers who
can do it, the ones you have unlocked first, then the nearest. They go on the overlay, numbered.

- *"Navigate to engineer 2"* plots the route and sets the reminder.
- If only one engineer can do it, VEGA plots straight away.
- A locked engineer is said to be locked.

---

## When it does not work

| You hear | What to do |
|---|---|
| Nothing left to engineer | Every module is engineered as the build asks. |
| No engineer can do this module at that grade | Ask for a lower grade, or check the blueprint in FrameShift Command. |
| FrameShift is following a different commander | Switch FrameShift Command to the commander you are playing. |
| FrameShift did not answer, or is not connected | See [Voice Control](FrameShift-Voice-Control). |
