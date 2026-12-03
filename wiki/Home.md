# Elite Intel 2.0
## AI Voice Assistant for Elite Dangerous


![EliteIntel app](images/V2.0.png)

---

## New in 2.0: Elite Intel + FrameShift Command

Elite Intel 2.0 launches alongside <img src="images/frameshift-command.png" class="inline" height="20" alt="">
**[FrameShift Command](FrameShift-Command) 2.0.0** by Dominik Hajdek: a desktop companion that turns your journals into a
dashboard of your materials, engineering, ship builds, routes, exobiology, fleet carrier and Powerplay.

Each app stands on its own. Together, **you plan in FrameShift Command and VEGA flies the plan with you**:

- **Ship builds:** pick a build you saved, and VEGA finds where to buy the missing parts, plots the route and keeps
  the shopping list on your overlay.
- **HGE search:** ask where a high grade emission material drops, and fly to a system by number.
- **Saved routes:** fly the carrier and neutron routes you imported into FrameShift Command.
- **Voice control:** open any FrameShift Command page by voice, and hear its alerts in your ship's voice.

There is nothing to set up in Elite Intel: switch the connection on in FrameShift Command, and VEGA tells you
when it is connected.

![FrameShift Command and Elite Intel side by side](images/fsc-and-ei-side-by-side.png)

**[Meet FrameShift Command →](FrameShift-Command)**

---

## Speak Naturally. Fly Better.

Elite Intel connects your voice to your ship. No command lists to memorize, no rigid syntax to learn. Just say what you mean, and the AI handles the rest. Whether you are managing ship systems, plotting a route, or scanning a system for signals, Elite Intel understands your intent and acts on it.

Data is sourced in real time from [Spansh](https://spansh.co.uk/) and [EDSM](https://www.edsm.net/).

[[youtube:fo9oIDTzJAs]]

**Supported languages:** English, Russian, Ukrainian, German, French, Spanish, Italian, Portuguese, Brazilian Portuguese

> ### ⚠️ A language model (LLM) is required
> Elite Intel is the voice and the hands — the LLM is the brain. Without one, the app cannot run.
> Run a model locally on your own GPU, or use a cloud provider with your own API key.
> See [Cloud LLM](cloud-llm-options) or [Choose your LLM](installing-local-llms).
>
> Providers can change their services at any time and without warning.
---

## Intelligence, Not Just Automation

Elite Intel does more than press keys on your behalf. The language model applies domain knowledge to give you meaningful analysis. Ask it to evaluate your current loadout and it will break down strengths, weaknesses, and trade-offs - not recite a spec sheet.

Session data from auto-scans and FSS results feeds directly into queries like *"What is on the scanners?"* or *"Analyze local signals."* The AI works with what the game exposes. Where data is unavailable - because it exists only on a panel and not in the journal - it will say so.

---

## Your Ship. Your Hardware. Your Rules.

Elite Intel runs entirely on your machine. The full pipeline (speech recognition, language model, and voice synthesis) operates offline. No cloud account, no subscription, no data leaving your system.

Prefer a hybrid setup? Mix and match freely: local speech recognition with a cloud language model, or cloud voice synthesis with local inference. The choice is yours.

Your colors too. The default colors are tuned for color-blind commanders, a high-contrast theme is built in, and you can make, share and import your own [color themes](UI-Color-Themes).

---

## Speech Recognition That Actually Works

Elite Intel uses the **NVIDIA Parakeet** transducer model for speech-to-text - the same class of technology used in professional transcription tools. It runs on both Windows and Linux with no additional setup or training required.

If you have used voice recognition software with Elite Dangerous before, expect a noticeable difference in accuracy.

---

## A Voice That Fits the Cockpit

**Supertonic 3** is built in and works out of the box. No downloads, no API keys, no configuration, and nothing leaves your PC. It provides 45 voices built for Elite Intel, and every voice speaks every language Elite Intel supports. For Russian speech, the RUAccent library places the stress, so words whose meaning depends on it are pronounced correctly. You can [tune each voice](UI-Settings-Tab) to suit your ear.

Prefer a cloud voice? **Google TTS** is available as an option. An API key is required and is configured under [Services → AI Services](UI-Settings-Tab).

Each ship in your fleet gets its own voice and personality — see the [Commander tab](UI-Commander-Tab).

---


## Your Controls, Protected

**[BindForge](UI-Bindings-Tab)** edits your Elite Dangerous controls from outside the game: keyboard, mouse, joystick, HOTAS and pedals. Bind any key, mouse button or stick button in any slot, find conflicts on every device, choose which binds file the game loads, tune sensitivities and dead zones, and give your controllers real names and button labels.

A complex binding set takes hours to build, and a game update can reset it. BindForge backs up your control files every day and before every change, and can put them back when you need them.

---

## Choose Your LLM

Elite Intel works with the language model that suits your setup:

**Free and offline** - [LM Studio](https://lmstudio.ai/) running a local model. With enough video memory, Elite Intel installs and sets it up for you in one click  
**Paid cloud** - Anthropic, OpenAI, xAI, Gemini, DeepSeek

Switch providers at any time on the Services tab. No reinstallation required.

---

## Community

Elite Intel is open source. Bug reports, feature requests, and pull requests are welcome.

Join the community on Matrix: 👉 [**#krondor:matrix.org**](https://app.element.io/#/room/#krondor:matrix.org) 👈

Never used Matrix? 👉 [**Matrix How To**](Matrix-How-To): a step-by-step guide to creating an account and joining the room.

---

*Maintain manual control of critical ship systems at all times.*
