package elite.intel.db.dao;

import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.jdbi.v3.sqlobject.config.RegisterRowMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.sql.ResultSet;
import java.sql.SQLException;

@RegisterRowMapper(GameSessionDao.GameSessionMapper.class)
public interface GameSessionDao {


    @SqlUpdate("""
            INSERT OR REPLACE INTO game_session (id, googleVoice,
                                                             rmsThresholdHigh,
                                                             rmsThresholdLow, encryptedLLMKey, encryptedTTSKey,
                                                             googleSpeechSpeed, googleWaveNetPitch,
                                                             keyInputDelayMs,
                                                             useLocalCommandLlm, useLocalQueryLlm, useLocalTTS, ttsProvider, llmProvider, notificationVolume, sttThreads, voiceVolume, radioVolume,
                                                             transmissionTones, enhancedRadioEffect, effectsOnRadio, effectsOnVegaAway,
                                                             transmissionToneVolume,
                                                             lmStudioAddress, lmStudioCommandModel,
                                                             aiLanguage,
                                                             audioInputDevice, audioOutputDevice,
                                                             pushToTalkEnabled, pushToTalkControllerName,
                                                             pushToTalkButtonIndex, pushToTalkMouseButton, sleepWake,
                                                             noiseReductionEnabled, noiseReductionStrength,
                                                             overlayAlpha, overlayFontScale, overlayWidth, overlayX, overlayY,
                                                             overlayDisplayMode, overlayVrPosition, overlayVisible,
                                                             overlayColors, overlaySection, overlaySectionPoints, uiTheme,
                                                             wakeWord, sleepWord, bypassWord,
                                                             mainWindowX, mainWindowY, mainWindowWidth, mainWindowHeight,
                                                             mainWindowMaximized, headphonesMode
                                                )
                                  VALUES (1, :googleVoice,
                                                      :rmsThresholdHigh,
                                                      :rmsThresholdLow, :encryptedLLMKey, :encryptedTTSKey,
                                                      :googleSpeechSpeed, :googleWaveNetPitch,
                                                      :keyInputDelayMs,
                                                      :useLocalCommandLlm, :useLocalQueryLlm, :useLocalTTS, :ttsProvider, :llmProvider, :notificationVolume, :sttThreads, :voiceVolume, :radioVolume,
                                                      :transmissionTones, :enhancedRadioEffect, :effectsOnRadio, :effectsOnVegaAway,
                                                      :transmissionToneVolume,
                                                      :lmStudioAddress, :lmStudioCommandModel,
                                                      :aiLanguage,
                                                      :audioInputDevice, :audioOutputDevice,
                                                      :pushToTalkEnabled, :pushToTalkControllerName,
                                                      :pushToTalkButtonIndex, :pushToTalkMouseButton, :sleepWake,
                                                      :noiseReductionEnabled, :noiseReductionStrength,
                                                      :overlayAlpha, :overlayFontScale, :overlayWidth, :overlayX, :overlayY,
                                                      :overlayDisplayMode, :overlayVrPosition, :overlayVisible,
                                                      :overlayColors, :overlaySection, :overlaySectionPoints, :uiTheme,
                                                      :wakeWord, :sleepWord, :bypassWord,
                                                      :mainWindowX, :mainWindowY, :mainWindowWidth, :mainWindowHeight,
                                                      :mainWindowMaximized, :headphonesMode
                                          )
            """)
    void save(@BindBean GameSessionDao.GameSession data);

    @SqlQuery("SELECT * FROM game_session WHERE id = 1")
    GameSession get();


    class GameSessionMapper implements RowMapper<GameSessionDao.GameSession> {

