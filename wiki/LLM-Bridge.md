# LLM Bridge (experimental)

> **Experimental. For advanced users only. Use it at your own risk.**
> The LLM Bridge lets Elite Intel talk to AI models we do not support. How well it works depends
> entirely on the model you put behind it. It may work fine, it may invent parameters and data, or
> it may not work at all. The Elite Intel team cannot help you with problems you have while the
> bridge is in use.

[Elite Intel Bridge](https://github.com/ai4coo/EliteIntelBridge) is a small app that runs next to
Elite Intel on your computer. Elite Intel thinks it is talking to LM Studio, but the bridge passes
each question on to the command-line tool of an AI subscription you already have, and sends the
answer back.

It is a separate project, made by a member of the community, not by the Elite Intel team.

<img src="images/llm-bridge.png" width="400" alt="Elite Intel Bridge with Claude chosen and requests in its Activity list">

---

## Who is this for

The bridge is for players who already pay for an AI subscription, are comfortable with a command
window, and want to experiment. If you just want Elite Intel to work, use one of the supported
setups instead:

| Supported setup | Guide |
|-----------------|-------|
| **Local**: LM Studio with `google/gemma-4-e4b` | [Choose your LLM](installing-local-llms) |
| **Cloud**: an API key from xAI, OpenAI, Anthropic, Google or DeepSeek | [Cloud LLM](cloud-llm-options) |

Elite Intel is built and tested around these. Its instructions, its commands and the way it reads
the answers are tuned for them.

---

## Before you start

Read all of this first. If any of it is a problem for you, do not use the bridge.

**Results vary from model to model.** Elite Intel asks the model to pick the right command and to
fill in its details: a system name, a commodity, a distance. A model it was not built for can:

| What can happen | What it looks like |
|-----------------|--------------------|
| **It works fine** | Vega answers and acts as she does on a supported model |
| **It invents things** | Wrong commands, made-up parameters, systems or stations that do not exist, prices or distances that are not in your data |
| **It does not work at all** | Vega does not answer, answers late, or fails every turn |

A model can also behave well one day and badly the next, when its maker updates it.

**Check your subscription's terms.** The bridge drives a consumer AI subscription from another app.
Each provider has its own rules about that, and some do not allow it. The account at risk is yours.

**Every question counts against your subscription.** When you reach your plan's usage limit, Vega
stops answering until the limit resets.

**Support comes from the bridge, not from us.** When Elite Intel misbehaves while connected to the
bridge, report it on the bridge's [issue page](https://github.com/ai4coo/EliteIntelBridge/issues)
and say which AI tool and model you used. Please do not report it to the Elite Intel team: we
cannot tell a fault in Elite Intel from a fault in a model we did not build it for. To check
whether a problem is ours, switch back to a supported setup and try again.

---

## What it works with

The bridge uses the command-line tool of your AI subscription, not an API key:

| AI | Command-line tool | Tested with Elite Intel |
|----|-------------------|-------------------------|
| **Claude** (Pro, Max, Team or Enterprise) | Claude Code | Yes. The fastest, and the bridge's own suggestion |
| **ChatGPT** (Plus, Pro, Business, Edu or Enterprise) | Codex CLI | Yes |
| **Grok** (a plan that includes Grok Build) | Grok CLI | Yes |
| **Gemini** (a Google account) | Antigravity CLI | Not by us |

"Tested" means the bridge was tried with that tool and its light default model to prove that the
idea works. It does not mean the model is supported, and it says nothing about other models.

In the bridge you can choose another model for each tool, or type any model name the tool accepts.
Every model you pick is an experiment of its own. The light, fast models the bridge starts with
are the best place to begin: Vega asks short questions, and you wait on every answer.

You need Windows 10 or 11, or Linux (Ubuntu 24.04 or newer). The bridge must run on the **same PC
as Elite Intel**: it does not accept connections from other computers.

---

## Set it up

The bridge's [own guide](https://github.com/ai4coo/EliteIntelBridge#quick-start) has the full,
current steps, with the install commands for each AI tool. In short:

1. **Install one AI command-line tool and sign in** with the account that has your subscription.
2. **Install Elite Intel Bridge** from its [Releases page](https://github.com/ai4coo/EliteIntelBridge/releases).
3. **Start the bridge, choose your AI and press Test.** A green line says that the AI answered.
4. **Copy the two lines the bridge shows for Elite Intel**: **Address for EliteIntel** and
   **Model name for EliteIntel**. Each has a **Copy** button.
5. **In Elite Intel**, open **Services → AI Services → Language Model (LLM)** and choose
   **LMStudio Setup**. Paste the address into **Address** and the model name into **Model**, and
   press **Save**:

| Field | Value |
|-------|-------|
| **Address** | `http://127.0.0.1:18434/v1/chat/completions`, unless you changed the bridge's port |
| **Model** | The model name from the bridge. It always starts with `eibridge/`, for example `eibridge/claude-haiku` |

6. **Start or restart services** on the Vega tab.

The `eibridge/` at the start of the model name is how Elite Intel knows that a bridge is in use.
The first time services start with it, Vega tells you once that you are connected through a
bridge to another AI model, and that its behaviour cannot be predicted. That is expected. You will
not hear it again. Elite Intel also leaves its own LM Studio stopped while a bridge is set, so it
does not take up your graphics card's memory.

---

## While you play

- **Start the bridge before you play** and leave it running. You can minimize it. If it is not
  running, Vega cannot answer.
- **When you pick another AI or model in the bridge, its model name changes.** Copy the new name
  into Elite Intel's **Model** field again.
- **Every question shows up in the bridge's Activity list**, with the time the answer took. When
  Vega goes quiet, look there first.
- **Exact command phrases stay instant.** Elite Intel recognises those by itself without asking the
  AI, so they work the same as on any other setup.

---

## Going back

To return to a supported setup, either put your LM Studio address and `google/gemma-4-e4b` back
into **LMStudio Setup**, or choose **Cloud Setup** and set up a provider as in
[Cloud LLM](cloud-llm-options). Press **Save**, restart services on the Vega tab, and close the
bridge. Nothing else in Elite Intel needs to be undone.
