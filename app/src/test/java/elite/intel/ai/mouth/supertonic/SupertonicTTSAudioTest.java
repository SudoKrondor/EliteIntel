package elite.intel.ai.mouth.supertonic;

import com.k2fsa.sherpa.onnx.GeneratedAudio;
import com.k2fsa.sherpa.onnx.OfflineTts;
import elite.intel.ai.ears.Resampler;
import elite.intel.ai.mouth.SpeechEmotes;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.i18n.Language;
import elite.intel.util.SherpaOnnxNatives;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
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
    private static final int TEST_SEED = -1;

    private record QueuedChunk(byte[] pcm) {
    }

    private static final QueuedChunk END_OF_STREAM = new QueuedChunk(null);
    @Test
    void speaksNormalizedTextThroughTheDefaultVoice() throws Exception {
        // Customize the sample here: text, language, speed, and voice
        Language lang = Language.IT;
        float speed = 1.2f;
        SupertonicVoices voice = SupertonicVoices.F2;
        String probeText = "Mortale, taglia 113.350 crediti. Punto.";
        SherpaOnnxNatives.load();
        SupertonicTTS tts = SupertonicTTS.getInstance();

        OfflineTts engine = tts.buildOfflineTts();
        BlockingQueue<QueuedChunk> playbackQueue = new LinkedBlockingQueue<>();
        SourceDataLine line = null;
        Thread playbackThread = null;
        AtomicReference<Throwable> playbackFailure = new AtomicReference<>();
        AtomicLong writtenPcmBytes = new AtomicLong();
        try {
            AudioFormat format = new AudioFormat(PLAYBACK_SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            line = (SourceDataLine) AudioSystem.getLine(info);
            SourceDataLine playbackLine = line;
            AtomicBoolean generationReturned = new AtomicBoolean();
            AtomicLong queuedPcmBytes = new AtomicLong();
            CountDownLatch firstWriteStarted = new CountDownLatch(1);
            List<String> modelSentences = appModelSentences(tts, probeText, lang);
            assertTrue(modelSentences.size() > 1, "Playback should produce all sentences: " + probeText);
            line.open(format);
            line.start();
            playbackThread = new Thread(() -> {
                try {
                    while (true) {
                        QueuedChunk chunk = playbackQueue.take();
                        if (chunk == END_OF_STREAM) {
                            break;
                        }
                        firstWriteStarted.countDown();
                        writeFully(playbackLine, chunk.pcm(), writtenPcmBytes);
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
            for (String modelSentence : modelSentences) {
                callbackArrivedDuringGeneration.set(false);
                generationReturned.set(false);
                try {
                    GeneratedAudio generated = tts.synthesize(
                            engine,
                            modelSentence,
                            voice.getSid(),
                            speed,
                            lang,
                            samples -> {
                                if (!generationReturned.get()) {
                                    callbackArrivedDuringGeneration.set(true);
                                }
                                int sourceSampleRate = engine.getSampleRate();
                                byte[] chunkPcm = toPcm16(samples);
                                if (sourceSampleRate != PLAYBACK_SAMPLE_RATE) {
                                    chunkPcm = new Resampler(sourceSampleRate, PLAYBACK_SAMPLE_RATE, 1)
                                            .resample(chunkPcm, chunkPcm.length);
                                }
                                queuedPcmBytes.addAndGet(chunkPcm.length);
                                playbackQueue.add(new QueuedChunk(chunkPcm));
                                try {
                                    firstWriteStarted.await(10, TimeUnit.SECONDS);
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            },
                            samples -> {
                            },
                            TEST_SEED);
                    assertTrue(generated != null && generated.getSamples() != null
                                    && generated.getSamples().length > 0,
                            "Supertonic returned no final audio samples: " + modelSentence);
                } finally {
                    generationReturned.set(true);
                }
                assertTrue(callbackArrivedDuringGeneration.get(),
                        "Sherpa should stream before generation returns: " + modelSentence);
            }
            playbackQueue.offer(END_OF_STREAM);
            long playbackDurationMillis = queuedPcmBytes.get() * 1000L / (PLAYBACK_SAMPLE_RATE * 2L);
            playbackThread.join(Math.max(30_000L, playbackDurationMillis + 15_000L));
            assertTrue(!playbackThread.isAlive(), "Audio playback did not finish in time");
            assertTrue(playbackFailure.get() == null, "Playback failed: " + playbackFailure.get());
            assertTrue(writtenPcmBytes.get() == queuedPcmBytes.get(),
                    "Playback wrote " + writtenPcmBytes.get() + " of " + queuedPcmBytes.get() + " queued bytes");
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

    private static void writeFully(SourceDataLine line, byte[] pcm, AtomicLong writtenBytes) {
        int offset = 0;
        while (offset < pcm.length) {
            int written = line.write(pcm, offset, pcm.length - offset);
            if (written <= 0) {
                throw new IllegalStateException("Audio line stopped before the whole callback chunk was written");
            }
            offset += written;
            writtenBytes.addAndGet(written);
        }
    }

    private static List<String> appModelSentences(SupertonicTTS tts, String text, Language language) {
        String sanitizedText = SpeechEmotes.sanitizeForLocalSpeech(text);
        String spokenText = SpeechEmotes.voice(sanitizedText);
        String respelledText = PronunciationManager.getInstance().respelling(spokenText, language).text();
        List<String> sentences = new ArrayList<>();
        for (String sentence : respelledText.split(SupertonicTTS.SENTENCE_BOUNDARY)) {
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

}