        @Override public GameSession map(ResultSet rs, StatementContext ctx) throws SQLException {
            GameSession session = new GameSession();

            session.setEncryptedLLMKey(rs.getString("encryptedLLMKey"));
            session.setEncryptedTTSKey(rs.getString("encryptedTTSKey"));

            session.setGoogleVoice(rs.getString("googleVoice"));
            session.setRmsThresholdHigh(rs.getDouble("rmsThresholdHigh"));
            session.setRmsThresholdLow(rs.getDouble("rmsThresholdLow"));

            session.setGoogleSpeechSpeed(rs.getFloat("googleSpeechSpeed"));
            session.setGoogleWaveNetPitch(rs.getInt("googleWaveNetPitch"));
            session.setKeyInputDelayMs(rs.getInt("keyInputDelayMs"));

            session.setUseLocalCommandLlm(rs.getBoolean("useLocalCommandLlm"));
            session.setUseLocalQueryLlm(rs.getBoolean("useLocalQueryLlm"));
            session.setUseLocalTTS(rs.getBoolean("useLocalTTS"));
            session.setTtsProvider(rs.getString("ttsProvider"));
            session.setLlmProvider(rs.getString("llmProvider"));
            session.setNotificationVolume(rs.getFloat("notificationVolume"));
            session.setSttThreads(rs.getInt("sttThreads"));
            session.setVoiceVolume(rs.getInt("voiceVolume"));
            session.setRadioVolume(rs.getInt("radioVolume"));
            session.setTransmissionTones(rs.getBoolean("transmissionTones"));
            session.setEnhancedRadioEffect(rs.getBoolean("enhancedRadioEffect"));
            session.setEffectsOnRadio(rs.getBoolean("effectsOnRadio"));
            session.setEffectsOnVegaAway(rs.getBoolean("effectsOnVegaAway"));
            session.setTransmissionToneVolume(rs.getInt("transmissionToneVolume"));
            session.setLmStudioAddress(rs.getString("lmStudioAddress"));
            session.setLmStudioCommandModel(rs.getString("lmStudioCommandModel"));
            session.setAiLanguage(rs.getString("aiLanguage"));
            session.setAudioInputDevice(rs.getString("audioInputDevice"));
            session.setAudioOutputDevice(rs.getString("audioOutputDevice"));
            session.setPushToTalkEnabled(rs.getBoolean("pushToTalkEnabled"));
            session.setPushToTalkControllerName(rs.getString("pushToTalkControllerName"));
            session.setPushToTalkButtonIndex(rs.getInt("pushToTalkButtonIndex"));
            session.setPushToTalkMouseButton(rs.getInt("pushToTalkMouseButton"));
            session.setSleepWake(rs.getBoolean("sleepWake"));
            session.setNoiseReductionEnabled(rs.getBoolean("noiseReductionEnabled"));
            session.setNoiseReductionStrength(rs.getInt("noiseReductionStrength"));
            session.setOverlayAlpha(rs.getDouble("overlayAlpha"));
            session.setOverlayFontScale(rs.getDouble("overlayFontScale"));
            session.setOverlayWidth(rs.getInt("overlayWidth"));
            session.setOverlayX(rs.getInt("overlayX"));
            session.setOverlayY(rs.getInt("overlayY"));
            session.setOverlayDisplayMode(rs.getString("overlayDisplayMode"));
            session.setOverlayVrPosition(rs.getString("overlayVrPosition"));
            session.setOverlayVisible(rs.getBoolean("overlayVisible"));
            session.setOverlayColors(rs.getString("overlayColors"));
            session.setOverlaySection(rs.getString("overlaySection"));
            session.setOverlaySectionPoints(rs.getString("overlaySectionPoints"));
            session.setUiTheme(rs.getString("uiTheme"));
            session.setWakeWord(rs.getString("wakeWord"));
            session.setSleepWord(rs.getString("sleepWord"));
            session.setBypassWord(rs.getString("bypassWord"));
            session.setMainWindowX(rs.getInt("mainWindowX"));
            session.setMainWindowY(rs.getInt("mainWindowY"));
            session.setMainWindowWidth(rs.getInt("mainWindowWidth"));
            session.setMainWindowHeight(rs.getInt("mainWindowHeight"));
            session.setMainWindowMaximized(rs.getBoolean("mainWindowMaximized"));
            session.setHeadphonesMode(rs.getBoolean("headphonesMode"));
            return session;
        }
    }


