# Installation

Elite Intel **V2.0** is the current release.

---

## <img src="images/linux.png" class="inline" height="20" alt="Linux"> Linux <img src="images/windows.png" class="inline" height="20" alt="Windows"> Windows

1. Download the [👉**installer**👈](https://github.com/SudoKrondor/EliteIntel/releases).
2. Run the installer and follow the on-screen prompts.
3. Start Elite Intel. **The first time, a setup wizard walks you through everything** it cannot work out
   for itself.

Setup complete. Next: [**the user interface, tab by tab**](UI).

### The setup wizard

The wizard opens only on a fresh install, before the main window. It asks only what it cannot work out for
itself, shows a green tick for everything it found, and says nothing out loud. **Back** works on every screen,
and if you quit part way, it picks up where you left off the next time.

| Screen | What it does |
|---|---|
| **Language** | Each language is named in its own words, and your computer's language is already chosen. |
| **Elite Dangerous** | Finds the game: Steam, Epic, Frontier or Oculus. Not found? **Find it myself**: any folder near the game will do. |
| **Game files** | Shown only when something is missing. New to the game? Start it once; the wizard notices and moves on. |
| **Microphone** | Pick the microphone whose bar moves when you speak, then **Test my microphone**: stay quiet, then count to 12. |
| **AI** | If your computer can run the game and the AI together, it offers LM Studio, which installs in its own window while you carry on. Otherwise Claude online, about $1–3 per 100 hours of play: **Open the Claude Console**, create a key, paste it, **Test**. Other online services and your own AI server are there too. |
| **Controls** | Adds the controls VEGA presses to free keys. Nothing you use now changes. On one of the game's stock presets, your controls are first saved as a preset of your own, **Elite-Intel**, and a backup is made. |
| **Ready** | How to wake VEGA (*"wake up"*) and send it to sleep (*"go to sleep"*), that commands work only while the game window is in front, push-to-talk, and a test voice. On Windows, one box to tick about running as administrator. |

A Claude.ai subscription (Pro or Max) is not a key: you need one from the
[Claude Console](https://platform.claude.com). If the game is running when the controls are added, open
*Options → Controls* in the game and close it, or restart the game.

Everything the wizard sets can be changed later: the AI in [Services → AI Services](UI-Settings-Tab), the
controls in the [BindForge tab](UI-Bindings-Tab), the microphone in the [Vega tab](UI-Vega-Tab) →
**CALIBRATE AUDIO**.

---

## What Elite Intel sets up for you

Three things on a fresh install are worth knowing about before you start.

### LM Studio, installed for you

If LM Studio is only for Elite Intel and nothing else, **let Elite Intel install it. This is the
preferred way.** Press **Install LM Studio** under [Services → AI Services](UI-Settings-Tab) →
**LMStudio Setup**. Elite Intel installs LM Studio, downloads and loads the model, tests it, and fills
in **Address** and **Model** for you. From then on it starts LM Studio with its services and stops it
when you stop them or close the app, so the model uses your graphics card's memory only while Elite
Intel runs. **Uninstall LM Studio** removes it again.

The button appears only when your graphics cards can hold the game and the model together: a 16 GB
NVIDIA card from the RTX 30 series or newer, two such cards with 16 GB between them, or AMD
cards with the same memory, as a beta. The [Local LLM guide](installing-local-llms) has the details.
If you use LM Studio for other things as well, install it yourself; Elite Intel then only adds the
model and fills in the fields, and never starts, stops or removes your LM Studio.

### Your HOTAS, joysticks and pedals

The first time you open the [BindForge tab](UI-Bindings-Tab), it backs up your control files, finds
every copy of the game on this PC, and looks at what is plugged in. Out of the box, the game knows
many controllers only by a hardware ID. BindForge offers each controller without a name a real one,
such as *Throttle* or *Pedals*, and you can **Skip** it. Your named controllers are listed in the
[Alias Designer](UI-Bindings-Tab#alias-designer):

![Named controllers in the Alias Designer](images/ui-bindings-alias-designer.png)

Press a controller's **gear** to label its buttons, axes and hats: *Fire Primary* instead of
`JOY_1`, *Pinky Button* instead of `JOY_5`. Press a button and its box lights up, so you can tell
which one is which.

![Button labels in the Device Editor](images/ui-bindings-device-editor.png)

The labels show in the game's Controls screen and in the Bind Editor, so a binding reads
*VKB-Stick · 1st Hat Up* rather than a hardware ID and a button number.

### The game from more than one store

Own Elite Dangerous on both Steam and Epic? All copies share one set of controls, but each keeps its
own list of your controllers and button names. When the lists disagree, your controls can work in
one copy and fall back to keyboard and mouse in another. BindForge spots this the first time you
open it and offers **Make your game copies match**:

![Make your game copies match](images/install-reconcile-welcome.png)

1. **Plug in** — plug in the controllers you fly with. Press a button and its row lights up.
2. **Choose** — answer a few short questions, such as which name to keep for a controller each copy
   calls something different. Your controls follow whichever name you pick. Too many questions?
   **Make everything like one of my copies...** sets everything up the way the copy you play most
   has it.
3. **Check** — see exactly what every copy will have, and why, before anything changes.

![Check the result](images/install-reconcile-check.png)

**Nothing changes until the last step, and everything is backed up first.** **Not now** leaves your
files alone. If one copy's control files change later, for example after a game update, BindForge
asks only **Which setup is current?** and makes the others match.

---

### New to Elite Dangerous?

The game creates its control files only after you have changed something, and Elite Intel cannot
operate your ship without them. Complete your commander training, then in the game's *Options →
Controls*, set the galaxy map UI movement to the arrow keys and apply.

### FrameShift Command, the partner app

Optional. [FrameShift Command](FrameShift-Command) is a planner and dashboard by another developer. Install it,
switch on its Elite Intel connection, and VEGA can open its pages, shop for your saved builds, plan their
engineering and fly your saved routes. See [FrameShift Command with Elite Intel](FrameShift-Elite-Intel).

### Moving to another computer

[**Backup Settings & Data**](UI-Settings-Tab) on the Services tab puts your settings, your data and
your custom commands in one file you can restore on the new machine.

---

### Uninstall (Linux)

```shell
~/.var/app/elite.intel.app/uninstall
```

----
For issues, use **Report a bug** on the Vega tab: it sends your description straight to the team, no account needed. To chat with us, join the community on Matrix with a free account. The Element app is best, but any modern browser works for a quick chat. Bug reports and pull requests are welcome.

Community 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈 (new to Matrix? read the [**Matrix How To**](Matrix-How-To))
