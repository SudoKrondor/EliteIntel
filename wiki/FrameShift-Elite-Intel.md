# FrameShift Command with Elite Intel

Elite Intel is the voice. [FrameShift Command](FrameShift-Command) is the planner and the dashboard. Each works on
its own. Run both, connect them, and you plan in FrameShift Command while VEGA flies the plan with you: she opens
its pages, asks it for builds, engineers, routes and targets, puts the answers on Elite Intel's
[HUD overlay](UI-HUD-Overlay), plots the routes and sets the reminders.

![FrameShift Command and Elite Intel side by side](images/fsc-and-ei-side-by-side.png)

---

## Connect the two apps

There is nothing to switch on in Elite Intel. FrameShift Command makes the connection, and it is off until you
turn it on:

1. Start Elite Intel.
2. In FrameShift Command, open **Settings → Integrations → Elite Intel**.
3. Switch on **Enable Elite Intel connection**.

VEGA says when FrameShift Command connects, and again when it goes away. With **Reconnect automatically while
enabled** on, it does not matter which app you start first: FrameShift Command keeps trying and connects once Elite
Intel is up.

![FrameShift Command, Settings, Integrations, Elite Intel](images/fsc-settings-elite-intel.png)

The two apps talk over a connection inside your own computer (`127.0.0.1`). Nothing goes over the internet, and
neither app sends anything of the other's to anyone. Elite Intel must run on the same computer as FrameShift
Command. The address is under **Advanced connection settings**, and you should never need to change it.

> FrameShift Command's own online services (Spansh, EDSM, Canonn, EliteHub and its AI Search) are switched on and
> off in FrameShift Command's settings, each with your consent. Elite Intel does not change them.

---

## One voice for both apps

FrameShift Command can talk too: its announcements and its Tactical HUD alerts. With **Speak through Elite Intel**
on, which it is from the start, VEGA speaks them in your ship's voice while the apps are connected, and FrameShift
Command uses its own voice only while they are not. The two apps never talk over each other.

- **Test Elite Intel speech**, under the same switch, sends a test line. You should hear it from Elite Intel.
- VEGA speaks FrameShift Command's lines word for word, in the language FrameShift Command wrote them in.
- You can talk over an ordinary line, as you can over VEGA. An urgent alert finishes first.
- FrameShift Command chooses what it announces. To hear less, switch categories off in FrameShift Command, under
  **Settings → Voice Announcements** and in the Tactical HUD's **Notifications** settings. See
  [Settings, Voice and Privacy](FrameShift-Guide-Settings).

---

## What the pair can do

Everything below works by voice, and only while FrameShift Command is connected. Without it, VEGA does not offer
these commands at all, so none of them can fire something else by mistake. Like all of VEGA's commands, they need the
game running and in focus.

| | What you get |
|---|---|
| [Voice control](FrameShift-Voice-Control) | Open any FrameShift Command page or tab by voice, and switch its Tactical HUD on or off. |
| [HGE search](FrameShift-HGE-Search) | Ask FrameShift Command where to find a high grade emission material, see the systems on the overlay, and fly to one by number. |
| [Ship builds](FrameShift-Ship-Builds) | Pick a build you saved in FrameShift Command. VEGA finds where to buy the missing parts, plots the route and keeps the shopping list on the overlay. |
| [Engineering](FrameShift-Engineering) | Engineer a saved build: which engineers, in what order, and the materials you are short of. Or ask who can engineer one of your modules. |
| [Saved routes](FrameShift-Saved-Routes) | Fly a carrier or neutron route you imported into FrameShift Command. |
| [Alerts and Powerplay](FrameShift-Saved-Places) | Fly to the system of a market alert, or to a Powerplay target you saved in FrameShift Command. |

Each app follows the game journal on its own. If one of them gets something wrong, the other is not affected.
FrameShift Command follows one commander at a time: when it follows a different one from the commander you are
playing, VEGA says so and does nothing.

---

## Every command

You do not have to say these word for word. They are examples: say what you mean, and VEGA works it out. The
words in *[brackets]* are yours to fill in. Elite Intel's
[Actions tab → Built-in Commands](UI-Actions-Tab) lists them too, with the phrases in your language.

### Pages and the Tactical HUD

| Say | What happens |
|---|---|
| *"Open materials in FrameShift"* | FrameShift Command comes to that page. Any page in its menu. |
| *"Show the manufactured tab in FrameShift"* | The page, on that tab. |
| *"Turn off the FrameShift HUD"*, *"hide the tactical HUD"* | Switches FrameShift Command's Tactical HUD off. |
| *"Turn on the FrameShift HUD"*, *"show the tactical HUD"* | Switches it back on. |

