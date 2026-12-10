package elite.intel.ai.mouth.supertonic;

import com.k2fsa.sherpa.onnx.GeneratedAudio;
import com.k2fsa.sherpa.onnx.OfflineTts;
import elite.intel.ai.ears.Resampler;
import elite.intel.ai.mouth.SpeechEmotes;
import elite.intel.i18n.Language;
import elite.intel.util.SherpaOnnxNatives;
import elite.intel.util.StringUtls;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("supertonic-audio")
class SupertonicTTSAudioTest {
    private static final int PLAYBACK_SAMPLE_RATE = 24000;
    private static final float SILENCE_THRESHOLD = 0.005f;
    private static final int TEST_SEED = -1;

    private record QueuedChunk(byte[] pcm, ChunkDiagnostic diagnostic) {
    }

    private static final class ChunkDiagnostic {
        private final int index;
        private final long callbackNanos;
        private final long generationToCallbackNanos;
        private final int sampleCount;
        private final int sampleRate;
        private final int leadingQuietSamples;
        private final int trailingQuietSamples;
        private volatile long playbackStartNanos;
        private volatile long queueWaitNanos;

        private ChunkDiagnostic(
                int index, long callbackNanos, long generationToCallbackNanos, int sampleCount, int sampleRate,
                int leadingQuietSamples, int trailingQuietSamples) {
            this.index = index;
            this.callbackNanos = callbackNanos;
            this.generationToCallbackNanos = generationToCallbackNanos;
            this.sampleCount = sampleCount;
            this.sampleRate = sampleRate;
            this.leadingQuietSamples = leadingQuietSamples;
            this.trailingQuietSamples = trailingQuietSamples;
        }
    }

    private static final QueuedChunk END_OF_STREAM = new QueuedChunk(null, null);

