package elite.intel.ai.mouth.supertonic;

import com.k2fsa.sherpa.onnx.*;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.VoiceTuning;
import elite.intel.ai.mouth.sherpa.SherpaOnnxTTS;
import elite.intel.ai.mouth.supertonic.stress.RussianStress;
import elite.intel.crew.Crew;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.db.managers.SupertonicVoiceTuningManager;
import elite.intel.i18n.Language;
import elite.intel.util.AppPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Offline TTS using Supertonic 3 via sherpa-onnx JNI, on the shared {@link SherpaOnnxTTS} pipeline.
 * <p>
 * The only local engine and the default (see {@link TtsProvider}) and the radio engine for every game client (see
 * {@link elite.intel.ai.mouth.RadioVoicing}). Supertonic is a single
 * multilingual model: the language is not baked into the engine at build time, it is passed on every
 * {@code generate} call (see {@link #supertonicLangCode(Language)}). The engine is therefore built exactly
 * once and never rebuilt on a language switch. It generates at 44.1 kHz; the pipeline resamples.
 */
public class SupertonicTTS extends SherpaOnnxTTS {

    // WHY not after "Mk.": the split runs before the normalizer, which must see "Cobra Mk. III" whole to read the mark.
    static final String SENTENCE_BOUNDARY = "(?<=[.!?])(?<!(?iu:mk|мк)\\.)\\s+(?=\\S)";
    private static final int NUM_STEPS = 6;
    private static final float SPEED_MULTIPLIER = 0.85f;
    /**
     * The longest piece, in characters, sherpa hands the model; it splits a longer sentence itself and streams each
     * piece through the callback as it renders. WHY 120: on a long piece the model loses its place and says words
     * twice ("un salto solo, un salto solo"). On a 400-character Italian sentence, 20 seeds each, 200 repeated in 4
     * runs, 120 and 100 in none (transcribed by Parakeet). 120 cuts fewer phrases than 100, and its first audio
     * comes about a second sooner than 200's. Shorter still (50) cuts inside phrases, where the voice loses its
     * line.
     */
    static final int MAX_CHUNK_LENGTH = 120;

    /**
     * The fastest the model is asked to go; the rest of the pace is added afterwards by {@link TimeStretch}, which
     * keeps the pitch. A slower pace (the speed slider below about 18) is rendered by the model itself, so nothing
     * is ever slowed down after rendering.
     * <p>
     * WHY 1.0, the model's own pace: slower, it draws each piece out and repeats or swallows words more often. On
     * 14 sentences (8 Italian, 6 English) x 20 seeds, transcribed by Parakeet ({@code SupertonicSeedBenchmark},
     * 2026-12-10), voice F2 repeated 126 Italian words at 0.85 and 44 at 1.0. LILY was the same at both. WHY not
     * faster: above its own pace the model keeps the clip's length but renders the last word as silence
     * ("Preparing for FTL" came out "Preparing for F" two times in three at 1.15). At 1.0 that was once one in
     * ten, before the streamed pieces and the {@code max_len} below 200; the benchmark lost no last word in 1120
     * renders, both voices and both paces.
     */
    private static final float MAX_MODEL_SPEED = 1.0f;

    private static volatile SupertonicTTS instance;

    private SupertonicTTS() {
    }

    public static SupertonicTTS getInstance() {
        if (instance == null) {
            synchronized (SupertonicTTS.class) {
                if (instance == null) instance = new SupertonicTTS();
            }
        }
        return instance;
    }

    @Override
    protected TtsProvider provider() {
        return TtsProvider.SUPERTONIC;
    }

    @Override
    protected void generate(
            OfflineTts tts, String text, int sid, float speed, Language language, Consumer<float[]> onChunk) {
        synthesize(tts, text, sid, speed, language, onChunk, null, null);
    }

    /** The pace the model renders at, for the commander's {@link VoiceTuning#pace()}. */
    static float modelPace(float speed) {
        return Math.min(speed * SPEED_MULTIPLIER, MAX_MODEL_SPEED);
    }

    /** How much {@link TimeStretch} speeds the model's audio up afterwards: 1 when the model alone is fast enough. */
    static double stretchRate(float speed) {
        return speed * SPEED_MULTIPLIER / modelPace(speed);
    }

    /**
     * Renders one sentence, handing {@code onChunk} each piece sherpa streams, its silent edges trimmed and its
     * pace raised to the commander's. Package-private for the listening harness ({@code SupertonicTTSAudioTest}),
     * which also watches the untrimmed pieces ({@code onRawChunk}) and fixes the noise ({@code seed}); production
     * passes null for both.
     *
     * <p>WHY each piece is stretched on its own: after {@link ChunkSilenceTrimmer} every piece starts and ends in
     * its kept near-silence, so a seam there cannot be heard, and the pieces need no shared state.
     */
    GeneratedAudio synthesize(OfflineTts tts, String text, int sid, float speed, Language language,
                              Consumer<float[]> onChunk, Consumer<float[]> onRawChunk, Integer seed) {
        GenerationConfig genConfig = new GenerationConfig();
        genConfig.setSid(sid);
        genConfig.setSpeed(modelPace(speed));
        genConfig.setNumSteps(NUM_STEPS);
        Map<String, String> extra = new HashMap<>();
        extra.put("lang", supertonicLangCode(language));
        extra.put("max_len", Integer.toString(MAX_CHUNK_LENGTH));
        if (seed != null) {
            extra.put("seed", Integer.toString(seed));
        }
        genConfig.setExtra(extra);
        int sampleRate = tts.getSampleRate();
        double rate = stretchRate(speed);
        // WHY caught here: the callback runs inside native code, and a Java exception thrown back into it leaves
        // sherpa running with an exception pending. The first failure is kept, later pieces are dropped, and it
        // is rethrown once sherpa has returned.
        AtomicReference<RuntimeException> failure = new AtomicReference<>();
        AtomicBoolean firstPiece = new AtomicBoolean(true);
        GeneratedAudio audio = tts.generateWithConfigAndCallback(text, genConfig, samples -> {
            if (failure.get() != null) {
                return;
            }
            try {
                if (onRawChunk != null) {
                    onRawChunk.accept(samples);
                }
                float[] trimmed = ChunkSilenceTrimmer.trimEdges(
                        samples, sampleRate, !firstPiece.getAndSet(false));
                onChunk.accept(TimeStretch.speedUp(trimmed, sampleRate, rate));
            } catch (RuntimeException e) {
                failure.set(e);
            }
        });
        if (failure.get() != null) {
            throw failure.get();
        }
        return audio;
    }

    @Override
    protected String textForSynthesis(String text, Language language) {
        String normalized = SupertonicTextNormalizer.normalize(text, language);
        // WHY last: the number words and spelled letters the normalizer writes need their stress too.
        return language == Language.RU ? RussianStress.mark(normalized) : normalized;
    }

    /**
     * Split only on sentence-ending punctuation. Keeping comma clauses together lets Supertonic control the
     * comma pause through its own prosody instead of adding a queue boundary and gap. A sentence too long to
     * wait for is split by sherpa ({@link #MAX_CHUNK_LENGTH}) and streamed piece by piece.
     */
    @Override
    protected String sentenceBoundary() {
        return SENTENCE_BOUNDARY;
    }

    @Override
    protected String defaultVoiceName() {
        return SupertonicVoices.DEFAULT_VOICE.name();
    }

    @Override
    protected boolean isInTheCast(String voiceName) {
        return Arrays.stream(SupertonicVoices.values()).anyMatch(voice -> voice.name().equals(voiceName));
    }

    @Override
    protected int sidOf(String voiceName) {
        return voiceOf(voiceName).getSid();
    }

    @Override
    protected VoiceTuning tuningOf(String voiceName) {
        return SupertonicVoiceTuningManager.getInstance().tuningOf(voiceOf(voiceName));
    }

    private SupertonicVoices voiceOf(String voiceName) {
        return voiceName != null
                ? SupertonicVoices.voiceOrDefault(voiceName)
                : systemSession.getSupertonicVoice();
    }

    /**
     * The ship's own voice is never drawn for a stranger, and neither is any voice the active ship's crew officers
     * speak in: an NPC must not sound like the XO.
     */
    @Override
    protected String radioVoiceNameFor(String speakerKey, Set<String> reserved) {
        return SupertonicVoices.radioVoiceFor(speakerKey, systemSession.getSupertonicVoice().name(),
                withOfficerVoices(reserved)).name();
    }

    private static Set<String> withOfficerVoices(Set<String> reserved) {
        Set<String> officers = Crew.officerVoices();
        if (officers.isEmpty()) return reserved;
        Set<String> all = new HashSet<>(officers);
        if (reserved != null) all.addAll(reserved);
        return all;
    }

    // -- Engine construction ---------------------------------------------------

    /**
     * The language code Supertonic reads the text with, passed per-call via {@link GenerationConfig#setExtra}
     * rather than baked into the model at build time (see {@link #buildOfflineTts()}). Supertonic
     * ships one multilingual model covering every language this app supports, Cyrillic included - which is
     * why it voices every game client's radio chatter (see {@link elite.intel.ai.mouth.RadioVoicing}).
     */
    private static String supertonicLangCode(Language language) {
        return switch (language) {
            case RU -> "ru";
            case UK -> "uk";
            case FR -> "fr";
            case ES -> "es";
            case IT -> "it";
            case DE -> "de";
            case PT, PTBZ -> "pt";
            default -> "en";
        };
    }

    @Override
    protected OfflineTts buildOfflineTts() {
        return buildOfflineTts(null);
    }

    /**
     * Builds the engine with the given voice styles file in place of the model's own {@code voice.bin}, or the
     * model's own when {@code voiceStyle} is null.
     * <p>
     * WHY a seam: the seed benchmark renders through voices edited outside the app (one voice's timbre with
     * another's pacing) to tell which half of a voice makes it repeat words.
     */
    OfflineTts buildOfflineTts(Path voiceStyle) {
        // WHY here: the synthesis thread asks for a voice's tuning on every sentence, and every request is respelled
        // by the pronunciation list as it arrives. Neither should wait on its table the first time.
        SupertonicVoiceTuningManager.getInstance().load();
        PronunciationManager.getInstance().load();
        if (systemSession.getLanguage() == Language.RU || RadioVoicing.transmissionLanguage() == Language.RU) {
            RussianStress.warmUp();
        }
        Path modelDir = AppPaths.getTtsModelDir().resolve("sherpa-onnx-supertonic-3-tts-int8-2026-05-11");
        if (!Files.exists(modelDir)) {
            throw new IllegalStateException(
                    "Supertonic model missing at: " + modelDir +
                            " - run the installer to download TTS models.");
        }
        validateModelAssets(modelDir);

        OfflineTtsSupertonicModelConfig supertonic = OfflineTtsSupertonicModelConfig.builder()
                .setDurationPredictor(AppPaths.toNativePath(modelDir.resolve("duration_predictor.int8.onnx")))
                .setTextEncoder(AppPaths.toNativePath(modelDir.resolve("text_encoder.int8.onnx")))
                .setVectorEstimator(AppPaths.toNativePath(modelDir.resolve("vector_estimator.int8.onnx")))
                .setVocoder(AppPaths.toNativePath(modelDir.resolve("vocoder.int8.onnx")))
                .setTtsJson(AppPaths.toNativePath(modelDir.resolve("tts.json")))
                .setUnicodeIndexer(AppPaths.toNativePath(modelDir.resolve("unicode_indexer.bin")))
                .setVoiceStyle(AppPaths.toNativePath(voiceStyle != null ? voiceStyle : modelDir.resolve("voice.bin")))
                .build();

        OfflineTtsModelConfig modelConfig = OfflineTtsModelConfig.builder()
                .setSupertonic(supertonic)
                .setNumThreads(2)
                .setDebug(false)
                .setProvider("cpu")
                .build();

        OfflineTtsConfig config = OfflineTtsConfig.builder()
                .setModel(modelConfig)
                .setMaxNumSentences(1)
                .build();

        return new OfflineTts(config);
    }

    static void validateModelAssets(Path modelDir) {
        Path voiceStyle = modelDir.resolve("voice.bin");
        Path unicodeIndexer = modelDir.resolve("unicode_indexer.bin");
        StringBuilder missing = new StringBuilder();
        if (!Files.isRegularFile(voiceStyle)) {
            missing.append(voiceStyle);
        }
        if (!Files.isRegularFile(unicodeIndexer)) {
            if (!missing.isEmpty()) {
                missing.append(", ");
            }
            missing.append(unicodeIndexer);
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Supertonic model assets missing: " + missing
                    + " - run the installer to download TTS models.");
        }
    }
}