    class GameSession {
        private String encryptedLLMKey;
        private String encryptedTTSKey;

        private String googleVoice;
        private Double rmsThresholdHigh = 460.00;
        private Double rmsThresholdLow = 100.00;

        private Float googleSpeechSpeed;
        private int googleWaveNetPitch;
        /**
         * Floor of the pause the input executor holds after each keystroke, in milliseconds.
         */
        private int keyInputDelayMs;
        private Float notificationVolume;
        private boolean useLocalCommandLlm;
        private boolean useLocalQueryLlm;
        /**
         * Legacy local/cloud flag. {@link #ttsProvider} is the engine selection this build reads - this is
         * kept in step with it purely so an older jar can still be rolled back onto the same database.
         */
        private boolean useLocalTTS;
        private String ttsProvider;
        /**
         * The cloud LLM provider the commander picked, as a {@link elite.intel.ai.ProviderEnum} name, or
         * {@code null} for none. Text, and read back leniently, so a provider written by a newer build reads as
         * "not selected" rather than breaking an older one.
         */
        private String llmProvider;
        private Integer sttThreads;
        private Integer voiceVolume;
        /**
         * Level of the radio engine's chatter, 0 to 100 percent, independent of {@link #voiceVolume}.
         */
        private Integer radioVolume;
        private boolean transmissionTones;
        private boolean enhancedRadioEffect;
        private boolean effectsOnRadio;
        private boolean effectsOnVegaAway;
        private int transmissionToneVolume = 35;
        private String lmStudioAddress;
        private String lmStudioCommandModel;
        private String aiLanguage;
        private String audioInputDevice;
        private String audioOutputDevice;
        private boolean pushToTalkEnabled;
        private String pushToTalkControllerName;
        private int pushToTalkButtonIndex = -1;
        private int pushToTalkMouseButton = -1;
        /**
         * True while the Sleep/Wake gate is closed and the STT pipeline is discarding transcripts.
         */
        private boolean sleepWake = false;
        private boolean noiseReductionEnabled = false;
        private int noiseReductionStrength = 1;
        /**
         * HUD overlay layout. Scale 0 = derive from screen height; x/y -1 = leave where it opens.
         */
        private double overlayAlpha = 0.25;
        private double overlayFontScale = 0;
        private int overlayWidth = 760;
        // "Never positioned". Integer.MIN_VALUE rather than -1 because a screen coordinate is legitimately
        // negative on a multi-monitor desktop - see OverlayProtocol.POSITION_UNSET, which this must match.
        private int overlayX = Integer.MIN_VALUE;
        private int overlayY = Integer.MIN_VALUE;
        private String overlayDisplayMode = "DESKTOP";
        private String overlayVrPosition = "BOTTOM";
        private boolean overlayVisible = false;
        /**
         * Commander-chosen overlay text colours as {@code name=RRGGBB} pairs, empty for "all shipped
         * colours". Only overridden roles are stored - see {@link elite.intel.ui.overlay.HudOverlayColor}.
         */
        private String overlayColors = "";
        /**
         * The section of the last desktop placement, by {@link elite.intel.ui.overlay.HudScreenSection} name.
         * Empty for a row from before sections, whose {@link #overlayX}/{@link #overlayY} are a top-left corner.
         */
        private String overlaySection = "";
        /**
         * The spot last left in each section - see {@link elite.intel.ui.overlay.HudScreenSection#parsePoints}.
         */
        private String overlaySectionPoints = "";
        /** The active colour theme's id, as {@code ThemeStore} reads it. Empty is the Default theme. */
        private String uiTheme = "";
        /** The commander's own wake, sleep and bypass words; empty means the app language's built-in phrases. */
        private String wakeWord = "";
        private String sleepWord = "";
        private String bypassWord = "";
        /** The main window's normal bounds where it was last left; a width of 0 means it was never placed. */
        private int mainWindowX;
        private int mainWindowY;
        private int mainWindowWidth;
        private int mainWindowHeight;
        private boolean mainWindowMaximized;
        /**
         * Hands-free, anything transcribed over VEGA or the radio interrupts her and goes on as an order. Safe only
         * on headphones: on speakers the microphone hears her own voice.
         */
        private boolean headphonesMode;


