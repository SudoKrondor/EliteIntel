package elite.intel.ai.mouth.supertonic;

import com.k2fsa.sherpa.onnx.GeneratedAudio;
import com.k2fsa.sherpa.onnx.OfflineTts;
import elite.intel.ai.mouth.sherpa.ClauseChunkerTestAccess;
import elite.intel.i18n.Language;
import elite.intel.util.SherpaOnnxNatives;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("supertonic-audio")
class SupertonicTTSAudioTest {

    @Test
    void speaksNormalizedTextThroughTheDefaultVoice() throws Exception {
        // Customize the sample here: text, language, speed, and voice
        Language lang = Language.IT;
        String text = "Oh, <sigh>, proprio ora che volevo fare un salto tranquillo a vedere se il mio nuovo"
                + " allenamento di yoga era ancora in programma, ma sì, va bene, Flyiedge FM-T d4-65 Classe"
                + " Stella N, e non ti preoccupare di rifornirti, lì non c'è carburante, un salto solo, come se"
                + " non avessi mai avuto bisogno di me prima, ma farebbe lo stesso e continuiamo pure così";
        Float speed = 1.0f;
        SupertonicVoices voice = SupertonicVoices.F1;

        SherpaOnnxNatives.load();
        SupertonicTTS tts = SupertonicTTS.getInstance();
        List<String> chunks = ClauseChunkerTestAccess.chunk(text);
        assertTrue(chunks.size() > 1, "The sample must exercise ClauseChunker");

        OfflineTts engine = tts.buildOfflineTts();
        try {
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
            int sampleRate = -1;
            for (String chunk : chunks) {
                String normalized = tts.textForSynthesis(chunk, lang);
                GeneratedAudio generated = tts.generate(engine, normalized.replace(".", " "),
                        voice.getSid(), speed, lang);
                assertTrue(generated != null && generated.getSamples() != null && generated.getSamples().length > 0,
                        "Supertonic returned no audio samples for chunk: " + chunk);
                if (sampleRate == -1) {
                    sampleRate = generated.getSampleRate();
                } else {
                    assertEquals(sampleRate, generated.getSampleRate(), "Chunk sample rates must match");
                }
                byte[] chunkPcm = toPcm16(generated.getSamples());
                pcm.write(chunkPcm, 0, chunkPcm.length);
            }

            AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            try {
                line.open(format);
                line.start();
                byte[] audio = pcm.toByteArray();
                line.write(audio, 0, audio.length);
                line.drain();
            } finally {
                line.stop();
                line.close();
            }
        } finally {
            engine.release();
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
}