### HGE search

| Say | What happens |
|---|---|
| *"Use FrameShift to find [material]"* | FrameShift Command's HGE Finder searches, and the systems go on the overlay. |
| *"Use FrameShift to find [material] within [200] light years"* | The same, within that range. |
| *"Navigate to candidate [3]"* | Plots the route to that system. |
| *"Show the HGE list"* / *"close the candidate list"* | Brings the card back, or puts it away. |

### Ship builds and parts

| Say | What happens |
|---|---|
| *"Show my ship builds"* | Your saved builds on the overlay, numbered. |
| *"Get parts for build [2]"*, *"where can I buy the modules for build [2]?"* | Finds the shops, plots the route to the first, puts the shopping list on the overlay. |
| *"Get parts for this ship"*, *"what modules is this ship still missing?"* | The same, for the build made from the ship you are flying. |
| *"Close the builds list"* | Puts the builds card away. The numbers still work. |
| *"Clear the shopping list"* | Drops the shopping list. |

### Engineering

| Say | What happens |
|---|---|
| *"Engineer build [2]"*, *"which engineers do I need for build [2]?"* | The engineering plan for that build: route to the first engineer, plan on the overlay. |
| *"What engineering is left on this ship?"* | The plan for the build made from the ship you are flying. |
| *"Find a trader for my engineering materials"* | Plots to the nearest material trader for the trades the plan suggests. |
| *"Clear the engineering plan"* | Drops the plan. |
| *"Who can engineer my [FSD] to grade [5]?"*, *"nearest engineer for my [shields]"* | The engineers who can work on that fitted module, on the overlay. |
| *"Navigate to engineer [2]"* | Plots the route to that engineer and sets a reminder. |
| *"Close the engineer list"* | Puts the card away. The numbers still work. |

### Saved routes

| Say | What happens |
|---|---|
| *"List FrameShift routes"*, *"show my saved routes"* | Your carrier and neutron routes on the overlay, numbered. |
| *"Use FrameShift route [3]"*, *"fly route [3]"* | Loads that route and starts flying it. |
| *"Close the routes list"* | Puts the card away. The numbers still work. |

### Market alerts and Powerplay

| Say | What happens |
|---|---|
| *"Take me there"*, *"plot it"*, *"set a course there"* | Within two minutes of a FrameShift Command market alert: plots the route to that system. |
| *"Show my Powerplay targets"* | While you are pledged: the targets you saved in FrameShift Command, on the overlay, numbered. |
| *"Navigate to power target [4]"* | Plots the route to that target. |
| *"Close the power target list"* | Puts the card away. The numbers still work. |

### Every numbered list

The candidates, builds, engineers, routes and Powerplay targets are numbered lists on the overlay, like Elite
Intel's own bookmarks. One is on screen at a time, and these work on whichever it is:

| Say | What happens |
|---|---|
| *"Next page"*, *"previous page"* | Turns the list on screen. |
| *"Navigate to number [3]"* | Row 3 of the candidates, engineers, Powerplay targets or bookmarks on screen. |

A list stays in memory until a new one of the same kind replaces it. Closing its card, or leaving it until it closes
by itself, keeps the numbers working: *"navigate to candidate 3"* still goes to candidate 3.

The lists show on the overlay, or on your phone with the [Mobile HUD](Mobile-HUD). With neither, VEGA says how
many she found and asks you to turn the overlay on to see them numbered.

---

## Languages

FrameShift Command is in English, French, German, Spanish, Russian and Brazilian Portuguese. Each name stays in the
language you see it in:

- **Modules, materials and blueprints** read as your game client shows them, so a part on the overlay looks like it
  does on the outfitting screen.
- **FrameShift Command's pages and tabs** are named as FrameShift Command shows them. Call a page by that name.
- **Everything else** VEGA says in Elite Intel's language.

If you play Elite Intel in Italian, Ukrainian or Portuguese, the game's names come in your game client's language,
as they do in the rest of Elite Intel.

---

## When it does not work

| You hear | What to do |
|---|---|
| Nothing at all: the command does something else, or nothing | FrameShift Command is not connected. Check **Settings → Integrations → Elite Intel** in FrameShift Command. |
| FrameShift is not connected | Start FrameShift Command and switch on **Enable Elite Intel connection**. |
| FrameShift did not answer | FrameShift Command is busy or stuck. Try again. Restart it if it keeps happening. |
| FrameShift is following a different commander | Switch FrameShift Command to the commander you are playing. |
| Two voices at once | Switch on **Speak through Elite Intel** in FrameShift Command. |

When you report a problem with the pair in our [Matrix chat](https://app.element.io/#/room/#krondor:matrix.org),
say which version of each app you run.