        /**
         * App-global Google (cloud TTS) voice.
         */
        public String getGoogleVoice() {
            return googleVoice;
        }

        public void setGoogleVoice(String googleVoice) {
            this.googleVoice = googleVoice;
        }

        public Double getRmsThresholdLow() {
            return rmsThresholdLow;
        }

        public void setRmsThresholdLow(Double rmsThresholdLow) {
            this.rmsThresholdLow = rmsThresholdLow;
        }

        public Double getRmsThresholdHigh() {
            return rmsThresholdHigh;
        }

        public void setRmsThresholdHigh(Double rmsThresholdHigh) {
            this.rmsThresholdHigh = rmsThresholdHigh;
        }

        public String getEncryptedLLMKey() {
            return encryptedLLMKey;
        }

        public void setEncryptedLLMKey(String encryptedLLMKey) {
            this.encryptedLLMKey = encryptedLLMKey;
        }


        public String getEncryptedTTSKey() {
            return encryptedTTSKey;
        }

        public void setEncryptedTTSKey(String encryptedTTSKey) {
            this.encryptedTTSKey = encryptedTTSKey;
        }

        public Float getGoogleSpeechSpeed() {
            return googleSpeechSpeed;
        }

        public void setGoogleSpeechSpeed(Float googleSpeechSpeed) {
            this.googleSpeechSpeed = googleSpeechSpeed;
        }

        public int getGoogleWaveNetPitch() {
            return googleWaveNetPitch;
        }

        public void setGoogleWaveNetPitch(int googleWaveNetPitch) {
            this.googleWaveNetPitch = googleWaveNetPitch;
        }

        public int getKeyInputDelayMs() {
            return keyInputDelayMs;
        }

        public void setKeyInputDelayMs(int keyInputDelayMs) {
            this.keyInputDelayMs = keyInputDelayMs;
        }

        public boolean isUseLocalCommandLlm() {
            return useLocalCommandLlm;
        }

        public void setUseLocalCommandLlm(boolean useLocalCommandLlm) {
            this.useLocalCommandLlm = useLocalCommandLlm;
        }

        public boolean isUseLocalQueryLlm() {
            return useLocalQueryLlm;
        }

        public void setUseLocalQueryLlm(boolean useLocalQueryLlm) {
            this.useLocalQueryLlm = useLocalQueryLlm;
        }

        public boolean isUseLocalTTS() {
            return useLocalTTS;
        }

        public void setUseLocalTTS(boolean useLocalTTS) {
            this.useLocalTTS = useLocalTTS;
        }

        public String getTtsProvider() {
            return ttsProvider;
        }

        public void setTtsProvider(String ttsProvider) {
            this.ttsProvider = ttsProvider;
        }

        public String getLlmProvider() {
            return llmProvider;
        }

        public void setLlmProvider(String llmProvider) {
            this.llmProvider = llmProvider;
        }

        public Float getNotificationVolume() {
            return notificationVolume;
        }

        public void setNotificationVolume(Float notificationVolume) {
            this.notificationVolume = notificationVolume;
        }

        public Integer getSttThreads() {
            return sttThreads;
        }

        public void setSttThreads(Integer sttThreads) {
            this.sttThreads = sttThreads;
        }

        public Integer getVoiceVolume() {
            return voiceVolume;
        }

        public void setVoiceVolume(Integer voiceVolume) {
            this.voiceVolume = voiceVolume;
        }

        public Integer getRadioVolume() {
            return radioVolume;
        }

        public void setRadioVolume(Integer radioVolume) {
            this.radioVolume = radioVolume;
        }

