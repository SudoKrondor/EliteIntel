# FrameShift Command

<img src="images/frameshift-command.png" class="inline" height="20" alt="FrameShift Command"> **FrameShift Command** is a
desktop companion for *Elite Dangerous: Odyssey*, made by **Dominik Hajdek**. It reads your game journals and turns
them into a dashboard of what your commander has, knows and has planned: materials and engineering, ships and saved
builds, missions, mining, exobiology, routes, your fleet carrier and Powerplay. It runs on Windows and Linux.

Elite Intel is the voice. FrameShift Command is the planner and the dashboard. Each app works on its own, and you
can install one without the other. Run both and they work together: you plan in FrameShift, and VEGA flies the plan
with you.

![FrameShift Command and Elite Intel side by side](images/fsc-and-ei-side-by-side.png)

---

## Get FrameShift Command

Download it from Dominik's releases page:
**[github.com/Domo1702/frameshift-command-releases](https://github.com/Domo1702/frameshift-command-releases)**

- **Windows:** the setup `.exe`. FrameShift Command updates itself from inside the app.
- **Linux:** `.deb`, `.rpm` or AppImage. It finds the journal folder of a Steam/Proton install. Install new
  versions from the same page.

On first start, point FrameShift Command at your journal folder, or let it find it. It imports your past journals,
then follows the game live.

![FrameShift Command dashboard](images/fsc-dashboard.png)

---

## Connect it to Elite Intel

There is nothing to switch on in Elite Intel. FrameShift Command makes the connection:

1. Start Elite Intel.
2. In FrameShift Command, open **Settings → Integrations → Elite Intel** and switch on **Elite Intel connection**.
3. Wait for **Connected**.

VEGA tells you when FrameShift Command connects, and when it goes away. If you start FrameShift Command first, it
keeps trying and connects once Elite Intel is up.

![FrameShift Command, Settings, Integrations, Elite Intel](images/fsc-settings-elite-intel.png)

The two apps talk over a connection inside your own computer. Nothing goes over the internet, and nothing is sent
from one app to anyone else.

> FrameShift Command's own online services (Spansh, EDSM, Canonn and others) are switched on and off in
> FrameShift Command's settings, each with your consent. Elite Intel does not change them.

---

## What the pair can do

Everything below works by voice, and only while FrameShift Command is connected. Without it, VEGA does not offer
these commands at all.

| | What you get |
|---|---|
| [Voice control](FrameShift-Voice-Control) | Open any FrameShift Command page or tab by voice, show or hide its Tactical HUD, and hear its alerts in your ship's voice. |
| [HGE search](FrameShift-HGE-Search) | Ask FrameShift Command where to find a high grade emission material, see the systems on Elite Intel's overlay, and fly to one by number. |
| [Ship builds](FrameShift-Ship-Builds) | Pick a build you saved in FrameShift Command. VEGA finds where to buy the missing parts, plots the route and keeps the shopping list on the overlay. |
| [Engineering](FrameShift-Engineering) | Engineer a saved build: which engineers, in what order, and the materials you are short of. |
| [Saved routes](FrameShift-Saved-Routes) | Fly a carrier or neutron route you imported into FrameShift Command. |
| [Saved places](FrameShift-Saved-Places) | Fly to a market alert, a Powerplay target or a favourite system you saved in FrameShift Command. |

Each app follows the game journal on its own. If one of them gets something wrong, the other is not affected.

---

## Languages

FrameShift Command is in English, with the languages of the game client coming: French, German, Spanish, Russian and
Brazilian Portuguese.

When the apps work together, each name stays in the language you see it in. Modules, materials and commodities
read as your game shows them. FrameShift Command's pages are named as FrameShift Command shows them. VEGA speaks
the rest in Elite Intel's language.

---

## Help and feedback

- **FrameShift Command:** [Dominik's releases page](https://github.com/Domo1702/frameshift-command-releases).
- **Elite Intel, or the two apps together:** our [Matrix chat](https://app.element.io/#/room/#krondor:matrix.org).
  When you report a problem with the pair, say which version of each app you run.
