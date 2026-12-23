package elite.intel.session;

import elite.intel.ai.ProviderEnum;
import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.ears.VoiceGateWords;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.VoiceGender;
import elite.intel.ai.mouth.google.GoogleVoices;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.db.dao.ChatHistoryDao;
import elite.intel.db.dao.GameSessionDao;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.util.Database;
import elite.intel.i18n.Language;
import elite.intel.util.Cypher;
import elite.intel.util.SpokenName;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Optional;

public class SystemSession {

    public static final int GOOGLE_WAVENET_PITCH_MIN = -20;
    public static final int GOOGLE_WAVENET_PITCH_MAX = 20;

    /**
     * Range of the pause the input executor holds after each keystroke it sends to the game, in
     * milliseconds. The minimum is the pacing this app has always used and stays the default; the
     * maximum is the last resort for a machine so slow that the game drops keystrokes out of a
     * sequence at any pacing short of it.
     */
    public static final int KEY_INPUT_DELAY_MIN_MS = 100;
    public static final int KEY_INPUT_DELAY_MAX_MS = 500;

    private Double rms = 0.0;
    private Double floor = 0.0;
    private static volatile SystemSession instance;
    private final ShipManager shipManager = ShipManager.getInstance();

    private SystemSession() {
    }


    public static SystemSession getInstance() {
        if (instance == null) {
            synchronized (Status.class) {
                if (instance == null) {
                    instance = new SystemSession();
                }
            }
        }
        return instance;
    }


    // Voice and personality are per-ship: each ship carries one voice (ship.voice, interpreted against the
    // active TTS provider's enum) and one personality (ship.personality). Switching TTS provider reinterprets
    // the stored voice name and falls back to the provider's default when it isn't a valid voice there. The
    // VEGA and the legacy brain both read getAIPersonality(), so they follow the active ship's personality.

    // A ship voice is whatever the commander picked, male or female: voiceOrDefault() resolves the stored name
    // against the active provider's own voices and falls back to that provider's default only when the name is
    // not one of them (typically after a provider switch, since each engine names its voices differently).
    // Radio transmissions are a separate channel and draw from the full voice set (see VocalisationRouter).

    public GoogleVoices getGoogleVoice() {
        ShipDao.Ship ship = shipManager.getShip();
        return GoogleVoices.voiceOrDefault(ship == null ? null : ship.getVoice());
    }


    public SupertonicVoices getSupertonicVoice() {
        ShipDao.Ship ship = shipManager.getShip();
        return SupertonicVoices.voiceOrDefault(ship == null ? null : ship.getVoice());
    }


    /**
     * The gender VEGA is heard as aboard the active ship: the gender of the voice that ship carries,
     * read through the engine currently doing the speaking.
     * <p>
     * The commander picks a voice, never a gender - so this is derived, never stored. It exists because the
     * VEGA prompt has to say whether to speak of itself in feminine or masculine forms, and a voice that
     * sounds male while the prompt insists on feminine self-reference is the one mismatch a listener cannot
     * miss. Voice and personality are per-ship, so this follows the ship the commander is flying.
     * <p>
     * A name the active engine does not know has no gender to read and resolves to that engine's default
     * voice, which is female. For a voice belonging to another engine that is also the voice actually spoken.
     */
    public VoiceGender getVoiceGender() {
        ShipDao.Ship ship = shipManager.getShip();
        String voice = ship == null ? null : ship.getVoice();
        return getTtsProvider().voiceGender(voice);
    }


    /**
     * The active ship's personality, or {@link ShipPersonality#DEFAULT} when there is no ship yet
     * (a fresh install, before the first Loadout) or the stored name is unreadable. The fallback
     * matches what {@code ShipManager} stamps on a new ship, so a commander who never opens the
     * fleet grid hears one consistent personality.
     */
    public ShipPersonality getAIPersonality() {
        ShipDao.Ship ship = shipManager.getShip();
        if (ship == null) return ShipPersonality.DEFAULT;
        String personality = ship.getPersonality();
        if (personality == null) return ShipPersonality.DEFAULT;
        try {
            return ShipPersonality.valueOf(personality);
        } catch (IllegalArgumentException e) {
            return ShipPersonality.DEFAULT;
        }
    }


