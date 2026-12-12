package elite.intel.ai.mouth.sherpa;

import com.google.common.eventbus.Subscribe;
import com.k2fsa.sherpa.onnx.OfflineTts;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import elite.intel.ai.ears.AudioDeviceEnumerator;
import elite.intel.ai.ears.Resampler;
import elite.intel.ai.mouth.*;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.TTSInterruptEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.ai.mouth.supertonic.SupertonicBoost;
import elite.intel.db.managers.PronunciationManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.ui.event.AiResponseLogEvent;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * The offline TTS pipeline every sherpa-onnx engine runs on: sentence splitting, a synthesis queue, a
 * playback queue, interrupts, the persistent audio line, the MAIN / RADIO roles and the ducking under
 * {@link MainVoicePlaybackGate}. Synthesis of sentence N+1 overlaps with playback of sentence N.
 * <p>
 * An engine ({@code SupertonicTTS}) supplies only what differs between models: how the
 * {@link OfflineTts} is built and whether it has to be rebuilt on a language switch, how one sentence is
 * generated, where a sentence ends, and its own voice cast. Everything about queues, threads, handles and
 * the audio line lives here.
 * <p>
 * Each concrete engine is a singleton holding exactly one {@code OfflineTts} per process lifetime; see
 * {@link #stop()} for why that handle is never released.
 */
public abstract class SherpaOnnxTTS implements MouthInterface {

    /**
     * The rate the rest of the mouth pipeline is fixed at (declicker, radio filter, playback line). A model
     * that generates at another rate is resampled to this one, so nothing downstream sees a second rate.
     */
    protected static final int SAMPLE_RATE = 24000;

    /**
     * The least time between the end of one sentence and the start of the next, whether both are in one reply or
     * the second is the next reply. WHY: each sentence is its own clip with its silent edges trimmed, and the next
     * one is usually rendered before this one has played, so they ran together with about 60 ms between them and
     * two sentences were heard as one (Italian testers, 2026-12-12). WHY measured at playback, not from the full
     * stop: a reply need not end in one, and the boundary between two replies has none to see. The split itself
     * stays on {@code [.!?]} plus a space, so a decimal ("3.4") is never cut.
     */
    static final int SENTENCE_PAUSE_MILLIS = 400;
    /** The silence every clip starts with, so the line opens on silence and not on the first consonant. */
    private static final int LINE_START_MILLIS = 30;

    /**
     * MAIN: the primary voice engine (handles all narration, and radio too when it is also the radio engine,
     * through one queue).
     * RADIO: a radio-only engine that runs alongside a main mouth of another engine (Google, or the other
     * local engine), handling only radio transmissions and ducking behind the main voice via
     * {@link MainVoicePlaybackGate}. Each transmission is read in the language its publisher says it is written in
     * (see {@link #languageOf(VocalisationRequestEvent)}).
     */
    public enum Role {MAIN, RADIO}

    protected final Logger log = LogManager.getLogger(getClass());
    private final String engineName = getClass().getSimpleName();

    private volatile Role role = Role.MAIN;
    /**
     * Whether this engine owns the radio channel, decided at {@link #start()} - see {@link RadioVoicing}.
     */
    private volatile boolean voicesRadio;

    private final AtomicBoolean interruptRequested = new AtomicBoolean(false);
    private final AtomicLong interruptGeneration = new AtomicLong(0);
    private final AtomicReference<SourceDataLine> currentLine = new AtomicReference<>();
    private final AtomicReference<SynthesisTask> currentSynthesis = new AtomicReference<>();
    private final AtomicReference<PlaybackTask> currentPlayback = new AtomicReference<>();
    private final AtomicReference<MainPlaybackSession> activeMainPlayback = new AtomicReference<>();

    /**
     * One sentence waiting for synthesis. {@code language} is the one the text is written in: the commander's
     * for everything we say ourselves, the game client's for a transmission relayed from the journal (see
     * {@link #languageOf(VocalisationRequestEvent)}).
     */
    private record SynthesisTask(String text, String voiceName, boolean isRadio, Language language,
                                 long generation, boolean firstSentence, boolean lastSentence,
                                 TransmissionAudio.Options effects, VocalisationHandle handle) {
    }

    /**
     * Synthesized PCM paired with an optional completion future from the originating request.
     */
    private record PlaybackTask(byte[] pcm, long generation, boolean startsStream, boolean endsStream,
                                boolean lastSentence, VocalisationHandle handle) {
    }

    private record MainPlaybackSession(VocalisationHandle handle, long generation) {
    }

    // Stage 1: raw sentence strings waiting for synthesis
    private final BlockingQueue<SynthesisTask> synthesisQueue = new LinkedBlockingQueue<>();
    // Stage 2: synthesized PCM waiting for playback
    private final BlockingQueue<PlaybackTask> playbackQueue = new LinkedBlockingQueue<>();

    protected final SystemSession systemSession = SystemSession.getInstance();
    private SourceDataLine persistentLine;
    private volatile boolean running = false;
    private Thread synthesisThread;
    private Thread playbackThread;
    private OfflineTts tts;
    /** When the last sentence played out, by {@link System#nanoTime()}; 0 before any. Playback thread only. */
    private long lastSentenceEndNanos;

    protected SherpaOnnxTTS() {
    }

    // -- What an engine supplies -----------------------------------------------

    /**
     * The provider this engine is, for the radio-engine decision at start.
     */
    protected abstract TtsProvider provider();

    /**
     * Builds the native engine. Called once per process: the model takes the language on every generate call.
     */
    protected abstract OfflineTts buildOfflineTts();

    /**
     * Renders one sentence, streaming its audio to {@code onChunk} as it is made, and returns once it is all
     * rendered. The pieces are mono float samples at the model's own rate ({@code tts.getSampleRate()}), in
     * order, each starting and ending where a seam cannot be heard; the pipeline plays them as they come.
     *
     * @param speed 1.0 is the model's own pace; the voice's {@link VoiceTuning#pace()} as the commander set it
     */
    protected abstract void generate(
            OfflineTts tts, String text, int sid, float speed, Language language, Consumer<float[]> onChunk);

    /**
     * The numbers this voice would misread, in words - while their sign and point are still there, since
     * {@link #spokenText} removes every dot afterwards. An override may spell out more than this, but leaves
     * the dots to {@code spokenText}.
     */
    protected String textForSynthesis(String text, Language language) {
        return SignedAndDecimalNumbers.inWords(text, language);
    }

    /**
     * The regex a transmission is split on, one queue entry per piece.
     */
    protected abstract String sentenceBoundary();

    /**
     * The voice a ship gets from this engine until the commander picks one, and the voice a stored name
     * this engine no longer carries collapses to.
     */
    protected abstract String defaultVoiceName();

    protected abstract boolean isInTheCast(String voiceName);

    /**
     * The speaker index for a voice name, or for the active ship's own voice when {@code voiceName} is null.
     */
    protected abstract int sidOf(String voiceName);

    /**
     * The speed, volume trim and EQ for a voice name, or for the active ship's own voice when {@code voiceName}
     * is null. Asked once per sentence on the synthesis thread, so it must not touch the database: the
     * engine loads what it needs in {@link #buildOfflineTts()}.
     */
    protected abstract VoiceTuning tuningOf(String voiceName);

    /**
     * The voice for a radio transmission from {@code speakerKey}: the same speaker draws the same voice, a
     * transmission with no speaker draws at random, and neither is ever the ship's own voice or one reserved
     * for a carrier.
     */
    protected abstract String radioVoiceNameFor(String speakerKey, Set<String> reserved);

    // -- Lifecycle -------------------------------------------------------------

    /**
     * Sets whether this engine acts as the main mouth or the radio-only engine. Must be set before
     * {@link #start()}; a running engine keeps its role until the next stop/start cycle.
     */
    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public synchronized void start() {
        if (running) return;
        log.info("{}.start() called from thread: {}", engineName, Thread.currentThread().getName());
        try {
            SherpaOnnxNatives.load();
        } catch (Exception e) {
            log.error("{}: native lib load failed - TTS unavailable", engineName, e);
            return;
        }

        if (!ensureEngineBuilt()) return;

        voicesRadio = RadioVoicing.isRadioEngine(provider());
        running = true;
        completeQueuedSpeech();
        interruptRequested.set(false); // ← reset after stop() left it true

        synthesisThread = new Thread(this::processSynthesisQueue, engineName + "-Synthesis");
        synthesisThread.setDaemon(true);
        synthesisThread.start();

        playbackThread = new Thread(this::processPlaybackQueue, engineName + "-Playback");
        playbackThread.setDaemon(true);
        playbackThread.start();

        GameEventBus.register(this);
        log.info("{} started ({}, radio: {}) - default voice: {}", engineName, role, voicesRadio, defaultVoiceName());
        // Only the main voice greets on start; the radio-only engine stays silent (its greeting would
        // otherwise be voiced by the main mouth as a normal narration).
        if (role == Role.MAIN) {
            GameEventBus.publish(new AiVoxResponseEvent(StringUtls.greeting()));
        }
    }

    /**
     * The native engine, built on the first start and kept for the life of the process (see {@link #stop()}).
     *
     * @return false when the engine could not be built, which leaves this mouth stopped
     */
    private boolean ensureEngineBuilt() {
        if (tts != null) return true;
        try {
            tts = buildOfflineTts();
            return true;
        } catch (Exception e) {
            log.error("{}: engine init failed", engineName, e);
            return false;
        }
    }

    @Override
    public synchronized void stop() {
        running = false;
        try {
            GameEventBus.unregister(this);
        } catch (IllegalArgumentException ignored) {
            log.warn("{} is not registered on event bus, ignore", engineName);
        }
        interruptGeneration.incrementAndGet();
        interruptRequested.set(true);
        completeAllSpeech();

        if (persistentLine != null && persistentLine.isOpen()) {
            try {
                persistentLine.stop();
                persistentLine.flush();
            } catch (Exception ignored) {
            }
        }

        if (synthesisThread != null) {
            synthesisThread.interrupt();
            try {
                synthesisThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                synthesisThread = null;
            }
        }
        if (playbackThread != null) {
            playbackThread.interrupt();
            try {
                playbackThread.join(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                playbackThread = null;
            }
        }

        closePersistentLine();

        // WHY tts is NOT released here: tts.release() crashed in an earlier engine's lexicon destructor
        // (SIGSEGV) due to shared native state with ONNX Runtime, and it is not proven safe for Supertonic.
        // Every engine is a singleton with exactly one OfflineTts per process lifetime, and native memory is
        // reclaimed when the process exits.
    }

    // -- MouthInterface --------------------------------------------------------

    @Override
    public void interruptAndClear() {
        interruptGeneration.incrementAndGet();
        interruptRequests(null);

        log.info("{} interrupted and queues cleared", engineName);
    }

    @Subscribe
    public void shutUp(TTSInterruptEvent event) {
        if (event.requestId() == null) {
            interruptAndClear();
        } else {
            interruptRequests(event.requestId());
        }
    }

    @Override
    @Subscribe
    public void onVoiceProcessEvent(VocalisationRequestEvent event) {
        // In RADIO role this engine runs alongside a non-local main mouth and voices radio only;
        // normal narration belongs to the main mouth. In MAIN role it handles everything, radio included,
        // when it is also the radio engine (see RadioVoicing). A local voice audition is this engine's in
        // either role: the voice being tuned is one of ours even when Google is the main mouth.
        if (role == Role.RADIO && !event.isRadio() && !event.isLocalVoiceAudition()) return;
        if (event.isRadio() && !voicesRadio) return;
        if (!running) {
            return;
        }
        VocalisationHandle handle = event.handle();
        if (!handle.claimForPlayback()) {
            return;
        }

        try {
            String sanitizedText = StringUtls.sanitizeTts(event.getText());
            String shownText = SpeechEmotes.strip(sanitizedText);
            if (shownText.isBlank()) {
                handle.fail(new IllegalArgumentException("Vocalisation text is blank after TTS sanitization"));
                return;
            }
            // WHY never on radio: the emotes are VEGA's, asked for by her personality - a stranger's
            // transmission has no reason to carry one, and nothing would have asked for it.
            String spokenText = event.isRadio() ? shownText : SpeechEmotes.voice(sanitizedText);
            Language language = languageOf(event);
            String respelledText = respelledForVoice(event, spokenText, language);

            GameEventBus.publish(new PlayBeepEvent(AudioPlayer.BEEP_2));
            UiBus.publish(new AiResponseLogEvent(shownText, event.getSpeaker()));

            String[] allSentences = respelledText.split(sentenceBoundary());
            List<String> sentences = new ArrayList<>();
            for (String sentence : allSentences) {
                if (sentence.isBlank()) continue;
                // A laugh after the full stop splits off on its own; it belongs to the sentence it reacts to.
                if (!sentences.isEmpty() && SpeechEmotes.isEmoteOnly(sentence)) {
                    sentences.set(sentences.size() - 1, sentences.getLast() + " " + sentence);
                } else {
                    sentences.add(sentence);
                }
            }
            if (sentences.isEmpty()) {
                handle.fail(new IllegalArgumentException("Vocalisation contains no speakable sentences"));
                return;
            }
            long generation = interruptGeneration.get();
            // One voice for the whole transmission: the draw happens here, not per sentence, or a station
            // would change speaker mid-message.
            String voiceName = resolveVoiceName(event);
            // WHY opt-in, and decided once per request: the ship voice used to be filtered whenever the commander
            // left the main ship, and the effect varied too much across voices and audio hardware - subtle on one,
            // unintelligible on another. Now it is the commander's choice, and one message never changes treatment
            // half-way through.
            TransmissionAudio.Options effects = TransmissionAudio.forRequest(event);
            for (int i = 0; i < sentences.size(); i++) {
                boolean isLast = (i == sentences.size() - 1);
                if (!synthesisQueue.offer(new SynthesisTask(
                        sentences.get(i), voiceName, event.isRadio(), language, generation,
                        i == 0, isLast, effects, handle))) {
                    handle.fail(new IllegalStateException(engineName + " synthesis queue rejected vocalisation"));
                    return;
                }
            }
        } catch (RuntimeException failure) {
            handle.fail(failure);
            log.warn("Failed to enqueue {} request", engineName, failure);
        }
    }

    /**
     * {@code spokenText} with the commander's pronunciation list applied in {@code language}, noted in the
     * {@link PronunciationTrail} for the support bundle.
     * <p>
     * WHY an audition is left as it is: it plays its text exactly as written, which is how the pronunciation dialog
     * lets the commander hear a word as the voice says it without the list.
     */
    static String respelledForVoice(VocalisationRequestEvent event, String spokenText, Language language) {
        if (event.isLocalVoiceAudition()) return spokenText;
        PronunciationList.Respelling respelling = PronunciationManager.getInstance().respelling(spokenText, language);
        PronunciationTrail.getInstance().record(language, respelling);
        return respelling.text();
    }

    private void interruptRequests(String requestId) {
        long liveGeneration = interruptGeneration.get();
        for (SynthesisTask task : new ArrayList<>(synthesisQueue)) {
            if (shouldInterrupt(task.handle(), task.generation(), requestId, liveGeneration)
                    && synthesisQueue.remove(task)) {
                task.handle().complete();
            }
        }
        for (PlaybackTask task : new ArrayList<>(playbackQueue)) {
            if (shouldInterrupt(task.handle(), task.generation(), requestId, liveGeneration)
                    && playbackQueue.remove(task)) {
                task.handle().complete();
            }
        }

        SynthesisTask synthesis = currentSynthesis.get();
        if (synthesis != null
                && shouldInterrupt(synthesis.handle(), synthesis.generation(), requestId, liveGeneration)) {
            synthesis.handle().complete();
        }
        MainPlaybackSession activeMain = activeMainPlayback.get();
        if (activeMain != null
                && shouldInterrupt(activeMain.handle(), activeMain.generation(), requestId, liveGeneration)) {
            endMainPlayback(activeMain.handle());
        }
        PlaybackTask playback = currentPlayback.get();
        if (playback == null
                || !shouldInterrupt(playback.handle(), playback.generation(), requestId, liveGeneration)) {
            return;
        }
        playback.handle().complete();
        interruptRequested.set(true);
        SourceDataLine line = currentLine.get();
        if (line != null && line.isOpen()) {
            line.stop();
            line.flush();
            line.start();
        }
    }

    private static boolean shouldInterrupt(
            VocalisationHandle handle,
            long taskGeneration,
            String requestId,
            long liveGeneration
    ) {
        if (!handle.interruptible()) {
            return false;
        }
        return requestId == null
                ? taskGeneration != liveGeneration
                : requestId.equals(handle.requestId());
    }

    private boolean isObsolete(VocalisationHandle handle, long taskGeneration) {
        if (handle.isDone()) {
            return true;
        }
        if (handle.interruptible() && taskGeneration != interruptGeneration.get()) {
            handle.complete();
            return true;
        }
        return false;
    }

    private void completeQueuedSpeech() {
        List<SynthesisTask> synthesis = new ArrayList<>();
        synthesisQueue.drainTo(synthesis);
        synthesis.forEach(task -> task.handle().complete());
        List<PlaybackTask> playback = new ArrayList<>();
        playbackQueue.drainTo(playback);
        playback.forEach(task -> task.handle().complete());
    }

    private void completeAllSpeech() {
        completeQueuedSpeech();
        SynthesisTask synthesis = currentSynthesis.get();
        if (synthesis != null) {
            synthesis.handle().complete();
        }
        PlaybackTask playback = currentPlayback.get();
        if (playback != null) {
            playback.handle().complete();
        }
        MainPlaybackSession activeMain = activeMainPlayback.get();
        if (activeMain != null) endMainPlayback(activeMain.handle());
    }

    private void failAllSpeech(Throwable failure) {
        List<SynthesisTask> synthesis = new ArrayList<>();
        synthesisQueue.drainTo(synthesis);
        synthesis.forEach(task -> task.handle().fail(failure));
        List<PlaybackTask> playback = new ArrayList<>();
        playbackQueue.drainTo(playback);
        playback.forEach(task -> task.handle().fail(failure));
        SynthesisTask activeSynthesis = currentSynthesis.get();
        if (activeSynthesis != null) {
            activeSynthesis.handle().fail(failure);
        }
        PlaybackTask activePlayback = currentPlayback.get();
        if (activePlayback != null) {
            activePlayback.handle().fail(failure);
        }
        MainPlaybackSession activeMain = activeMainPlayback.get();
        if (activeMain != null) endMainPlayback(activeMain.handle());
    }

    /**
     * The voice for one whole transmission, or {@code null} to use the ship's own.
     * <p>
     * A name this engine no longer carries collapses to {@link #defaultVoiceName()}. A cast may shrink - a
     * voice that breaks immersion is removed from it - but a carrier that was given that voice still has the
     * name stored in the database. Resolving it strictly would throw on the synthesis thread and drop the
     * line, so that carrier would fall silent for good with only a warning in the log. Drawing a stranger
     * instead would be worse in its own way: the draw happens once per transmission, so the commander's own
     * carrier would answer in a different voice every message, and being recognisable is the whole reason it
     * was given a voice. One fixed default keeps it one speaker until the commander picks again.
     * <p>
     * A transmission that names no voice is voiced by whoever the speaker's name maps to, so one NPC keeps one
     * voice; a transmission with no speaker either is a stranger, and draws at random.
     */
    private String resolveVoiceName(VocalisationRequestEvent event) {
        String named = event.getVoiceName();
        if (named == null) {
            // Keyed on the individual behind the transmission, so the same pirate keeps one voice for the
            // whole encounter instead of sounding like a fresh attacker on every line. Only an NPC pilot
            // carries a key; a station or a police wing has none and stays a stranger.
            return event.isRadio()
                    ? radioVoiceNameFor(event.getSpeakerKey(), event.getReservedVoices())
                    : null;
        }
        if (!isInTheCast(named)) {
            log.warn("{} no longer carries the voice '{}'; speaking as {} until it is picked again",
                    engineName, named, defaultVoiceName());
            return defaultVoiceName();
        }
        return named;
    }

    /**
     * The language the request's text is written in. A radio transmission says which, because a radio line can be
     * either the game client's prose relayed from the journal or a line we composed (a docking grant) in the
     * commander's language. A FrameShift Command announcement says which too, since FrameShift wrote it. Everything
     * else - narration, a carrier voice audition, a system callout - we wrote in the commander's language.
     * <p>
     * Supertonic takes the language per call, so each task is read in its own language.
     */
    private Language languageOf(VocalisationRequestEvent event) {
        Language stated = event.getTextLanguage();
        return stated != null ? stated : systemSession.getLanguage();
    }

    /**
     * The sentence as the model is handed it. Numbers the voice would misread go to words first, while their
     * sign and point are still there - in the task's language. Then dots go, or the voice says "dot" all the time.
     */
    private String spokenText(SynthesisTask task) {
        return textForSynthesis(task.text(), task.language()).replace(".", " ");
    }

    // -- Stage 1: Synthesis thread ---------------------------------------------

    private void processSynthesisQueue() {
        while (running) {
            SynthesisTask task = null;
            try {
                task = synthesisQueue.take();
                currentSynthesis.set(task);
                if (isObsolete(task.handle(), task.generation())) {
                    continue;
                }

                resetNumericLocale();
                VoiceTuning tuning = tuningOf(task.voiceName());
                SynthesisTask currentTask = task;
                // WHY one resampler per sentence: it carries its phase from piece to piece, so the seams line up.
                int modelRate = tts.getSampleRate();
                Resampler resampler = modelRate == SAMPLE_RATE ? null : new Resampler(modelRate, SAMPLE_RATE, 1);
                AtomicInteger streamedChunks = new AtomicInteger();
                Consumer<float[]> onChunk = samples -> {
                    if (samples.length == 0 || isObsolete(currentTask.handle(), currentTask.generation())) {
                        return;
                    }
                    boolean startsStream = streamedChunks.getAndIncrement() == 0;
                    byte[] pcm = prepareStreamChunk(currentTask, tuning, samples, resampler, startsStream);
                    enqueueStreamPcm(currentTask, pcm, startsStream);
                };
                generate(tts, spokenText(task), sidOf(task.voiceName()), tuning.pace(), task.language(), onChunk);

                if (streamedChunks.get() == 0) {
                    if (isObsolete(task.handle(), task.generation())) {
                        continue;
                    }
                    log.warn("{}: empty audio for: {}", engineName, task.text());
                    task.handle().fail(new IllegalStateException(engineName + " produced empty audio"));
                    continue;
                }
                // The stream's last entry: the closing tone of the last sentence, and the end of the stream that
                // completes the handle and releases the radio gate.
                int volume = task.isRadio() ? systemSession.getRadioVolume() : systemSession.getVoiceVolume();
                byte[] ending = task.lastSentence() && task.effects().tones()
                        ? TransmissionAudio.withTones(new byte[0], task.effects(), false, true, volume / 100f)
                        : new byte[0];
                playbackQueue.put(new PlaybackTask(
                        ending, task.generation(), false, true, task.lastSentence(), task.handle()));

            } catch (InterruptedException e) {
                if (task != null) {
                    task.handle().complete();
                }
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                if (task != null) {
                    task.handle().fail(e);
                    // WHY: a failure after the sentence's pieces have played leaves no end of stream to come.
                    endMainPlayback(task.handle());
                }
                log.warn("{} synthesis error: {}", engineName, e.getMessage(), e);
            } finally {
                if (task != null) {
                    currentSynthesis.compareAndSet(task, null);
                }
            }

        }
    }

    /**
     * One streamed piece made ready to play. A model generating at its own rate (Supertonic 3 at 44100 Hz) is
     * brought to the pipeline's rate here: a higher-rate clip played through a lower-rate line sounds slow.
     * <p>
     * WHY the filters may start fresh on every piece: {@link #generate} cuts the stream only where it is near
     * silent, so the EQ, radio filter and compressor have no running tail to carry across.
     */
    private byte[] prepareStreamChunk(
            SynthesisTask task, VoiceTuning tuning, float[] samples, Resampler resampler, boolean startsStream) {
        byte[] pcm = floatToPcm16(samples);
        if (resampler != null) {
            pcm = resampler.resample(pcm, pcm.length);
        }
        // The voice's own EQ shapes the clean voice, so any radio processing below sits on top of it.
        VoiceEqualizer.apply(pcm, SAMPLE_RATE, tuning.eq());
        // WHY after the EQ and before the boost: it judges the sibilants as the commander tuned the voice, and the
        // boost's soft ceiling would otherwise add its own harmonics on top of a harsh "s".
        if (tuning.deEsser()) {
            DeEsser.apply(pcm, SAMPLE_RATE);
        }
        if (startsStream) {
            AudioDeClicker.sanitize(pcm, 5);
        }
        // WHY before the volume: the enhanced processor compresses, and would level a quiet slider
        // setting back up to nearly full loudness.
        TransmissionAudio.processVoice(pcm, task.isRadio(), task.effects());
        // The radio has a level of its own: this engine is the only one that voices a transmission
        // (Google drops them), so the fork between the two sliders lives here alone. The voice's own
        // trim rides on top of whichever it is.
        int volume = task.isRadio() ? systemSession.getRadioVolume() : systemSession.getVoiceVolume();
        AudioDeClicker.applyVolume(pcm, volume / 100f * tuning.volumeGain());
        SupertonicBoost.apply(pcm);
        return TransmissionAudio.withTones(
                pcm, task.effects(), startsStream && task.firstSentence(), false, volume / 100f);
    }

    private void enqueueStreamPcm(SynthesisTask task, byte[] pcm, boolean startsStream) {
        try {
            playbackQueue.put(new PlaybackTask(
                    pcm, task.generation(), startsStream, false, false, task.handle()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(engineName + " interrupted while queuing streamed audio", e);
        }
    }

    // -- Stage 2: Playback thread ----------------------------------------------

    private void processPlaybackQueue() {
        if (!openPersistentLine()) {
            IllegalStateException failure = new IllegalStateException(engineName + " audio output is unavailable");
            failAllSpeech(failure);
            running = false;
            try {
                GameEventBus.unregister(this);
            } catch (IllegalArgumentException ignored) {
                log.debug("{} was already unregistered after audio failure", engineName);
            }
            if (synthesisThread != null) {
                synthesisThread.interrupt();
            }
            return;
        }

        while (running) {
            PlaybackTask task = null;
            try {
                task = playbackQueue.poll(200, TimeUnit.MILLISECONDS);
                if (task == null) continue;
                currentPlayback.set(task);
                if (isObsolete(task.handle(), task.generation())) {
                    endMainPlayback(task.handle());
                    continue;
                }

                interruptRequested.set(false);
                boolean completed = playPcm(task);
                if (completed && task.lastSentence()) {
                    task.handle().complete();
                }

            } catch (InterruptedException e) {
                if (task != null) {
                    task.handle().complete();
                }
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                if (task != null) {
                    task.handle().fail(e);
                }
                log.warn("{} playback error: {}", engineName, e.getMessage(), e);
            } finally {
                if (task != null) {
                    currentPlayback.compareAndSet(task, null);
                }
                UiBus.publish(new AppLogEvent(""));
            }
        }
        closePersistentLine();
    }

    /**
     * Plays one sentence, stopping early when its request has been interrupted, completed elsewhere, or
     * superseded by a newer generation.
     *
     * @return whether the whole clip was played out, which is what lets the last sentence complete its handle;
     * an interrupted clip's handle was completed by whoever interrupted it
     */
    private boolean playPcm(PlaybackTask task) {
        byte[] audioData = task.pcm();
        if (persistentLine == null || !persistentLine.isOpen()) {
            if (!openPersistentLine()) {
                throw new IllegalStateException(engineName + " audio output is unavailable");
            }
        }

        // Radio ducks behind the main voice: wait out any ongoing main-voice sentence, then play.
        // The main voice (Google, or a local engine as MAIN) brackets its own playback so radio can see it.
        if (task.startsStream()) {
            if (role == Role.RADIO) {
                MainVoicePlaybackGate.awaitIdleForRadio();
            } else {
                beginMainPlayback(task.handle(), task.generation());
            }
        }

        try {
            currentLine.set(persistentLine);

            AudioFormat fmt = persistentLine.getFormat();
            int frameSize = fmt.getFrameSize();

            if (task.startsStream()) {
                long sincePrevious = lastSentenceEndNanos == 0 ? Long.MAX_VALUE : System.nanoTime() - lastSentenceEndNanos;
                int leadIn = leadInMillis(TimeUnit.NANOSECONDS.toMillis(sincePrevious));
                byte[] silence = new byte[SAMPLE_RATE * leadIn / 1000 * frameSize];
                persistentLine.write(silence, 0, silence.length);
            }

            final int CHUNK = 8192;
            for (int offset = 0; offset < audioData.length; offset += CHUNK) {
                if (!stillWanted(task)) {
                    break;
                }
                int remaining = audioData.length - offset;
                int thisChunk = (Math.min(CHUNK, remaining) / frameSize) * frameSize;
                if (thisChunk == 0) break;
                VoiceLevelTap.observe(audioData, offset, thisChunk, fmt);
                persistentLine.write(audioData, offset, thisChunk);
            }

            // WHY only a stream's last piece drains: a drain lets the line run dry, and the next piece then starts
            // from an empty line, which is heard as a pause between pieces of one sentence. An interrupt that
            // lands between two pieces finds at most the line's buffer (100 ms) still to play.
            boolean completed = stillWanted(task);
            if (task.endsStream()) {
                if (completed) {
                    persistentLine.drain();
                    lastSentenceEndNanos = System.nanoTime();
                } else {
                    // WHY no pause after an interrupt: the commander cut the voice off, and what follows answers them.
                    persistentLine.flush();
                    lastSentenceEndNanos = 0;
                }
            }
            return completed;
        } finally {
            currentLine.set(null);
            interruptRequested.set(false);
            if (role != Role.RADIO && (task.endsStream() || !stillWanted(task))) {
                endMainPlayback(task.handle());
            }
        }
    }

    /**
     * The silence a sentence starts with, {@code sincePreviousMillis} after the last one played out: what is left
     * of {@link #SENTENCE_PAUSE_MILLIS}, never less than the line's own start. A sentence after a longer quiet
     * starts at once.
     */
    static int leadInMillis(long sincePreviousMillis) {
        long rest = SENTENCE_PAUSE_MILLIS - Math.max(0, sincePreviousMillis);
        return (int) Math.max(LINE_START_MILLIS, rest);
    }

    private void beginMainPlayback(VocalisationHandle handle, long generation) {
        if (activeMainPlayback.compareAndSet(null, new MainPlaybackSession(handle, generation))) {
            MainVoicePlaybackGate.begin();
        }
    }

    private void endMainPlayback(VocalisationHandle handle) {
        MainPlaybackSession active = activeMainPlayback.get();
        if (active != null && active.handle() == handle && activeMainPlayback.compareAndSet(active, null)) {
            MainVoicePlaybackGate.end();
        }
    }

    private boolean stillWanted(PlaybackTask task) {
        return !interruptRequested.get()
                && !task.handle().isDone()
                && (!task.handle().interruptible() || task.generation() == interruptGeneration.get());
    }

    private boolean openPersistentLine() {
        try {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            Mixer.Info outputMixer = AudioDeviceEnumerator.resolveOutputDevice(systemSession.getAudioOutputDevice());
            persistentLine = AudioDeviceEnumerator.openOutputLine(info, outputMixer);
            persistentLine.open(format, (int) (format.getFrameSize() * format.getSampleRate() / 10));
            persistentLine.start();
            log.info("{} audio line: {}Hz 16-bit mono", engineName, SAMPLE_RATE);
            return true;
        } catch (Exception e) {
            log.error("{}: failed to open audio line", engineName, e);
            return false;
        }
    }

    private void closePersistentLine() {
        if (persistentLine != null && persistentLine.isOpen()) {
            try {
                if (interruptRequested.get()) {
                    persistentLine.flush(); // forced stop - discard buffered audio immediately
                } else {
                    persistentLine.drain(); // normal end - play out remaining audio
                }
                persistentLine.stop();
                persistentLine.close();
            } catch (Exception e) {
                log.warn("{}: error closing audio line", engineName, e);
            } finally {
                persistentLine = null;
            }
        }
    }

    // -- Locale fix ------------------------------------------------------------

    /**
     * ONNX Runtime (initialized by OfflineRecognizer / Parakeet STT) calls setlocale()
     * which can change LC_NUMERIC to the system locale (e.g. de_DE uses "," as decimal).
     * A native front end that calls stof() inside Generate() is locale-sensitive and crashes with
     * std::invalid_argument if LC_NUMERIC is not "C". Reset before every generate() call so Parakeet's init
     * can't corrupt synthesis: it costs one libc call, and which of Supertonic's native front-end parsers are
     * locale-sensitive is not known.
     */
    private interface CLib extends Library {
        String setlocale(int category, String locale);
    }

    private void resetNumericLocale() {
        try {
            // LC_NUMERIC: Linux=1, macOS=4, Windows=2
            int LC_NUMERIC = Platform.isLinux() ? 1 : Platform.isMac() ? 4 : 2;
            String libName = Platform.isWindows() ? "msvcrt" : "c";
            Native.load(libName, CLib.class).setlocale(LC_NUMERIC, "C");
        } catch (Throwable e) {
            log.warn("{}: could not reset LC_NUMERIC locale: {}", engineName, e.getMessage());
        }
    }

    /**
     * Converts float PCM samples in [-1, 1] to signed 16-bit little-endian PCM bytes.
     */
    private static byte[] floatToPcm16(float[] samples) {
        byte[] pcm = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            float clamped = Math.max(-1f, Math.min(1f, samples[i]));
            short s = (short) (clamped * 32767f);
            pcm[i * 2] = (byte) (s & 0xFF);
            pcm[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return pcm;
    }
}
