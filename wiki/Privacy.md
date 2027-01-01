# EliteIntel Privacy Policy

This policy explains what data is handled, how it is used, and what choices are available.

*Last Updated: January 1, 2027*

The phone app, Elite Intel HUD, has [its own privacy policy](Mobile-HUD-Privacy).

StarVizion is an app of its own. What it sends is under "What leaves your computer" in [Sharing and Backups](StarVizion-Sharing-Backups).

## Overview

EliteIntel is an open-source application available on [GitHub](https://github.com/SudoKrondor/EliteIntel). It uses speech-to-text (STT), text-to-speech (TTS), and large language models (LLM) to process game data.

The app can run completely offline using local STT (NVIDIA Parakeet), local LLM (LM Studio), and local TTS (Supertonic). In this configuration nothing leaves the machine except the daily install count described below. When cloud services are used, data is transmitted as described below. A support report leaves the machine only when you send one.

## What Data Is Handled?

In normal use no personal information is collected, including names, addresses, or location data. The one exception is a support report, which leaves your computer only when you send it (see below). The following data types are handled:

- **API Keys**: Used to authenticate requests to cloud TTS and LLM services. Stored encrypted in a local SQLite database. Transmitted only in request headers to the relevant services (Google for TTS; xAI, OpenAI, or Anthropic for LLM).

- **Text Data (TTS)**: When using Google TTS, response text is sent to Google. When using Supertonic TTS, no data leaves the machine.

- **Game Data (LLM)**: Relevant game data (mission details, market data, scan results, etc.) is sent to the configured LLM. The Commander name is never transmitted. The AI addresses you by your configured title, honorific, or nickname.

- **Install Statistics**: Once a day the app sends its version number and operating system (Windows or Linux) to Google Firebase, under a random anonymous ID created for this install. Nothing else is sent: no commander name, no game data, no settings. It is used only to count how many installs are active, and on which version and operating system.

- **Massacre Sets (opt-in)**: Only while sharing is turned on (Commander tab, Massacre Sets page, off by default), the app sends the pirate massacre sets it has learned from the journals: star system, faction and station names, resource site counts, and the day a set was last seen. No commander name, mission ID, reward or anything else that identifies a player is sent. Sets from all installs are checked and published at [elite-intel.org/data/massacre-sets.json](https://www.elite-intel.org/data/massacre-sets.json), without saying who reported them.

- **Support Reports (only when you send one)**: The **Report a Bug** window sends what you write, your email address if you give one, your operating system and app version, and a support bundle. The bundle holds the app's logs, your newest game journal, the game's status files (cargo, market, route and the like), your key bindings, your custom commands, and reports on your setup: microphone, controllers, LM Studio, AI settings (API keys and passwords are never included), VEGA's memory, your pronunciation list and your paired phones. The journal holds your commander name and ID, ship names, where you have been, and the chat you received in the game, other players' messages included. The logs can hold your computer's user folder, which is often your name. **Save to File Instead** writes the bundle to your own drive and sends nothing.

## How Is This Data Used?

- **API Keys**: Retained in the local database and used only to authenticate requests to third-party services.

- **Audio and Text**: Sent to Google for TTS processing only. Google processes the data according to its own privacy policy. Data retention for service improvement is off by default in standard API usage.

- **Game Data**: The app does not stream all game events to the LLM. It collects and stores relevant data locally, then sends targeted excerpts when a command or query is issued. The LLM has no persistent access to game data.

## Where Does Data Go?

- **Google (TTS)**: Text is sent to Google Cloud services. Governed by [Google's Privacy Policy](https://policies.google.com/privacy).

- **xAI / OpenAI / Anthropic (LLM)**: Game data excerpts are sent to whichever cloud LLM is configured. Governed by their respective privacy policies.

- **Google Firebase (install statistics and massacre sets)**: Stored in Google Cloud Firestore under the anonymous install ID. Each install can write only its own records, and nothing can be read back through the app. A nightly job run by the EliteIntel maintainers reads them to publish the combined counts and the checked sets. As with any internet request, Google sees the connecting IP address, governed by [Google's Privacy Policy](https://policies.google.com/privacy). EliteIntel does not store it.

- **Support reports (Cloudflare and matrix.org)**: Sent over an encrypted connection to a relay run on Cloudflare, which posts the report to a private room on matrix.org that only the EliteIntel maintainers can open. The bundle is locked before it leaves your computer, and only the maintainers' key opens it, so neither Cloudflare nor matrix.org can read it. Your description, email address, operating system and version are not locked, and are stored readable in that room. The maintainers use a report only to find and fix the problem, and may use an AI assistant to help read it.

- **FrameShift Command (optional partner app)**: If you run [FrameShift Command](FrameShift-Elite-Intel) and switch on its Elite Intel connection, the two apps talk over a connection inside your own computer (`127.0.0.1`). Nothing of it goes over the internet. Elite Intel sends FrameShift Command only what a voice request needs, such as your current ship and the game client's language, and receives the answer, such as a list of saved builds, to show on your overlay. FrameShift Command's own online services are covered by FrameShift Command's settings and consent, not by this policy.

- **Nowhere else**: No data is sold or shared with third parties. The full source code is available at [github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel).

## Rights and Choices

- **Inspect the Code**: The full source code is available on GitHub.
- **Go Fully Offline**: Use Parakeet, LM Studio, and Supertonic. Apart from the daily install count, no data is transmitted in this configuration. A support report is sent only if you send one.
- **Configure Providers**: Select which cloud LLM to use, if any. API keys are managed in the local database.
- **Delete Your Data**: Turning off massacre set sharing deletes this install's sets from Firebase. Install statistics hold no personal data. For data held by Google, xAI, OpenAI, or Anthropic, refer to their respective policies. To have a support report you sent deleted, ask on Matrix or GitHub.

## Security

API keys are stored encrypted in a local database and transmitted only in request headers. The app complies with Elite Dangerous Terms of Service. It does not read game memory or inject anything into the game: its HUD overlay is a separate window shown on top of the game, not a hook into it. The open-source codebase allows community review.

## Changes to This Policy

Policy updates are noted in the GitHub repository and may appear in-app. Monitor [github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel) for changes.

## Questions

Open an issue on GitHub or contact via Matrix.

----
Community 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
