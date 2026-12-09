package elite.intel.ai.mouth.supertonic;

import com.k2fsa.sherpa.onnx.*;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.VoiceTuning;
import elite.intel.ai.mouth.sherpa.SherpaOnnxTTS;
import elite.intel.ai.mouth.supertonic.stress.RussianStress;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.db.managers.SupertonicVoiceTuningManager;
import elite.intel.i18n.Language;
import elite.intel.util.AppPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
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
    static final int MAX_CHUNK_LENGTH = 200;
    static final float WSOLA_NEUTRAL_TEMPO = 1f;
    private static final float WSOLA_NATIVE_PACE = 1f;
    private static final float MIN_MODEL_PACE = 0.9f;
    private static final float MAX_MODEL_PACE = 1.5f;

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
    protected GeneratedAudio generate(
            OfflineTts tts, String text, int sid, float speed, Language language, Consumer<float[]> onChunk) {
        return generateAtNativePace(tts, text, sid, speed, language, onChunk);
    }

    GeneratedAudio generateForTest(
            OfflineTts tts, String text, int sid, float speed, Language language, Consumer<float[]> onChunk) {
        return generateAtNativePace(tts, text, sid, speed, language, onChunk);
    }

    GeneratedAudio generateForTest(
            OfflineTts tts, String text, int sid, float speed, Language language,
            Consumer<float[]> onChunk, Consumer<float[]> onRawChunk, int seed) {
        return generateAtNativePace(tts, text, sid, speed, language, onChunk, onRawChunk, seed);
    }

    static float toModelPace(float speed) {
        return MIN_MODEL_PACE + (speed - 1f) * (MAX_MODEL_PACE - MIN_MODEL_PACE);
    }

    static float nativeModelPace() {
        return WSOLA_NATIVE_PACE;
    }

    static float wsolaTempo(float speed) {
        return toModelPace(speed) / WSOLA_NATIVE_PACE;
    }

    static boolean shouldUseWsola(float speed) {
        return Math.abs(wsolaTempo(speed) - WSOLA_NEUTRAL_TEMPO) > 1e-6f;
    }

    private GeneratedAudio generateAtNativePace(
            OfflineTts tts, String text, int sid, float speed, Language language, Consumer<float[]> onChunk) {
        return generateAtNativePace(tts, text, sid, speed, language, onChunk, null);
    }

    private GeneratedAudio generateAtNativePace(
            OfflineTts tts, String text, int sid, float speed, Language language,
            Consumer<float[]> onChunk, Consumer<float[]> onRawChunk) {
        return generateAtNativePace(tts, text, sid, speed, language, onChunk, onRawChunk, null);
    }

    private GeneratedAudio generateAtNativePace(
            OfflineTts tts, String text, int sid, float speed, Language language,
            Consumer<float[]> onChunk, Consumer<float[]> onRawChunk, Integer seed) {
        boolean timeStretch = shouldUseWsola(speed);
        float modelPace = nativeModelPace();
        GenerationConfig genConfig = new GenerationConfig();
        genConfig.setSid(sid);
        genConfig.setSpeed(modelPace);
        genConfig.setNumSteps(NUM_STEPS);
        Map<String, String> extra = new HashMap<>();
        extra.put("lang", supertonicLangCode(language));
        extra.put("max_len", Integer.toString(MAX_CHUNK_LENGTH));
        if (seed != null) {
            extra.put("seed", Integer.toString(seed));
        }
        genConfig.setExtra(extra);
        int sampleRate = tts.getSampleRate();
        GeneratedAudio audio;
        if (timeStretch) {
            double tempo = wsolaTempo(speed);
            try (SupertonicWsolaStream wsola = new SupertonicWsolaStream(tempo, sampleRate, samples -> {
                onChunk.accept(samples);
            })) {
                audio = tts.generateWithConfigAndCallback(text, genConfig, samples -> {
                    if (onRawChunk != null) {
                        onRawChunk.accept(samples);
                    }
                    wsola.write(ChunkSilenceTrimmer.trimEdges(samples, sampleRate));
                });
            }
        } else {
            audio = tts.generateWithConfigAndCallback(text, genConfig, samples -> {
                if (onRawChunk != null) {
                    onRawChunk.accept(samples);
                }
                float[] trimmed = ChunkSilenceTrimmer.trimEdges(samples, sampleRate);
                onChunk.accept(trimmed);
            });
        }
        if (audio == null || audio.getSamples() == null || audio.getSamples().length == 0) {
            throw new IllegalStateException("Supertonic returned empty audio for text: " + text);
        }
        return audio;
    }

    @Override
    protected String textForSynthesis(String text, Language language) {
        String normalized = SupertonicTextNormalizer.normalize(text, language);
        // WHY last: the number words and spelled letters the normalizer writes need their stress too.
        return language == Language.RU ? RussianStress.mark(normalized) : normalized;
    }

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

    @Override
    protected String radioVoiceNameFor(String speakerKey, Set<String> reserved) {
        return SupertonicVoices.radioVoiceFor(speakerKey, systemSession.getSupertonicVoice().name(), reserved).name();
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
                .setVoiceStyle(AppPaths.toNativePath(modelDir.resolve("voice.bin")))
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
