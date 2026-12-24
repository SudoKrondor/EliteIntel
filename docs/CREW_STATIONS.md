# Crew Stations

**Status:** phases 1 and 2 built 2026-12-13 on `V2.0-crew`. GioVAX tests a one-off build
off that branch on a backed-up database, and whether it ships in V2.0 is decided on his report. Raised by GioVAX in
the Matrix chat: the personalities are styling on one brain, and the ask is a crew that behaves differently, the way
a starship's officers each bring their own remarks to the captain.

A ship can have a **crew**: VEGA plus four stations, each with its own voice and personality, each speaking for the part of the
game it owns. The brain stays one. VEGA still hears every sentence and picks every tool. The station only decides
**who says the reply**.

Crew is **opt-in, per ship**. With it off, a ship sounds exactly as it does today.

---

## VEGA plus four

A crew is **VEGA and four stations**: five voices on a ship whose crew is on. The crew does not replace VEGA.

| Station | Officer | Speaks for |
|---|---|---|
| **Science** | Science Officer | FSS and DSS, exobiology, Exo-Mastery, cartographic data, codex, HGE, spotting mining sites |
| **Navigation** | Navigator | routes, jumps, arrivals, star system status, fuel and refuel stops, bookmarks, carrier jumps |
| **Tactical** | XO / Tactical Officer | combat, targets and subsystems, massacre sets, hunting grounds, conflict zones, bounties, Powerplay |
| **Logistics** | Quartermaster | markets, commodities, materials, mining cargo, colonisation, ship builds and parts, engineers, trade routes, the carrier's market |

