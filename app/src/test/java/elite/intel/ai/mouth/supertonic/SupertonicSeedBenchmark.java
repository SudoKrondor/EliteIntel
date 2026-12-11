package elite.intel.ai.mouth.supertonic;

import com.k2fsa.sherpa.onnx.OfflineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig;
import com.k2fsa.sherpa.onnx.OfflineTts;
import elite.intel.ai.mouth.SpeechEmotes;
import elite.intel.ai.mouth.VoiceTuning;
import elite.intel.i18n.Language;
import elite.intel.util.AppPaths;
import elite.intel.util.SherpaOnnxNatives;
import elite.intel.util.StringUtls;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Renders a set of sentences with Supertonic under many seeds and scores each render by ear-proxy: Parakeet
 * transcribes it, and the transcript is lined up word by word against the text the model was given. Words the
 * model left out count as swallowed, words it added (a repeat, a stutter) as extra.
 * <p>
 * WHY: sherpa draws a random seed for every sentence the app speaks, and the seed changes the render a lot - one
 * seed repeats a phrase, the next swallows one. A single listen proves nothing either way, so this counts how
 * often each seed goes wrong over many sentences. It also says whether a seed's score is a property of the seed at
 * all: the sentences are split in two halves, and a seed that is truly better scores well on both.
 * <p>
 * WHY the counts are only for comparing: Parakeet mishears names and writes some numbers as digits, so even a
 * perfect render scores above zero. That error is the same for every seed, and cancels out in a comparison.
 * <p>
 * Run with {@code ./gradlew app:supertonicSeedBenchmark}, options as {@code -P} properties (see that task in
 * {@code app/build.gradle}). Needs the Supertonic and Parakeet models in {@code distribution/}, no audio device.
 * Renders through the production path ({@link SupertonicTTS#synthesize}): normalizer, sentence split, trimmer,
 * pace and {@code max_len} exactly as the app uses them.
 */
final class SupertonicSeedBenchmark {

    private static final String DEFAULT_CORPUS = "/supertonic/seed-benchmark-corpus.txt";
    /** How many of the best seeds, and of the worst, are written out as WAV files to listen to. */
    private static final int SEEDS_TO_LISTEN = 3;

    private record Line(String id, Language language, String text) {
    }

    private record Score(int swallowed, int extra, boolean lastWordMissing, String transcript) {
        int errors() {
            return swallowed + extra;
        }
    }

    private SupertonicSeedBenchmark() {
    }

    public static void main(String[] args) throws Exception {
        int seedCount = Integer.parseInt(System.getProperty("seeds", "40"));
        SupertonicVoices voice = SupertonicVoices.voiceOrDefault(
                System.getProperty("voice", SupertonicVoices.DEFAULT_VOICE.name()));
        float pace = VoiceTuning.DEFAULT.withSpeed(
                Integer.parseInt(System.getProperty("speed", Integer.toString(VoiceTuning.DEFAULT_SPEED)))).pace();
        Set<Language> languages = languages(System.getProperty("languages", ""));
        Path outDir = Path.of(System.getProperty("outDir", "build/supertonic-seed-benchmark"));
        List<Line> lines = corpus(System.getProperty("corpus", ""), languages);
        if (lines.isEmpty()) throw new IllegalArgumentException("No sentences to render for " + languages);
        Files.createDirectories(outDir);

        SherpaOnnxNatives.load();
        SupertonicTTS tts = SupertonicTTS.getInstance();
        String voiceBin = System.getProperty("voiceBin", "");
        OfflineTts engine = tts.buildOfflineTts(voiceBin.isBlank() ? null : Path.of(voiceBin));
        OfflineRecognizer recognizer = parakeet();
        try {
            System.out.printf("Voice %s, pace %.2f, max_len %d, seeds 1-%d, %d sentences: %d renders%n",
                    voice.name(), pace, SupertonicTTS.MAX_CHUNK_LENGTH, seedCount, lines.size(),
                    seedCount * lines.size());
            Score[][] scores = new Score[lines.size()][seedCount + 1];
            long renderNanos = 0;
            long audioSamples = 0;
            try (PrintWriter csv = new PrintWriter(Files.newBufferedWriter(outDir.resolve("results.csv")))) {
                csv.println("seed,sentence,reference_words,swallowed,extra,last_word_missing,transcript");
                for (int s = 0; s < lines.size(); s++) {
                    Line line = lines.get(s);
                    List<String> reference = reference(tts, line);
                    for (int seed = 1; seed <= seedCount; seed++) {
                        long started = System.nanoTime();
                        float[] audio = render(tts, engine, line, voice, pace, seed);
                        renderNanos += System.nanoTime() - started;
                        audioSamples += audio.length;
                        Score score = score(tts, line.language(), reference,
                                transcribe(recognizer, audio, engine.getSampleRate()));
                        scores[s][seed] = score;
                        csv.printf("%d,%s,%d,%d,%d,%d,\"%s\"%n", seed, line.id(), reference.size(),
                                score.swallowed(), score.extra(), score.lastWordMissing() ? 1 : 0,
                                score.transcript().replace("\"", "'"));
                    }
                    csv.flush();
                    System.out.printf("  %s done%n", line.id());
                }
            }
            // WHY: a setting that renders better but slower than real time would stall the voice mid-sentence.
            String report = report(lines, scores, seedCount, voice, pace)
                    + String.format("Render time: %.2f s per second of speech (real-time factor; below 1 keeps up).%n",
                    renderNanos / 1e9 / (audioSamples / (double) engine.getSampleRate()))
                    + (voiceBin.isBlank() ? "" : "Voice styles from " + voiceBin + System.lineSeparator());
            Files.writeString(outDir.resolve("summary.txt"), report);
            System.out.println(report);
            writeListeningWavs(tts, engine, lines, scores, seedCount, voice, pace, outDir.resolve("wav"));
            System.out.println("Results in " + outDir.toAbsolutePath());
        } finally {
            engine.release();
            recognizer.release();
        }
    }

    /** One corpus line as the app would speak it: split into sentences, each rendered on its own, then joined. */
    private static float[] render(SupertonicTTS tts, OfflineTts engine, Line line, SupertonicVoices voice,
                                  float pace, int seed) {
        List<float[]> pieces = new ArrayList<>();
        for (String sentence : modelSentences(tts, line)) {
            tts.synthesize(engine, sentence, voice.getSid(), pace, line.language(), pieces::add, null, seed);
        }
        int length = pieces.stream().mapToInt(piece -> piece.length).sum();
        float[] joined = new float[length];
        int offset = 0;
        for (float[] piece : pieces) {
            System.arraycopy(piece, 0, joined, offset, piece.length);
            offset += piece.length;
        }
        return joined;
    }

    /** The sentences the model is handed, prepared as the app prepares them (see {@code SupertonicTTSAudioTest}). */
    private static List<String> modelSentences(SupertonicTTS tts, Line line) {
        String spoken = SpeechEmotes.voice(StringUtls.sanitizeTts(line.text()));
        List<String> sentences = new ArrayList<>();
        for (String sentence : spoken.split(SupertonicTTS.SENTENCE_BOUNDARY)) {
            if (sentence.isBlank()) continue;
            if (!sentences.isEmpty() && SpeechEmotes.isEmoteOnly(sentence)) {
                sentences.set(sentences.size() - 1, sentences.getLast() + " " + sentence);
            } else {
                sentences.add(sentence);
            }
        }
        return sentences.stream()
                .map(sentence -> tts.textForSynthesis(sentence, line.language()).replace(".", " "))
                .toList();
    }

    /** The words the model was asked to say; an emote tag is a sound, not a word. */
    private static List<String> reference(SupertonicTTS tts, Line line) {
        return words(String.join(" ", modelSentences(tts, line)).replaceAll("<[^>]*>", " "));
    }

    /**
     * WHY the transcript goes through the normalizer too: Parakeet writes "20%", "0.4" and "FTL" where the model was
     * asked to say the words. In the same written form, only what the model really left out or added differs.
     */
    private static Score score(SupertonicTTS tts, Language language, List<String> reference, String transcript) {
        List<String> heard = words(tts.textForSynthesis(transcript, language).replace(".", " "));
        int[] edits = alignment(reference, heard);
        boolean lastWordMissing = heard.isEmpty() || !heard.getLast().equals(reference.getLast());
        return new Score(edits[0], edits[1], lastWordMissing, transcript);
    }

    private static List<String> words(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}' ]", " ").split("\\s+"))
                .filter(word -> !word.isBlank())
                .toList();
    }

    /**
     * The cheapest word-level alignment of what was heard against what was asked: {deletions, insertions}.
     * WHY substitutions are not counted: they are mostly Parakeet mishearing a word the model did say.
     */
    private static int[] alignment(List<String> asked, List<String> heard) {
        int n = asked.size();
        int m = heard.size();
        int[][] cost = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) cost[i][0] = i;
        for (int j = 0; j <= m; j++) cost[0][j] = j;
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                int replace = cost[i - 1][j - 1] + (asked.get(i - 1).equals(heard.get(j - 1)) ? 0 : 1);
                cost[i][j] = Math.min(replace, Math.min(cost[i - 1][j], cost[i][j - 1]) + 1);
            }
        }
        int deletions = 0;
        int insertions = 0;
        int i = n;
        int j = m;
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0
                    && cost[i][j] == cost[i - 1][j - 1] + (asked.get(i - 1).equals(heard.get(j - 1)) ? 0 : 1)) {
                i--;
                j--;
            } else if (i > 0 && cost[i][j] == cost[i - 1][j] + 1) {
                deletions++;
                i--;
            } else {
                insertions++;
                j--;
            }
        }
        return new int[]{deletions, insertions};
    }

    private static String report(List<Line> lines, Score[][] scores, int seedCount, SupertonicVoices voice,
                                 float pace) {
        StringWriter text = new StringWriter();
        PrintWriter out = new PrintWriter(text);
        int[] seeds = IntStream.rangeClosed(1, seedCount).toArray();
        List<Integer> halfA = IntStream.range(0, lines.size()).filter(s -> s % 2 == 0).boxed().toList();
        List<Integer> halfB = IntStream.range(0, lines.size()).filter(s -> s % 2 == 1).boxed().toList();
        double[] onA = Arrays.stream(seeds).mapToDouble(seed -> total(scores, halfA, seed)).toArray();
        double[] onB = Arrays.stream(seeds).mapToDouble(seed -> total(scores, halfB, seed)).toArray();
        List<Integer> all = IntStream.range(0, lines.size()).boxed().toList();

        out.printf("%nSupertonic seed benchmark: voice %s, pace %.2f, max_len %d, %d seeds x %d sentences%n",
                voice.name(), pace, SupertonicTTS.MAX_CHUNK_LENGTH, seedCount, lines.size());
        out.println("Errors = words swallowed + words added (repeats, stutters), per Parakeet. Lower is better.");
        out.println();
        out.println("Per sentence (mean errors per render, renders with any error, worst render):");
        for (int s = 0; s < lines.size(); s++) {
            int sentence = s;
            int[] errors = Arrays.stream(seeds).map(seed -> scores[sentence][seed].errors()).toArray();
            out.printf("  %-5s %5.2f  %3d/%d  %2d   %s%n", lines.get(s).id(), Arrays.stream(errors).average().orElse(0),
                    Arrays.stream(errors).filter(e -> e > 0).count(), seedCount, Arrays.stream(errors).max().orElse(0),
                    abbreviate(lines.get(s).text()));
        }
        out.println();
        Integer[] ranked = Arrays.stream(seeds).boxed()
                .sorted(Comparator.comparingInt(seed -> total(scores, all, seed)))
                .toArray(Integer[]::new);
        out.println("Seeds, best first (seed: total errors over all sentences):");
        for (int k = 0; k < ranked.length; k++) {
            out.printf("  %3d: %3d%s", ranked[k], total(scores, all, ranked[k]), (k + 1) % 8 == 0 ? "\n" : "");
        }
        out.println();
        out.println();
        if (lines.size() < 2) {
            out.println("Does a seed's score carry over? Needs two sentences or more: the check compares a seed's "
                    + "score on one half of the sentences with its score on the other half.");
        } else {
            double rho = spearman(onA, onB);
            out.printf("Does a seed's score carry over? Spearman between its score on the odd and on the even sentences: "
                    + "%.2f%n", rho);
            out.println("  Near 1: some seeds really are better, and a fixed seed is worth choosing.");
            out.println("  Near 0: a seed's score is luck on these sentences, and a fixed seed would only make bad "
                    + "renders repeatable.");
            int[] bestOnA = Arrays.stream(seeds).boxed()
                    .sorted(Comparator.comparingDouble(seed -> onA[seed - 1]))
                    .limit(5).mapToInt(Integer::intValue).toArray();
            out.printf("  The 5 best seeds on the odd sentences %s score %.1f on the even ones, against %.1f for all "
                            + "seeds.%n", Arrays.toString(bestOnA),
                    Arrays.stream(bestOnA).mapToDouble(seed -> onB[seed - 1]).average().orElse(0),
                    Arrays.stream(onB).average().orElse(0));
        }
        long lastMissing = Arrays.stream(scores).flatMap(Arrays::stream).filter(score -> score != null)
                .filter(Score::lastWordMissing).count();
        out.printf("%nLast word not heard as written: %d of %d renders (includes Parakeet mishearing it).%n",
                lastMissing, (long) seedCount * lines.size());
        out.flush();
        return text.toString();
    }

    /** WAVs of the best and the worst seeds, every sentence, for the final judgement by ear. */
    private static void writeListeningWavs(SupertonicTTS tts, OfflineTts engine, List<Line> lines, Score[][] scores,
                                           int seedCount, SupertonicVoices voice, float pace, Path wavDir)
            throws IOException {
        List<Integer> all = IntStream.range(0, lines.size()).boxed().toList();
        List<Integer> ranked = IntStream.rangeClosed(1, seedCount).boxed()
                .sorted(Comparator.comparingInt(seed -> total(scores, all, seed)))
                .toList();
        Set<Integer> chosen = new LinkedHashSet<>(ranked.subList(0, Math.min(SEEDS_TO_LISTEN, ranked.size())));
        chosen.addAll(ranked.subList(Math.max(0, ranked.size() - SEEDS_TO_LISTEN), ranked.size()));
        for (String extra : System.getProperty("wavSeeds", "").split(",")) {
            if (!extra.isBlank()) chosen.add(Integer.parseInt(extra.trim()));
        }
        Files.createDirectories(wavDir);
        for (int seed : chosen) {
            String rank = ranked.indexOf(seed) < SEEDS_TO_LISTEN ? "best"
                    : ranked.indexOf(seed) >= ranked.size() - SEEDS_TO_LISTEN ? "worst" : "asked";
            for (Line line : lines) {
                float[] audio = render(tts, engine, line, voice, pace, seed);
                writeWav(wavDir.resolve(String.format("%s_seed%03d_%s.wav", rank, seed, line.id())), audio,
                        engine.getSampleRate());
            }
        }
        System.out.println("WAVs of seeds " + chosen + " in " + wavDir.toAbsolutePath());
    }

    private static int total(Score[][] scores, List<Integer> sentences, int seed) {
        return sentences.stream().mapToInt(s -> scores[s][seed].errors()).sum();
    }

    private static double spearman(double[] x, double[] y) {
        double[] rx = ranks(x);
        double[] ry = ranks(y);
        double meanX = Arrays.stream(rx).average().orElse(0);
        double meanY = Arrays.stream(ry).average().orElse(0);
        double covariance = 0;
        double varianceX = 0;
        double varianceY = 0;
        for (int i = 0; i < rx.length; i++) {
            covariance += (rx[i] - meanX) * (ry[i] - meanY);
            varianceX += (rx[i] - meanX) * (rx[i] - meanX);
            varianceY += (ry[i] - meanY) * (ry[i] - meanY);
        }
        return varianceX == 0 || varianceY == 0 ? 0 : covariance / Math.sqrt(varianceX * varianceY);
    }

    /** Ranks with ties sharing their mean rank, so many seeds on the same score do not fake an order. */
    private static double[] ranks(double[] values) {
        Integer[] order = IntStream.range(0, values.length).boxed()
                .sorted(Comparator.comparingDouble(i -> values[i])).toArray(Integer[]::new);
        double[] ranks = new double[values.length];
        int start = 0;
        while (start < order.length) {
            int end = start;
            while (end + 1 < order.length && values[order[end + 1]] == values[order[start]]) end++;
            double shared = (start + end) / 2.0;
            for (int k = start; k <= end; k++) ranks[order[k]] = shared;
            start = end + 1;
        }
        return ranks;
    }

    private static String transcribe(OfflineRecognizer recognizer, float[] audio, int sampleRate) {
        OfflineStream stream = recognizer.createStream();
        try {
            // WHY the half second of silence: without a tail, Parakeet tends to lose the last word it hears.
            stream.acceptWaveform(Arrays.copyOf(audio, audio.length + sampleRate / 2), sampleRate);
            recognizer.decode(stream);
            return recognizer.getResult(stream).getText();
        } finally {
            stream.release();
        }
    }

    private static OfflineRecognizer parakeet() {
        Path dir = AppPaths.getParakeetModelDir();
        OfflineTransducerModelConfig transducer = OfflineTransducerModelConfig.builder()
                .setEncoder(AppPaths.toNativePath(dir.resolve("encoder.int8.onnx")))
                .setDecoder(AppPaths.toNativePath(dir.resolve("decoder.int8.onnx")))
                .setJoiner(AppPaths.toNativePath(dir.resolve("joiner.int8.onnx")))
                .build();
        OfflineModelConfig model = OfflineModelConfig.builder()
                .setTransducer(transducer)
                .setTokens(AppPaths.toNativePath(dir.resolve("tokens.txt")))
                .setNumThreads(Math.max(1, Runtime.getRuntime().availableProcessors() / 2))
                .setProvider("cpu")
                .build();
        return new OfflineRecognizer(OfflineRecognizerConfig.builder()
                .setOfflineModelConfig(model)
                .setDecodingMethod("greedy_search")
                .build());
    }

    private static List<Line> corpus(String path, Set<Language> languages) throws IOException {
        List<String> rows;
        if (path.isBlank()) {
            try (InputStream in = SupertonicSeedBenchmark.class.getResourceAsStream(DEFAULT_CORPUS)) {
                if (in == null) throw new IllegalStateException("Missing test resource " + DEFAULT_CORPUS);
                rows = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            }
        } else {
            rows = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        }
        List<Line> lines = new ArrayList<>();
        for (String row : rows) {
            if (row.isBlank() || row.startsWith("#")) continue;
            int bar = row.indexOf('|');
            if (bar < 0) throw new IllegalArgumentException("Corpus line is not LANGUAGE|text: " + row);
            Language language = Language.valueOf(row.substring(0, bar).trim().toUpperCase(Locale.ROOT));
            if (!languages.isEmpty() && !languages.contains(language)) continue;
            long sameLanguage = lines.stream().filter(line -> line.language() == language).count();
            lines.add(new Line(language.name().toLowerCase(Locale.ROOT) + (sameLanguage + 1), language,
                    row.substring(bar + 1).trim()));
        }
        return lines;
    }

    private static Set<Language> languages(String list) {
        Set<Language> languages = new LinkedHashSet<>();
        for (String code : list.split(",")) {
            if (!code.isBlank()) languages.add(Language.valueOf(code.trim().toUpperCase(Locale.ROOT)));
        }
        return languages;
    }

    private static String abbreviate(String text) {
        return text.length() <= 60 ? text : text.substring(0, 57) + "...";
    }

    private static void writeWav(Path file, float[] samples, int sampleRate) throws IOException {
        byte[] pcm = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            int value = Math.round(Math.max(-1f, Math.min(1f, samples[i])) * Short.MAX_VALUE);
            pcm[2 * i] = (byte) value;
            pcm[2 * i + 1] = (byte) (value >> 8);
        }
        AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
        try (AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(pcm), format, samples.length)) {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, file.toFile());
        }
    }
}
