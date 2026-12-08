package elite.intel.ai.mouth.supertonic;

import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.AudioEvent;
import be.tarsos.dsp.AudioProcessor;
import be.tarsos.dsp.WaveformSimilarityBasedOverlapAdd;
import be.tarsos.dsp.io.TarsosDSPAudioFormat;
import be.tarsos.dsp.io.UniversalAudioInputStream;

import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

final class SupertonicWsolaStream implements AutoCloseable {

    private static final int SEQUENCE_MILLIS = 40;
    private static final int SEEK_WINDOW_MILLIS = 20;
    private static final int OVERLAP_MILLIS = 12;
    private static final int OUTPUT_CHUNK_MILLIS = 200;
    private static final int PIPE_BUFFER_BYTES = 256 * 1024;

    private final PipedInputStream input;
    private final PipedOutputStream output;
    private final Thread dispatcherThread;
    private final AtomicReference<Throwable> failure = new AtomicReference<>();
    private volatile boolean closed;

    SupertonicWsolaStream(double tempo, int sampleRate, Consumer<float[]> onChunk) {
        if (!Double.isFinite(tempo) || tempo <= 0 || Math.abs(tempo - 1.0) <= 1e-6) {
            throw new IllegalArgumentException("WSOLA tempo must be positive and different from 1");
        }
        if (sampleRate <= 0) {
            throw new IllegalArgumentException("Sample rate must be positive");
        }
        if (onChunk == null) {
            throw new IllegalArgumentException("WSOLA output callback is required");
        }

        try {
            input = new PipedInputStream(PIPE_BUFFER_BYTES);
            output = new PipedOutputStream(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create the WSOLA audio pipe", e);
        }

        WaveformSimilarityBasedOverlapAdd wsola = new WaveformSimilarityBasedOverlapAdd(
                new WaveformSimilarityBasedOverlapAdd.Parameters(
                        tempo, sampleRate, SEQUENCE_MILLIS, SEEK_WINDOW_MILLIS, OVERLAP_MILLIS));
        TarsosDSPAudioFormat format = new TarsosDSPAudioFormat(sampleRate, 16, 1, true, false);
        AudioDispatcher dispatcher = new AudioDispatcher(
                new UniversalAudioInputStream(input, format),
                wsola.getInputBufferSize(),
                wsola.getOverlap());
        wsola.setDispatcher(dispatcher);
        dispatcher.addAudioProcessor(wsola);
        dispatcher.addAudioProcessor(new OutputCollector(
                sampleRate * OUTPUT_CHUNK_MILLIS / 1000, onChunk));

        dispatcherThread = new Thread(() -> {
            try {
                dispatcher.run();
            } catch (RuntimeException | Error processingFailure) {
                failure.set(processingFailure);
            }
        }, "Supertonic-WSOLA");
        dispatcherThread.setDaemon(true);
        dispatcherThread.start();
    }

    synchronized void write(float[] samples) {
        if (closed) {
            throw new IllegalStateException("Cannot write to a finished WSOLA stream");
        }
        Throwable processingFailure = failure.get();
        if (processingFailure != null) {
            throw new IllegalStateException("WSOLA processing failed", processingFailure);
        }
        byte[] pcm = toPcm16(samples);
        try {
            output.write(pcm);
        } catch (IOException e) {
            throw new IllegalStateException("Could not write synthesized audio to WSOLA", e);
        }
    }

    @Override
    public void close() {
        synchronized (this) {
            if (closed) {
                return;
            }
            closed = true;
            try {
                output.close();
            } catch (IOException e) {
                throw new IllegalStateException("Could not finish the WSOLA input stream", e);
            }
        }

        try {
            dispatcherThread.join(30_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while finishing WSOLA processing", e);
        }
        if (dispatcherThread.isAlive()) {
            try {
                input.close();
            } catch (IOException e) {
                throw new IllegalStateException("Could not stop the WSOLA input stream", e);
            }
            dispatcherThread.interrupt();
            throw new IllegalStateException("WSOLA processing did not finish in time");
        }
        Throwable processingFailure = failure.get();
        if (processingFailure != null) {
            throw new IllegalStateException("WSOLA processing failed", processingFailure);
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

    private static final class OutputCollector implements AudioProcessor {
        private final float[] chunk;
        private final Consumer<float[]> onChunk;
        private int filled;

        private OutputCollector(int chunkSize, Consumer<float[]> onChunk) {
            this.chunk = new float[chunkSize];
            this.onChunk = onChunk;
        }

        @Override
        public boolean process(AudioEvent event) {
            float[] samples = event.getFloatBuffer();
            int offset = 0;
            while (offset < samples.length) {
                int copied = Math.min(samples.length - offset, chunk.length - filled);
                System.arraycopy(samples, offset, chunk, filled, copied);
                filled += copied;
                offset += copied;
                if (filled == chunk.length) {
                    onChunk.accept(chunk.clone());
                    filled = 0;
                }
            }
            return true;
        }

        @Override
        public void processingFinished() {
            if (filled > 0) {
                onChunk.accept(Arrays.copyOf(chunk, filled));
                filled = 0;
            }
        }
    }
}