    @Test
    void speaksNormalizedTextThroughTheDefaultVoice() throws Exception {
        // Customize the sample here: text, language, speed, and voice
        Language lang = Language.IT;
        float speed = 1.2f;
        SupertonicVoices voice = SupertonicVoices.F2;
        String probeText = "Oh, <sigh>, proprio ora che volevo fare un salto tranquillo a vedere se il mio nuovo" +
                        " allenamento di yoga era ancora in programma, ma sì, va bene, Flyiedge FM-T d4-65 Classe" +
                        " Stella N, e non ti preoccupare di rifornirti, lì non c'è carburante, un salto solo, come se" +
                        " non avessi mai avuto bisogno di me prima, ma farebbe lo stesso e continuiamo pure così";

        SherpaOnnxNatives.load();
        SupertonicTTS tts = SupertonicTTS.getInstance();

        OfflineTts engine = tts.buildOfflineTts();
        BlockingQueue<QueuedChunk> playbackQueue = new LinkedBlockingQueue<>();
        SourceDataLine line = null;
        Thread playbackThread = null;
        AtomicReference<Throwable> playbackFailure = new AtomicReference<>();
        List<ChunkDiagnostic> diagnostics = new ArrayList<>();
        AtomicLong rawCallbackPcmBytes = new AtomicLong();
        AtomicLong trimmedCallbackPcmBytes = new AtomicLong();
        AtomicLong writtenPcmBytes = new AtomicLong();
        AtomicInteger partialWriteCount = new AtomicInteger();
        try {
            AudioFormat format = new AudioFormat(PLAYBACK_SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            line = (SourceDataLine) AudioSystem.getLine(info);
            SourceDataLine playbackLine = line;
            AtomicBoolean generationReturned = new AtomicBoolean();
            AtomicBoolean playbackStartedDuringGeneration = new AtomicBoolean();
            AtomicInteger callbackCount = new AtomicInteger();
            AtomicLong queuedPcmBytes = new AtomicLong();
            CountDownLatch firstWriteStarted = new CountDownLatch(1);
            List<String> modelSentences = appModelSentences(tts, probeText, lang);
            assertTrue(modelSentences.size() == 1, "Playback input should be one sentence: " + probeText);
            String modelSentence = modelSentences.getFirst();
            line.open(format);
            line.start();
            playbackThread = new Thread(() -> {
                try {
                    while (true) {
                        long waitStartedNanos = System.nanoTime();
                        QueuedChunk chunk = playbackQueue.take();
                        long playbackStartedNanos = System.nanoTime();
                        if (chunk == END_OF_STREAM) {
                            break;
                        }
                        if (!generationReturned.get()) {
                            playbackStartedDuringGeneration.set(true);
                        }
                        chunk.diagnostic().queueWaitNanos = playbackStartedNanos - waitStartedNanos;
                        chunk.diagnostic().playbackStartNanos = playbackStartedNanos;
                        firstWriteStarted.countDown();
                        writeFully(playbackLine, chunk.pcm(), writtenPcmBytes, partialWriteCount);
                    }
                    playbackLine.drain();
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    playbackFailure.set(failure);
                } catch (RuntimeException failure) {
                    playbackFailure.set(failure);
                }
            }, "Supertonic-AudioTest-Playback");
            playbackThread.start();

            AtomicBoolean callbackArrivedDuringGeneration = new AtomicBoolean();
            AtomicLong generationStartedNanos = new AtomicLong();
            int generatedSampleCount;
            try {
                generationStartedNanos.set(System.nanoTime());
                GeneratedAudio generated = tts.synthesize(
                        engine,
                        modelSentence,
                        voice.getSid(),
                        speed,
                        lang,
                        samples -> {
                    trimmedCallbackPcmBytes.addAndGet(samples.length * 2L);
                    long callbackNanos = System.nanoTime();
                    if (!generationReturned.get()) {
                        callbackArrivedDuringGeneration.set(true);
                    }
                    int index = callbackCount.getAndIncrement();
                    int sourceSampleRate = engine.getSampleRate();
                    ChunkDiagnostic diagnostic = new ChunkDiagnostic(
                            index,
                            callbackNanos,
                            callbackNanos - generationStartedNanos.get(),
                            samples.length,
                            sourceSampleRate,
                            quietRun(samples, true),
                            quietRun(samples, false));
                    diagnostics.add(diagnostic);
                    byte[] chunkPcm = toPcm16(samples);
                    if (sourceSampleRate != PLAYBACK_SAMPLE_RATE) {
                        chunkPcm = new Resampler(sourceSampleRate, PLAYBACK_SAMPLE_RATE, 1)
                                .resample(chunkPcm, chunkPcm.length);
                    }
                    queuedPcmBytes.addAndGet(chunkPcm.length);
                    QueuedChunk queuedChunk = new QueuedChunk(chunkPcm, diagnostic);
                    playbackQueue.add(queuedChunk);
                    if (index == 0) {
                        try {
                            firstWriteStarted.await(10, TimeUnit.SECONDS);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                                }
                    }
                        },
                        samples -> rawCallbackPcmBytes.addAndGet(samples.length * 2L),
                        TEST_SEED);
                assertTrue(generated != null && generated.getSamples() != null
                        && generated.getSamples().length > 0,
                        "Supertonic returned no final audio samples for sentence: " + modelSentence);
                generatedSampleCount = generated.getSamples().length;
            } finally {
                generationReturned.set(true);
            }
            assertTrue(callbackArrivedDuringGeneration.get(), "Sherpa should stream before generation returns");
            playbackQueue.offer(END_OF_STREAM);
            long playbackDurationMillis = queuedPcmBytes.get() * 1000L / (PLAYBACK_SAMPLE_RATE * 2L);
            playbackThread.join(Math.max(30_000L, playbackDurationMillis + 15_000L));
            assertTrue(!playbackThread.isAlive(), "Audio playback did not finish in time");
            assertTrue(playbackFailure.get() == null, "Playback failed: " + playbackFailure.get());
            assertTrue(writtenPcmBytes.get() == queuedPcmBytes.get(),
                    "Playback wrote " + writtenPcmBytes.get() + " of " + queuedPcmBytes.get() + " queued bytes");
            printDiagnostics(diagnostics, probeText, modelSentence, speed, rawCallbackPcmBytes.get(),
                    trimmedCallbackPcmBytes.get(), writtenPcmBytes.get(), partialWriteCount.get(),
                    generatedSampleCount);
        } finally {
            try {
                playbackQueue.offer(END_OF_STREAM);
                if (playbackThread != null) {
                    playbackThread.join(30_000);
                    if (playbackThread.isAlive()) {
                        playbackThread.interrupt();
                        playbackThread.join();
                    }
                }
                engine.release();
            } finally {
                if (line != null) {
                    line.stop();
                    line.close();
                }
            }
        }
    }

    private static byte[] toPcm16(float[] samples) {
        byte[] pcm = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            int sample = Math.round(Math.max(-1.0f, Math.min(1.0f, samples[i])) * Short.MAX_VALUE);
            pcm[i * 2] = (byte) sample;
            pcm[i * 2 + 1] = (byte) (sample >>> 8);
        }
        return pcm;
    }