        public boolean isTransmissionTones() { return transmissionTones; }
        public void setTransmissionTones(boolean value) { transmissionTones = value; }
        public boolean isEnhancedRadioEffect() { return enhancedRadioEffect; }
        public void setEnhancedRadioEffect(boolean value) { enhancedRadioEffect = value; }
        public boolean isEffectsOnRadio() { return effectsOnRadio; }
        public void setEffectsOnRadio(boolean value) { effectsOnRadio = value; }
        public boolean isEffectsOnVegaAway() { return effectsOnVegaAway; }
        public void setEffectsOnVegaAway(boolean value) { effectsOnVegaAway = value; }
        public int getTransmissionToneVolume() { return transmissionToneVolume; }
        public void setTransmissionToneVolume(int value) { transmissionToneVolume = value; }

        public String getLmStudioAddress() {
            return lmStudioAddress;
        }

        public void setLmStudioAddress(String lmStudioAddress) {
            this.lmStudioAddress = lmStudioAddress;
        }

        public String getLmStudioCommandModel() {
            return lmStudioCommandModel;
        }

        public void setLmStudioCommandModel(String lmStudioCommandModel) {
            this.lmStudioCommandModel = lmStudioCommandModel;
        }

        public String getAiLanguage() {
            return aiLanguage;
        }

        public void setAiLanguage(String aiLanguage) {
            this.aiLanguage = aiLanguage;
        }

        public String getAudioInputDevice() {
            return audioInputDevice;
        }

        public void setAudioInputDevice(String audioInputDevice) {
            this.audioInputDevice = audioInputDevice;
        }

        public String getAudioOutputDevice() {
            return audioOutputDevice;
        }

        public void setAudioOutputDevice(String audioOutputDevice) {
            this.audioOutputDevice = audioOutputDevice;
        }

        public boolean isPushToTalkEnabled() {
            return pushToTalkEnabled;
        }

        public void setPushToTalkEnabled(boolean pushToTalkEnabled) {
            this.pushToTalkEnabled = pushToTalkEnabled;
        }

        public String getPushToTalkControllerName() {
            return pushToTalkControllerName;
        }

        public void setPushToTalkControllerName(String pushToTalkControllerName) {
            this.pushToTalkControllerName = pushToTalkControllerName;
        }

        public int getPushToTalkButtonIndex() {
            return pushToTalkButtonIndex;
        }

        public void setPushToTalkButtonIndex(int pushToTalkButtonIndex) {
            this.pushToTalkButtonIndex = pushToTalkButtonIndex;
        }

        public int getPushToTalkMouseButton() {
            return pushToTalkMouseButton;
        }

        public void setPushToTalkMouseButton(int pushToTalkMouseButton) {
            this.pushToTalkMouseButton = pushToTalkMouseButton;
        }

        public boolean isSleepWake() {
            return sleepWake;
        }

        public void setSleepWake(boolean sleepWake) {
            this.sleepWake = sleepWake;
        }

        public boolean isNoiseReductionEnabled() {
            return noiseReductionEnabled;
        }

        public void setNoiseReductionEnabled(boolean noiseReductionEnabled) {
            this.noiseReductionEnabled = noiseReductionEnabled;
        }

        public int getNoiseReductionStrength() {
            return noiseReductionStrength;
        }

        public void setNoiseReductionStrength(int noiseReductionStrength) {
            this.noiseReductionStrength = noiseReductionStrength;
        }

        public double getOverlayAlpha() {
            return overlayAlpha;
        }

        public void setOverlayAlpha(double overlayAlpha) {
            this.overlayAlpha = overlayAlpha;
        }

        /**
         * {@code 0} means the commander has not chosen one, so it is derived from screen height.
         */
        public double getOverlayFontScale() {
            return overlayFontScale;
        }

        public void setOverlayFontScale(double overlayFontScale) {
            this.overlayFontScale = overlayFontScale;
        }

        public int getOverlayWidth() {
            return overlayWidth;
        }

        public void setOverlayWidth(int overlayWidth) {
            this.overlayWidth = overlayWidth;
        }

        /**
         * {@code -1} means no stored position, so the overlay opens wherever it defaults to.
         */
        public int getOverlayX() {
            return overlayX;
        }

        public void setOverlayX(int overlayX) {
            this.overlayX = overlayX;
        }

        public int getOverlayY() {
            return overlayY;
        }

