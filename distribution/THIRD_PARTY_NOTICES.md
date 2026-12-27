# Third-Party Notices

EliteIntel is distributed under the repository's `LICENSE`. The following component retains its own license.

## eSpeak NG

`native/espeak-ng/` is a release-time fetched artifact, not a source-controlled directory. It contains the
unmodified eSpeak NG native library and its phonetic data for all supported languages. EliteIntel uses it only
through `espeak_TextToPhonemes` to inspect pronunciation and stress; it does not use eSpeak to synthesize or ship
audio voices. A source checkout therefore needs the release packaging step to provide this optional directory;
system-wide eSpeak NG installations are intentionally not used. Italian stress normalization remains disabled when
the local artifact is unavailable.

- License: GNU General Public License, version 3.
- Source: [eSpeak NG](https://github.com/espeak-ng/espeak-ng).
- When the fetched artifact is present, the complete license text is `native/espeak-ng/COPYING`.

## jlayer-decoder 2024.04.19

- Maven coordinates: `dev.mccue:jlayer-decoder:2024.04.19`
- Purpose: pure-Java decoding of the commander's own MP3 files into PCM for the Jukebox. Decoding only.
- Provenance: a repackaged and modernized subset of JavaLayer from the
  [java-audio-stack project](https://github.com/bowbahdoe/java-audio-stack/tree/v2024.04.19/jlayer-decoder).
- Published module POM license metadata: GNU Lesser General Public License, version 2.1. The source tag's
  top-level `LICENSE` contains LGPL-3.0; both texts are included because the upstream metadata is inconsistent.
- Source: [java-audio-stack v2024.04.19](https://github.com/bowbahdoe/java-audio-stack/tree/v2024.04.19).

The dependency is unmodified and is included in `elite_intel.jar` by the Gradle Shadow plugin. The complete
LGPL texts are packaged under `META-INF/licenses/`. EliteIntel's source and Gradle build scripts provide the
application code needed to rebuild the combined JAR with an interface-compatible version of the library.

## jaudiotagger 3.0.1

- Maven coordinates: `net.jthink:jaudiotagger:3.0.1`
- Purpose: reading title, artist, album, track number and duration from the commander's own music files for the Jukebox playlist. It reads metadata only and never decodes or writes audio.
- License: GNU Lesser General Public License, version 2.1 or later.
- Source: [jaudiotagger](https://bitbucket.org/ijabz/jaudiotagger/src/master/).

The dependency is unmodified and is included in `elite_intel.jar` by the Gradle Shadow plugin. The LGPL text is packaged under `META-INF/licenses/`, and EliteIntel's source and Gradle build scripts provide what is needed to rebuild the combined JAR against an interface-compatible version of the library.

## jFLAC 1.5.2

- Maven coordinates: `org.jflac:jflac-codec:1.5.2`
- Purpose: pure-Java decoding of the commander's own FLAC files into PCM for the Jukebox. Decoding only; nothing is encoded or written.
- License: GNU Library General Public License, version 2 or later, per the copyright headers carried by the source files (a Java port of Josh Coalson's libFLAC). The published module POM declares no license, so the source headers are the authority.
- Source: [jFLAC](https://github.com/nokiaguy/jFLAC).

The dependency is unmodified and is included in `elite_intel.jar` by the Gradle Shadow plugin. EliteIntel's source and Gradle build scripts provide what is needed to rebuild the combined JAR against an interface-compatible version of the library.

## radiorecorder-aac 1.11.1

- Maven coordinates: `de.sfuhrm:radiorecorder-aac:1.11.1`
- Purpose: pure-Java decoding of AAC audio in MP4 containers (`.m4a`, `.m4b`) into PCM for the Jukebox. Decoding only.
- License: Apache License, Version 2.0.
- Provenance: a patched build of JAAD carried by the
  [radiorecorder](https://github.com/sfuhrm/radiorecorder) project. Preferred over the otherwise equivalent
  `com.tianscar.javasound:javasound-aac`, whose upstream repository is no longer reachable and which registers Java Sound SPI providers globally.

The dependency is unmodified and is included in `elite_intel.jar` by the Gradle Shadow plugin.

## JOrbis 0.0.17.4

- Maven coordinates: `com.googlecode.soundlibs:jorbis:0.0.17.4`
- Purpose: pure-Java decoding of the commander's own Ogg Vorbis files into PCM for the Jukebox. Decoding only.
- License: GNU Library General Public License, version 2 or later, per the copyright headers carried by the source files (JCraft/ymnk, based on Xiph.Org's Vorbis codec).
- Provenance: a Maven repackaging, by the soundlibs project, of
  [JCraft's JOrbis](http://www.jcraft.com/jorbis/). The artifact carries `com.jcraft.jogg` alongside
  `com.jcraft.jorbis`, so the Ogg container support comes from the same dependency.

The dependency is unmodified and is included in `elite_intel.jar` by the Gradle Shadow plugin. EliteIntel's source and Gradle build scripts provide what is needed to rebuild the combined JAR against an interface-compatible version of the library.

## Supertonic-3 TTS model

`tts/sherpa-onnx-supertonic-3-tts-int8-2026-05-11` bundles the quantized ONNX weights and voice data for Supertone Inc.'s Supertonic-3 text-to-speech model, run locally through the sherpa-onnx JNI bindings as EliteIntel's offline TTS engine.

- License: BigScience OpenRAIL-M License, including its use restrictions. It covers the model weights and every voice style in `voice.bin`, fitted ones included. The full text is included alongside the model files as `LICENSE-OpenRAIL-M.txt`.
- Supertone's sample code is under the MIT License, Copyright (c) 2025 Supertone Inc.; that text, as shipped in the upstream archive, is `LICENSE`. It does not cover the model.

The model files are unmodified and distributed as downloaded from the
[k2-fsa/sherpa-onnx releases](https://github.com/k2-fsa/sherpa-onnx/releases), except `voice.bin`. EliteIntel replaces it with its own voice styles: the 10 upstream presets and voices fitted by the supertonic-voices project to Kokoro-82M (Apache-2.0) targets. None of Kokoro-82M ships with the app.

## RUAccent Russian stress models

`tts/ruaccent-tiny2.1` bundles the dictionaries and ONNX models of Denis Petrov's RUAccent, which put the stress and the letter ё on Russian text before Supertonic-3 reads it. EliteIntel runs them through ONNX Runtime and the DJL HuggingFace tokenizer, with its own Java port of RUAccent's "tiny" pipeline (`elite.intel.ai.mouth.supertonic.stress`). The Python library itself is not shipped.

- License: MIT License, Copyright 2026 Denis Petrov. The full text is included alongside the model files as `LICENSE`. The model card states that all of RUAccent v1 moved to MIT.

The files are unmodified and distributed as downloaded from
[ruaccent/accentuator on Hugging Face](https://huggingface.co/ruaccent/accentuator), revision
`b78ae5ea1e62beaf138bed1865cd8c3b0b5ca855`: the `tiny2.1` homograph model, the character accent model, the ё homograph model and four dictionaries. The rest of the repository (the larger models and dictionaries, and the part-of-speech tools used outside tiny mode) is not bundled.

## coriolis-data weapon figures

`ship-data/weapon-stats.json` inside `elite_intel.jar` holds each stock weapon's damage, fire interval, burst, rounds per shot and charge time, and which experimental effects change a weapon's damage, from which VEGA works out the ship's damage per second. It is trimmed by `scripts/build_weapon_stats.py` from [EDCD's coriolis-data](https://github.com/EDCD/coriolis-data), commit `0db9234b5b9ce8c939ea84133d7ce336eea88e27` (retrieved 2026-10-11), the same data FrameShift Command computes from.

- These are game statistics: Elite Dangerous and its data are the intellectual property of Frontier Developments plc, used under Frontier's terms. EliteIntel is not endorsed by Frontier Developments.
- coriolis-data's own licence text (Frontier's ownership of the data, and the MIT licence of the Coriolis code) is packaged as `META-INF/licenses/coriolis-data.txt`.

## Jukebox audio test fixtures

`../app/src/test/resources/jukebox` holds short synthetic MP3, FLAC, M4A/M4B and Ogg Vorbis files - a few seconds at most of a plain sine tone, generated with FFmpeg for this repository. They carry no third-party audio and exist so the decoders, the resampler and the tag reader are tested against real files of each format rather than against mocks. Two of them hold a codec this build deliberately cannot decode, so that refusing such a file is tested too: `lossless-alac.m4a` is Apple Lossless rather than AAC, and `opus-in-ogg.ogg` is Opus rather than Vorbis.