    private static void writeFully(
            SourceDataLine line, byte[] pcm, AtomicLong writtenBytes, AtomicInteger partialWriteCount) {
        int offset = 0;
        while (offset < pcm.length) {
            int written = line.write(pcm, offset, pcm.length - offset);
            if (written <= 0) {
                throw new IllegalStateException("Audio line stopped before the whole callback chunk was written");
            }
            if (written < pcm.length - offset) {
                partialWriteCount.incrementAndGet();
            }
            offset += written;
            writtenBytes.addAndGet(written);
        }
    }

    private static int quietRun(float[] samples, boolean fromStart) {
        int count = 0;
        for (int i = fromStart ? 0 : samples.length - 1;
             fromStart ? i < samples.length : i >= 0;
             i += fromStart ? 1 : -1) {
            if (Math.abs(samples[i]) > SILENCE_THRESHOLD) {
                break;
            }
            count++;
        }
        return count;
    }

    private static List<String> appModelSentences(SupertonicTTS tts, String text, Language language) {
        String spokenText = SpeechEmotes.voice(StringUtls.sanitizeTts(text));
        List<String> sentences = new ArrayList<>();
        for (String sentence : spokenText.split(SupertonicTTS.SENTENCE_BOUNDARY)) {
            if (sentence.isBlank()) continue;
            if (!sentences.isEmpty() && SpeechEmotes.isEmoteOnly(sentence)) {
                sentences.set(sentences.size() - 1, sentences.getLast() + " " + sentence);
            } else {
                sentences.add(sentence);
            }
        }

        List<String> modelSentences = new ArrayList<>(sentences.size());
        for (String sentence : sentences) {
            modelSentences.add(tts.textForSynthesis(sentence, language).replace(".", " "));
        }
        return List.copyOf(modelSentences);
    }

    private static void printDiagnostics(
            List<ChunkDiagnostic> diagnostics, String probeText, String modelSentence, float speed,
            long rawBytes, long trimmedBytes, long writtenBytes, int partialWriteCount,
            int generatedSampleCount) {
        System.out.printf(Locale.ROOT,
                "Audio test input speed=%.1f Sherpa pace=%.2f stretch rate=%.3f%n",
                speed, SupertonicTTS.modelPace(speed), SupertonicTTS.stretchRate(speed));
        int codePoints = modelSentence.codePointCount(0, modelSentence.length());
        String splitNote = codePoints > SupertonicTTS.MAX_CHUNK_LENGTH
                ? " (Sherpa splits internally)"
                : "";
        System.out.printf(Locale.ROOT, "App sentence input (Sherpa max_len=%d):%n",
                SupertonicTTS.MAX_CHUNK_LENGTH);
        System.out.printf(Locale.ROOT, "probe=%s codePoints=%d%s modelText=%s%n",
                probeText, codePoints, splitNote, modelSentence);
        System.out.printf(Locale.ROOT,
                "Callback PCM: raw=%d bytes, afterProcessing=%d bytes, written=%d bytes, partial writes=%d%n",
                rawBytes, trimmedBytes, writtenBytes, partialWriteCount);
        System.out.printf(Locale.ROOT, "Generated audio: seed=%d samples=%d%n", TEST_SEED, generatedSampleCount);
        System.out.printf(Locale.ROOT,
                "Callback audio diagnostics (edge silence threshold %.3f):%n", SILENCE_THRESHOLD);
        long previousCallbackNanos = 0;
        for (ChunkDiagnostic chunk : diagnostics) {
            double durationMs = chunk.sampleCount * 1000.0 / chunk.sampleRate;
            double leadingQuietMs = chunk.leadingQuietSamples * 1000.0 / chunk.sampleRate;
            double trailingQuietMs = chunk.trailingQuietSamples * 1000.0 / chunk.sampleRate;
            double callbackGapMs = previousCallbackNanos == 0 ? 0
                    : (chunk.callbackNanos - previousCallbackNanos) / 1_000_000.0;
            double queueWaitMs = chunk.queueWaitNanos / 1_000_000.0;
            double callbackToPlaybackMs = chunk.playbackStartNanos == 0 ? -1
                    : (chunk.playbackStartNanos - chunk.callbackNanos) / 1_000_000.0;
            double generationToCallbackMs = chunk.generationToCallbackNanos / 1_000_000.0;
            System.out.printf(Locale.ROOT,
                    "chunk=%d duration=%.0fms generationToCallback=%.0fms callbackGap=%.0fms queueWait=%.0fms"
                            + " callbackToPlayback=%.0fms leadingQuiet=%.0fms trailingQuiet=%.0fms%n",
                    chunk.index + 1, durationMs, generationToCallbackMs, callbackGapMs,
                    queueWaitMs, callbackToPlaybackMs,
                    leadingQuietMs, trailingQuietMs);
            previousCallbackNanos = chunk.callbackNanos;
        }
    }

}