    public Double getRmsThresholdHigh() {
        if (rms == null || rms == 0.0) {
            return Database.withDao(GameSessionDao.class, dao -> {
                GameSessionDao.GameSession session = dao.get();
                Double rmsThresholdHigh = session.getRmsThresholdHigh();
                this.rms = rmsThresholdHigh;
                return rmsThresholdHigh;
            });
        } else {
            return rms;
        }
    }

    public void setRmsThresholdHigh(Double rmsThresholdHigh) {
        this.rms = rmsThresholdHigh;
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setRmsThresholdHigh(rmsThresholdHigh == null ? 0.0 : rmsThresholdHigh);
            dao.save(session);
            return Void.TYPE;
        });
    }


    public Double getRmsThresholdLow() {
        if (floor == null || floor == 0.0) {
            return Database.withDao(GameSessionDao.class, dao -> {
                GameSessionDao.GameSession session = dao.get();
                Double rmsThresholdLow = session.getRmsThresholdLow();
                this.floor = rmsThresholdLow;
                return rmsThresholdLow;
            });
        } else {
            return floor;
        }
    }

    public void setRmsThresholdLow(Double rmsThresholdLow) {
        this.floor = rmsThresholdLow;
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setRmsThresholdLow(rmsThresholdLow == null ? 0.0 : rmsThresholdLow);
            dao.save(session);
            return Void.TYPE;
        });
    }


    public String getTtsApiKey() {
        return Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            return Cypher.decrypt(session.getEncryptedTTSKey());
        });
    }


    public void setTtsApiKey(String ttsApiKey) {
        if (ttsApiKey == null || ttsApiKey.isBlank()) {
            Database.withDao(GameSessionDao.class, dao -> {
                GameSessionDao.GameSession session = dao.get();
                session.setEncryptedTTSKey(null);
                dao.save(session);
                return Void.class;
            });
        } else {
            Database.withDao(GameSessionDao.class, dao -> {
                GameSessionDao.GameSession session = dao.get();
                session.setEncryptedTTSKey(Cypher.encrypt(ttsApiKey.trim()));
                dao.save(session);
                return null;
            });
        }
    }

    public String getAiApiKey() {
        return Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            return Cypher.decrypt(session.getEncryptedLLMKey());
        });
    }


    public void setAiApiKey(String aiApiKey) {
        if (aiApiKey == null || aiApiKey.isBlank()) {
            Database.withDao(GameSessionDao.class, dao -> {
                GameSessionDao.GameSession session = dao.get();
                session.setEncryptedLLMKey(null);
                dao.save(session);
                return Void.class;
            });
        } else {
            Database.withDao(GameSessionDao.class, dao -> {
                GameSessionDao.GameSession session = dao.get();
                session.setEncryptedLLMKey(Cypher.encrypt(aiApiKey.trim()));
                dao.save(session);
                return null;
            });
        }
    }


    /**
     * The cloud LLM provider the commander picked, or empty when none is selected. Never inferred from the key.
     */
    public Optional<ProviderEnum> getLlmProvider() {
        return Database.withDao(GameSessionDao.class, dao -> ProviderEnum.fromStored(dao.get().getLlmProvider()));
    }

    /**
     * Stores the cloud LLM provider; {@code null} clears the selection.
     */
    public void setLlmProvider(ProviderEnum provider) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setLlmProvider(provider == null ? null : provider.name());
            dao.save(session);
            return Void.class;
        });
    }


    public String readVersionFromResources() {
        try {
            InputStream is = getClass().getResourceAsStream("/version.txt");
            return new BufferedReader(new InputStreamReader(is)).readLine();
        } catch (IOException e) {
            return "Unknown";
        }
    }


    public void setGoogleSpeechSpeed(float speed) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setGoogleSpeechSpeed(speed);
            dao.save(session);
            return Void.class;
        });
    }

    public void setBeepVolume(float volume) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setNotificationVolume(volume);
            dao.save(session);
            return Void.class;
        });
    }

    public float getBeepVolume() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getNotificationVolume());
    }

    public Float getGoogleSpeechSpeed() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getGoogleSpeechSpeed());
    }

    public int getGoogleWaveNetPitch() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getGoogleWaveNetPitch());
    }

    public void setGoogleWaveNetPitch(int pitch) {
        if (pitch < GOOGLE_WAVENET_PITCH_MIN || pitch > GOOGLE_WAVENET_PITCH_MAX) {
            throw new IllegalArgumentException("Google WaveNet pitch must be between -20 and 20 semitones");
        }
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setGoogleWaveNetPitch(pitch);
            dao.save(session);
            return null;
        });
    }

    /**
     * Floor of the post-keystroke pause, in milliseconds - see {@link #KEY_INPUT_DELAY_MIN_MS}.
     */
    public int getKeyInputDelayMs() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getKeyInputDelayMs());
    }

    public void setKeyInputDelayMs(int delayMs) {
        if (delayMs < KEY_INPUT_DELAY_MIN_MS || delayMs > KEY_INPUT_DELAY_MAX_MS) {
            throw new IllegalArgumentException(
                    "Key input delay must be between " + KEY_INPUT_DELAY_MIN_MS + " and " + KEY_INPUT_DELAY_MAX_MS + " ms");
        }
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setKeyInputDelayMs(delayMs);
            dao.save(session);
            return null;
        });
    }

    public int getSttThreads() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getSttThreads());
    }

    public void setSttThreads(int threads) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setSttThreads(threads);
            dao.save(session);
            return Void.class;
        });
    }


    public void setUseLocalCommandLlm(boolean b) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setUseLocalCommandLlm(b);
            dao.save(session);
            return Void.class;
        });
    }

    public void setUseLocalQueryLlm(boolean b) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setUseLocalQueryLlm(b);
            dao.save(session);
            return Void.class;
        });
    }

    /**
     * Selects the engine that voices VEGA.
     * <p>
     * The legacy {@code useLocalTTS} flag is written alongside it. Nothing in this build reads that flag, but a
     * commander who rolls back to an earlier jar lands on a database where it still describes their choice.
     */
    public void setTtsProvider(TtsProvider provider) {
        TtsProvider selected = provider == null ? TtsProvider.SUPERTONIC : provider;
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setTtsProvider(selected.name());
            session.setUseLocalTTS(selected.isLocal());
            dao.save(session);
            return Void.class;
        });
    }


    public boolean useLocalCommandLlm() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isUseLocalCommandLlm());
    }


    public boolean useLocalQueryLlm() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isUseLocalQueryLlm());
    }

    /**
     * The engine the commander picked to voice VEGA. Never {@code null}.
     */
    public TtsProvider getTtsProvider() {
        return Database.withDao(GameSessionDao.class, dao -> TtsProvider.fromStored(dao.get().getTtsProvider()));
    }

    /**
     * Whether VEGA is voiced by the local engine. Derived from {@link #getTtsProvider()}: the stored
     * {@code useLocalTTS} flag is a rollback mirror, not a second source of truth, so it is never read here.
     */
    public boolean useLocalTTS() {
        return getTtsProvider().isLocal();
    }

    /**
     * The active ship's name, or {@code null} when no ship is known.
     * <p>
     * It used to answer "I have no designation" - a spoken sentence, from when the prompt made the AI the ship
     * itself. Its only caller writes this into a prompt as a ship name, so an unknown ship is now absent, not a
     * sentence pretending to be one.
     */
    public String getDesignation() {
        ShipDao.Ship ship = shipManager.getShip();
        return ship == null ? null : SpokenName.of(ship.getShipName());
    }


    /// 0 to 100 %
    public int getVoiceVolume() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getVoiceVolume());
    }

    public void setVoiceVolume(int volume) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setVoiceVolume(volume);
            dao.save(session);
            return null;
        });
    }

    /// 0 to 100 %, the radio engine's level: station, police and NPC chatter, independent of the ship's voice.
    public int getRadioVolume() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getRadioVolume());
    }

    public void setRadioVolume(int volume) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setRadioVolume(volume);
            dao.save(session);
            return null;
        });
    }

    public boolean isTransmissionTones() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isTransmissionTones());
    }

    public void setTransmissionTones(boolean enabled) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setTransmissionTones(enabled);
            dao.save(session);
            return null;
        });
    }

    public boolean isEnhancedRadioEffect() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isEnhancedRadioEffect());
    }

    public void setEnhancedRadioEffect(boolean enabled) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setEnhancedRadioEffect(enabled);
            dao.save(session);
            return null;
        });
    }

    public boolean isEffectsOnRadio() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isEffectsOnRadio());
    }

    public void setEffectsOnRadio(boolean enabled) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setEffectsOnRadio(enabled);
            dao.save(session);
            return null;
        });
    }

    public boolean isEffectsOnVegaAway() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isEffectsOnVegaAway());
    }

    public void setEffectsOnVegaAway(boolean enabled) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setEffectsOnVegaAway(enabled);
            dao.save(session);
            return null;
        });
    }

    public int getTransmissionToneVolume() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getTransmissionToneVolume());
    }

    public void setTransmissionToneVolume(int percent) {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("Tone volume must be 0–100%");
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setTransmissionToneVolume(percent);
            dao.save(session);
            return null;
        });
    }

    public void clearChatHistory() {
        Database.withDao(ChatHistoryDao.class, dao -> {
            dao.clear();
            return Void.class;
        });
    }

    public void setLmStudioSettings(String address, String commandModel) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setLmStudioAddress(address);
            session.setLmStudioCommandModel(commandModel);
            dao.save(session);
            return Void.class;
        });
    }

    public String getLmStudioAddress() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getLmStudioAddress());
    }

    public String getLmStudioCommandModel() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getLmStudioCommandModel());
    }

    // Language is shared by GUI and command aliases, but still persisted in the legacy aiLanguage column.
    public Language getLanguage() {
        String raw = Database.withDao(GameSessionDao.class, dao -> dao.get().getAiLanguage());
        try {
            return Language.valueOf(raw);
        } catch (Exception e) {
            return Language.EN;
        }
    }

    public void setLanguage(Language language) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setAiLanguage(language.name());
            dao.save(session);
            return null;
        });
    }

    public String getAudioInputDevice() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getAudioInputDevice());
    }

    public void setAudioInputDevice(String device) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setAudioInputDevice(device == null || device.isBlank() ? null : device);
            dao.save(session);
            return null;
        });
    }

    public String getAudioOutputDevice() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getAudioOutputDevice());
    }

    public void setAudioOutputDevice(String device) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setAudioOutputDevice(device == null || device.isBlank() ? null : device);
            dao.save(session);
            return null;
        });
    }

    /**
     * Always false: conversation mode was a flag on the legacy brain pipeline, which no longer
     * exists. The backing column was dropped in migration 01018. Kept as a seam because the
     * action-map generator still branches on it.
     */
    public boolean conversationalModeOn() {
        return false;
    }

    /**
     * True while the Sleep/Wake gate is closed: the STT pipeline discards every transcript instead of routing
     * it, so nothing the microphone hears reaches VEGA.
     * <p>
     * Only consulted while push-to-talk is off. With push-to-talk on, the mapped button is already the only
     * thing that opens the microphone, so this flag has nothing left to gate — see {@code ParakeetSTTImpl}.
     */
    public boolean isSleeping() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isSleepWake());
    }

    public void setSleeping(boolean sleeping) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setSleepWake(sleeping);
            dao.save(session);
            return null;
        });
    }

    public boolean isPushToTalkEnabled() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isPushToTalkEnabled());
    }

    public void setPushToTalkEnabled(boolean enabled) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setPushToTalkEnabled(enabled);
            dao.save(session);
            return null;
        });
    }

    public String getPushToTalkControllerName() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getPushToTalkControllerName());
    }

    public void setPushToTalkControllerName(String controllerName) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setPushToTalkControllerName(controllerName == null || controllerName.isBlank() ? null : controllerName);
            dao.save(session);
            return null;
        });
    }

    public int getPushToTalkButtonIndex() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getPushToTalkButtonIndex());
    }

    public void setPushToTalkButtonIndex(int buttonIndex) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setPushToTalkButtonIndex(buttonIndex);
            dao.save(session);
            return null;
        });
    }

    /**
     * The mouse button that also opens the gate, as a 0-based SDL button index; -1 when none is mapped.
     */
    public int getPushToTalkMouseButton() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getPushToTalkMouseButton());
    }

    public void setPushToTalkMouseButton(int buttonIndex) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setPushToTalkMouseButton(buttonIndex);
            dao.save(session);
            return null;
        });
    }

    public boolean isNoiseReductionEnabled() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isNoiseReductionEnabled());
    }

    public void setNoiseReductionEnabled(boolean enabled) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setNoiseReductionEnabled(enabled);
            dao.save(session);
            return null;
        });
    }

    /**
     * Headphones mode: hands-free, anything transcribed while VEGA or the radio is speaking stops her and goes on as
     * an order, as it does under push-to-talk. Off, only the exact interrupt phrase is heard over her.
     */
    public boolean isHeadphonesMode() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isHeadphonesMode());
    }

    public void setHeadphonesMode(boolean on) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setHeadphonesMode(on);
            dao.save(session);
            return null;
        });
    }

    public int getNoiseReductionStrength() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getNoiseReductionStrength());
    }

    public void setNoiseReductionStrength(int strength) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setNoiseReductionStrength(strength);
            dao.save(session);
            return null;
        });
    }

    /**
     * How the HUD overlay was last laid out.
     * <p>
     * Read and written as one value rather than five accessors because the overlay always sets all of
     * it at once (it sends a single CFG line), and because a partial write here is a layout the
     * commander never chose.
     *
     * @param alpha     background transparency in [0,1]
     * @param fontScale text size multiplier; {@code 0} means the commander has not chosen one, so the
     *                  caller derives it from screen height
     * @param width     card width in pixels
     * @param x         the anchor point of {@code section} in screen pixels, a window top-left corner when
     *                  {@code section} is empty, or {@code OverlayProtocol.POSITION_UNSET} for "wherever the
     *                  overlay opens"
     * @param y         as {@code x}
     * @param displayMode where the HUD is drawn - {@code DESKTOP}, {@code VR} or {@code BOTH}. Text
     *                  rather than the enum so the session layer does not depend on the UI layer,
     *                  and so a value written by a newer build is something an older one can fall
     *                  back from rather than fail on
     * @param colors    commander-chosen overlay text colours as stored, empty for the shipped palette.
     *                  Text for the same reason as {@code displayMode}, and parsed leniently, so a role
     *                  a newer build introduced costs an older one that role and not the whole palette
     * @param section   the desktop card's section at its last placement, by enum name, empty when the row
     *                  predates sections. Text for the same reason as {@code displayMode}
     * @param sectionPoints the spot last left in each section, as stored, empty when none was adjusted
     */
    public record HudOverlayLayout(double alpha, double fontScale, int width, int x, int y,
                                   String displayMode, String vrPosition, String colors,
                                   String section, String sectionPoints) {
    }

    public HudOverlayLayout getHudOverlayLayout() {
        return Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            return new HudOverlayLayout(
                    session.getOverlayAlpha(),
                    session.getOverlayFontScale(),
                    session.getOverlayWidth(),
                    session.getOverlayX(),
                    session.getOverlayY(),
                    session.getOverlayDisplayMode(),
                    session.getOverlayVrPosition(),
                    session.getOverlayColors(),
                    session.getOverlaySection(),
                    session.getOverlaySectionPoints());
        });
    }

    public void setHudOverlayLayout(HudOverlayLayout layout) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setOverlayAlpha(layout.alpha());
            session.setOverlayFontScale(layout.fontScale());
            session.setOverlayWidth(layout.width());
            session.setOverlayX(layout.x());
            session.setOverlayY(layout.y());
            session.setOverlayDisplayMode(layout.displayMode());
            session.setOverlayVrPosition(layout.vrPosition());
            session.setOverlayColors(layout.colors());
            session.setOverlaySection(layout.section());
            session.setOverlaySectionPoints(layout.sectionPoints());
            dao.save(session);
            return null;
        });
    }

    /**
     * Where the main window was last left: its normal (not maximized) bounds in desktop coordinates, and whether it
     * was maximized. A width of 0 means it was never placed.
     */
    public record MainWindowPlacement(int x, int y, int width, int height, boolean maximized) {
    }

    public MainWindowPlacement getMainWindowPlacement() {
        return Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            return new MainWindowPlacement(session.getMainWindowX(), session.getMainWindowY(),
                    session.getMainWindowWidth(), session.getMainWindowHeight(), session.isMainWindowMaximized());
        });
    }

    public void setMainWindowPlacement(MainWindowPlacement placement) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setMainWindowX(placement.x());
            session.setMainWindowY(placement.y());
            session.setMainWindowWidth(placement.width());
            session.setMainWindowHeight(placement.height());
            session.setMainWindowMaximized(placement.maximized());
            dao.save(session);
            return null;
        });
    }

    /**
     * The id of the colour theme the app window is drawn with: empty for Default, as {@code ThemeStore} reads it.
     * It is read once at startup, so a change takes effect on the next start.
     */
    public String getUiTheme() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().getUiTheme());
    }

    public void setUiTheme(String themeId) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setUiTheme(themeId);
            dao.save(session);
            return null;
        });
    }

    /**
     * The commander's own wake, sleep and bypass words as stored, each empty when the app language's built-in
     * phrases apply. {@link VoiceGateWords#current()} is what resolves them; read it rather than this.
     */
    public VoiceGateWords getStoredVoiceGateWords() {
        return Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            return new VoiceGateWords(session.getWakeWord(), session.getSleepWord(), session.getBypassWord());
        });
    }

    /**
     * Stores the three words in one write; an empty one means the built-in phrases of the app language.
     */
    public void setStoredVoiceGateWords(VoiceGateWords words) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setWakeWord(words.wake());
            session.setSleepWord(words.sleep());
            session.setBypassWord(words.bypass());
            dao.save(session);
            return null;
        });
    }

    /**
     * Whether the desktop HUD overlay was on screen when the app last ran, so it can come back up the
     * way the commander left it.
     * <p>
     * Kept apart from {@link HudOverlayLayout} on purpose: that record is written wholesale every time
     * the overlay is dragged or resized, and folding visibility into it would let a layout save decide
     * whether the overlay exists.
     */
    public boolean isHudOverlayVisible() {
        return Database.withDao(GameSessionDao.class, dao -> dao.get().isOverlayVisible());
    }

    public void setHudOverlayVisible(boolean visible) {
        Database.withDao(GameSessionDao.class, dao -> {
            GameSessionDao.GameSession session = dao.get();
            session.setOverlayVisible(visible);
            dao.save(session);
            return null;
        });
    }
}