**VEGA** is not a station. It speaks everything that belongs to none of them (see [Who speaks what](#who-speaks-what)),
and it is the only voice on a ship whose crew is off.

### Why VEGA stays

- **VEGA is the name the commander calls.** It is the wake word (`WakeBypass`) and the identity clause is built on it.
  If a crew member took over, "VEGA, how are you?" would be answered by someone else.
- **What belongs to no station is the ship's AI talking**: conversation, confirmations, "switch to the game first",
  setup warnings, wake and sleep. None of it is an officer's business.
- **One persona in `CommanderPrompt`**, crew on or off (see [Prompts](#prompts)). A crew member standing in for VEGA
  would move its persona into the prompt that picks the tool, and give Crew on and Crew off two different prompts.
- **An unmapped action falls back to VEGA**, so a gap in the station map sounds like today.

Had a crew member taken the rest, it would have been the XO, the captain's general second, not the Navigator. But
then the XO is VEGA renamed, with the wake-word problem.

### Why four

- **Each station needs a real share of the game.** Four divides Elite's play styles cleanly. Fewer, and one station
  speaks half of everything. More, and some speak twice a session.
- **Four or five voices are as many as people can tell apart.** Past that the cast stops feeling like a crew.
- **The voice pool can afford it.** Five reserved voices still leave radio most of the 36 eligible ones.
- **Every station is one more persona to check** on the local model (`gemma-4-e4b`).

**The table is the station map** (approved 2026-12-13). Each command, query and announcing subscriber takes the
station whose area it falls in. One the table does not clearly place stays VEGA's until it is decided, and the
decision is added to the table, so the table and the code never disagree.

Mining is mostly cargo and selling, so it is the Quartermaster's. Finding the mining sites is Science's. Carrier
operations split by what is done: jumps are the Navigator's, the carrier's market the Quartermaster's.

---

## Settings

### The fleet grid loses Voice and Personality

The Voice and Personality columns leave the Commander tab's fleet grid. There is no room in it for four more stations,
and one ship's voice is not a grid-wide concern. Both move to the ship settings dialog (the gear button,
`ShipSettingsPopup`), which already holds the settings that shape how a ship behaves.

On upgrade the grid is the only thing that looks different. Nothing is converted and nothing sounds different.

The grid row needs an obvious way into the dialog for commanders who look for the voice where it used to be. The
release notes and the site's Commander tab page say where it went.

Carrier rows lose the Voice column with everyone else, and their traffic-control voice moves to a dialog of its own
(see [Carriers](#carriers)).

### The ship settings dialog

Top of the dialog, above the existing rows:

1. **VEGA's voice and personality**: the two dropdowns that used to be grid columns, same lists, same labels
   (`voiceLabel`, `personalityLabel`). They are `ship.voice` and `ship.personality`, unchanged.
2. **Crew** checkbox, unchecked by default.
3. **The crew editor**: one row per station, each with a voice dropdown and a personality dropdown, enabled only while
   Crew is checked.

A station the commander has not changed shows VEGA's voice and personality, marked as the ship's default ("Same as
VEGA (Astra - Female)"), the first entry of each officer dropdown. It is not a copy. A station left on default follows VEGA when the commander changes VEGA's voice later. A station holds a value
of its own only once the commander picks one.

Unchecking Crew switches the stations off and keeps what they were set to. A commander who tries the ship without
a crew for an evening gets their crew back by checking the box again.

Voices and personalities are written as they are picked, the way the grid wrote them, and a voice is auditioned as
it is picked: VEGA introduces the ship, an officer reports by its role (`speech.crewIntroduction`). The Crew checkbox
is one of the ship's settings and is saved with the rest when the dialog closes. Built as `CrewSettingsPanel`; the
voice and personality lists and labels both dialogs share are `VoiceChoices`.

**Copy settings to other ships** (decided 2026-12-13), a button under the officers: set one ship up and give every
other ship in the fleet the same VEGA voice and personality, Crew switch, and each officer's voice, personality and
remarks, after a confirmation. It is a copy, not a shared profile: each ship keeps its own and can be changed on its
own afterwards, so a commander can run the same crew everywhere and still give one ship something else. An
exploration ship given the XO's remarks simply never hears them. The rest of a ship's settings (honk, vehicle bay,
trade profile) is not copied. "Other ships" is the fleet the Commander tab lists (`ShipManager.getFleet`), sold ships
excluded, and the copy is one transaction (`ShipCrewManager.copyCrew`).

Every label is in all nine `gui*.properties` bundles. The grid's old column keys are removed from every bundle.

### Storage

`ship.voice` and `ship.personality` keep their meaning: VEGA's voice and personality for that ship, which is the
whole ship's voice with Crew off. No existing column is changed or moved.

The crew lives in the commander tree, migration `db-migration/commander/20002__ship_crew.sql`:

- `ship_settings.crewEnabled` (default `FALSE`, so every existing ship is Crew-off). It sits with the other settings
  the ship dialog saves, not on `ship`;
- `ship_crew_station`: one row per ship and officer that has a value of its own (`shipId`, `station`, `voice`,
  `personality`), with either half nullable and the row dropped when both are. No row, or a null half, means "the
  ship's default". That null is what keeps an untouched station following VEGA. VEGA never has a row.

`ShipCrewManager` reads and writes it; `Crew.speaker(station)` resolves who speaks, against the ship being flown.

`ship_crew_station.remarks` (migration `20003__ship_crew_remarks.sql`, default off) is the officer's Remarks
checkbox; a row that has only its remarks on is kept like one with a voice of its own.

### Changing the speech engine

Switching provider resets every ship's voice to the new engine's default, because each engine names its voices
differently. Every officer's own voice is cleared with them, so each officer falls back to VEGA's; personalities are
kept. A voice the active engine does not carry - a hand-edited row - is spoken as VEGA's, never as an engine default
nobody picked.

---

## Who speaks what

The station is decided **in code, from what is being said**, never by the LLM. A 4B model would get it wrong, and it
would cost tokens on every turn.

**Whether** a line is spoken is a separate question with a separate answer: the switches on Commander → Announcements
(`AnnouncementManager`), one set for every ship, crew or not. An officer's Remarks are not among them. They stay per
ship, in the crew editor.

### Commands and queries

Every `@RegisterCommand` and `@RegisterQuery` declares its station, for example a `station` attribute on the
annotation. Untagged means VEGA, so the change can land one area at a time and a forgotten action is never broken,
only spoken by VEGA. The reflex and the LLM path agree because both end in the same handler.

Speech that comes out of running an action carries that action's station: a command's spoken result, a query's
analysis. `VocalisationRequestEvent` already carries a `voiceName`, so the Mouth needs no new route: the speech
gateway names the station's voice when it hands the line over, or none for VEGA, which is what every line did before
the crew.

**The HUD names who is talking.** The overlay's and the phone HUD's conversation label a VEGA line with the ship's
name, as before the crew, and an officer's line with its role as the ship settings show it ("Science Officer"). The
request carries the station heard (`Crew.voiceOf` gives both the voice and the station, VEGA when the crew is off),
and the Mouth passes it on in the `AiResponseLogEvent` the HUD reads (`HudFeed.aiLine`).

How the station travels: `SpeakingStation` holds it on the thread, as a scope, the way `Database.inCommanderFile`
holds the commander file. The execution gateway runs each command and query as its station (a system function -
speak, ask - runs as its caller), `Thought.settleToolOutcome` speaks an LLM-picked tool's result as that tool's
station, and an event thought runs as the station that raised it. A handler's filler or follow-up announcement goes
out through `VegaRuntime.narrator()`, which takes the station on the thread at call time, so nothing in the ~280
handlers had to change its signature.

### Journal events

Each announcing subscriber states its station, `VegaRuntime.narrator(CrewStation.SCIENCE)`: a bio signal on arrival is
Science, a bounty or a hostile transmission is Tactical, a jump completed is Navigation. Untagged is VEGA. This is where the crew is most noticeable, so it is worth mapping
carefully rather than quickly.

### Always VEGA

- the commander's conversation: small talk, general-knowledge answers, "that's unavailable" (everything
  `CommanderPrompt` writes into `speak.text`);
- `request_input` questions, and "shall I proceed?" for a dangerous command with its yes/no;
- wake, sleep, interrupt, "switch to the game first", setup warnings and errors;
- custom commands. A station for them could come later, as a field the commander sets.

### Between stations

The table above places most of the catalogue. Decided 2026-12-13 for what sat between stations: the carrier status
and carriers queries and finding the nearest fleet carrier are the navigator's; the stations and station data
queries are the quartermaster's; the mission query, clearing active missions and the mission journal announcements
(accepted, completed, failed, abandoned, redirected) are the XO's.

These stay VEGA's: SRV and Nomad deployment and recovery, disembark, dismiss the ship and return to the surface, drive
assist, exclude and allow a star system, the player-profile query, reminders, the app's own panels, the HUD and the
music, toggles, the time, general conversation and the self-diagnostic. Promotions, finance, friends, wing invites
and a new ship purchased stay VEGA's on the journal side.

### Fixed callouts

The callouts subscribers say word for word (`EventNarrator`, never the LLM) name their station too:
`EventNarrator.say(CrewStation.TACTICAL, ...)`. They bypass the speech gateway, so the router names the officer's
voice itself. The XO calls out a target scan, a bounty, a crime, a pirate's hail and a change of legal
status; the navigator low fuel, the refuel plan, the jet-cone boost, touchdown, the carrier's arrival and welcome
home; the quartermaster a sale and a market bought out. Low oxygen, low hull, glide, the SRV's lines, a reminder and
the ship's introduction stay VEGA's: they are about the commander and the ship, not a station.

### Not affected

**FrameShift Command's announcements** (`announce`, while it is paired) are spoken in VEGA's voice, crew or not
(decided 2026-12-13). The crew does not know FrameShift for now: `MouthSpeech` names no voice, so its lines are the
ship's own.

Radio stays as it is, with other pilots, stations and the commander's carriers on their own voices. The radio pool
reserves the **active ship's** station voices along with VEGA's, so a pirate never speaks in the XO's voice. Only the
active ship counts. Reserving every voice in the fleet would empty the pool for nothing.

### Carriers

A fleet carrier has **no crew**. It has one voice, its traffic control, and the only thing it says is the landing-pad
announcement. That stays as it is: spoken as radio in the carrier's own voice, never by a station.

Its voice is set in a **carrier settings dialog** holding that one dropdown, the same list and the same "no voice
picked" entry the grid's carrier cell offers today (`CarrierSettingsPopup`). Carrier rows get the gear button they
lacked, and a carrier row is there only while the app has detected the commander's carrier (`OurCarriers.known()`). The stored value does not move, so a carrier's
voice survives the upgrade as it is.

---

## Prompts

### `CommanderPrompt` does not change

It keeps VEGA's persona (the ship's `ship.personality`), crew or not. That persona is what keeps the conversational
replies it writes directly in character, and taking it out would make the commander's small talk neutral. Because it
is one persona per ship whoever is on duty, the station never changes which tool gets picked. The prompt already says
"Personality affects style only".

### A station's persona goes only where the station speaks

- `NarrationPrompt`, for event announcements: the announcing station's personality clause and gender.
- The analysis prompt (`PromptFactory`), for query results: the query's station's personality clause and gender.

`VegaSystemPrompt.personalityClause()` and `selfGender()` take the station's resolved voice and personality instead of
always reading the ship's. `selfGender` already comes from the voice, so each station gets the right grammatical forms
with no setting of its own.

Personalities stay the curated `ShipPersonality` constants. A station never takes free text (the custom-personality
decision of 2026-10-14 stands).

On a cloud model, a different persona per station means a different prompt prefix, so fewer cache hits on narration.
That is acceptable: narration is short.

### Identity

`VegaIdentity` today says VEGA is an AI and never a crew member. A station needs an identity clause of its own so it
does not call itself VEGA.

Decided 2026-12-13: **each station is one of the ship's AI officers, named by its role** ("the science officer, an
artificial intelligence aboard..."), never human. The role is its only name. There are **no custom names**, so no
field to type one in and nothing for the wake word or the aliases to collide with. Each station's clause lives with
VEGA's in `VegaIdentity`, which stays the single source of who is speaking. Asked "who are you", VEGA answers,
because that is conversation.

---

## Phase 2: remarks

Phase 1 gives four voices and four styles. GioVAX's actual ask is different suggestions from each officer. That is
phase 2, built on what exists, never as free banter from the LLM: each remark is a fixed line from the events
bundle, filled from journal and ledger data (`elite.intel.crew.remarks`).

Each is **off until the commander ticks Remarks** on that officer's row in the ship settings dialog, and is said
only while the ship's crew is on (`Crew.remarksOn`). Unrequested speech is the fastest way to make people turn a crew
off, so each remark is said once per thing it is about, and only when it has something worth hearing.

| Officer | When | What it says |
|---|---|---|
| Science | the FSS has found every body in the system | the unmapped planets worth at least 500,000 credits once mapped (efficiently), the richest two by name and the rest in the total |
| XO | arriving with cargo aboard (limpets aside) | that EDSM counts more than ten ships lost in the system in the last day |
| Quartermaster | a market's commodities open while a construction build is live | which of the build's goods this market has and which still have to be bought elsewhere, two named in each, once per market |

The quartermaster reads the build exactly as the "nothing left to buy here" announcement does (the manifest less the
hold, against the carrier's stockpile), so the two never disagree about a good. The navigator has no remark: fuel,
refuel stops, arrivals and the road ahead are announcements of its own already, so its row has no Remarks checkbox.

The spec's other examples were settled while building it. Tactical noting a wanted ship already existed as the target
scan callout, now the XO's. **Station facts were dropped** (2026-12-13): the `<facts>` block reaches only commander
turns, which stay VEGA's, and a station's query analysis and narration already carry the data they are about, so a
station fact would have no prompt to land in.