        /**
         * Where the HUD is drawn: DESKTOP, VR or BOTH. Text, and read back
         * leniently, so a row written by a newer build cannot break an older one.
         */
        public String getOverlayDisplayMode() {
            return overlayDisplayMode;
        }

        public void setOverlayDisplayMode(String overlayDisplayMode) {
            this.overlayDisplayMode = overlayDisplayMode;
        }

        /**
         * Where the HUD hangs in the headset: TOP, TOP_RIGHT, RIGHT and so on. Text, and read back
         * leniently, so a row written by a newer build cannot break an older one.
         */
        public String getOverlayVrPosition() {
            return overlayVrPosition;
        }

        public boolean isOverlayVisible() {
            return overlayVisible;
        }

        public void setOverlayVisible(boolean overlayVisible) {
            this.overlayVisible = overlayVisible;
        }

        /**
         * The overlay palette overrides, as stored. Text, and parsed leniently, so a role written by a
         * newer build cannot break an older one - it is dropped and the rest of the palette still applies.
         */
        public String getOverlayColors() {
            return overlayColors;
        }

        public void setOverlayColors(String overlayColors) {
            // NOT NULL DEFAULT '' in the schema, but a row read through a mapper that predates the
            // column still hands back null, and the parser must not have to know that.
            this.overlayColors = overlayColors == null ? "" : overlayColors;
        }

        public String getOverlaySection() {
            return overlaySection;
        }

        public void setOverlaySection(String overlaySection) {
            // Same null guard as the colours: NOT NULL DEFAULT '' in the schema, never null to readers.
            this.overlaySection = overlaySection == null ? "" : overlaySection;
        }

        public String getOverlaySectionPoints() {
            return overlaySectionPoints;
        }

        public void setOverlaySectionPoints(String overlaySectionPoints) {
            this.overlaySectionPoints = overlaySectionPoints == null ? "" : overlaySectionPoints;
        }

        public String getUiTheme() {
            return uiTheme;
        }

        public void setUiTheme(String uiTheme) {
            this.uiTheme = uiTheme == null ? "" : uiTheme;
        }

        public String getWakeWord() {
            return wakeWord;
        }

        public void setWakeWord(String wakeWord) {
            this.wakeWord = wakeWord == null ? "" : wakeWord;
        }

        public String getSleepWord() {
            return sleepWord;
        }

        public void setSleepWord(String sleepWord) {
            this.sleepWord = sleepWord == null ? "" : sleepWord;
        }

        public String getBypassWord() {
            return bypassWord;
        }

        public void setBypassWord(String bypassWord) {
            this.bypassWord = bypassWord == null ? "" : bypassWord;
        }

        public int getMainWindowX() {
            return mainWindowX;
        }

        public void setMainWindowX(int mainWindowX) {
            this.mainWindowX = mainWindowX;
        }

        public int getMainWindowY() {
            return mainWindowY;
        }

        public void setMainWindowY(int mainWindowY) {
            this.mainWindowY = mainWindowY;
        }

        public int getMainWindowWidth() {
            return mainWindowWidth;
        }

        public void setMainWindowWidth(int mainWindowWidth) {
            this.mainWindowWidth = mainWindowWidth;
        }

        public int getMainWindowHeight() {
            return mainWindowHeight;
        }

        public void setMainWindowHeight(int mainWindowHeight) {
            this.mainWindowHeight = mainWindowHeight;
        }

        public boolean isMainWindowMaximized() {
            return mainWindowMaximized;
        }

        public void setMainWindowMaximized(boolean mainWindowMaximized) {
            this.mainWindowMaximized = mainWindowMaximized;
        }

        public boolean isHeadphonesMode() {
            return headphonesMode;
        }

        public void setHeadphonesMode(boolean headphonesMode) {
            this.headphonesMode = headphonesMode;
        }

        public void setOverlayVrPosition(String overlayVrPosition) {
            this.overlayVrPosition = overlayVrPosition;
        }

        public void setOverlayY(int overlayY) {
            this.overlayY = overlayY;
        }
    }
}
