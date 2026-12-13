package elite.intel.crew;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.VoiceGender;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.managers.ShipCrewManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.session.SystemSession;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Who says a station's line aboard the ship being flown: the officer, with its own voice and personality where the
 * commander gave it one, or VEGA when the station is VEGA, the ship's crew is off, or there is no ship yet.
 * <p>
 * An officer that was given nothing of its own speaks in the ship's voice and personality, read here when it speaks
 * rather than copied in when the crew was set up, so changing the ship's voice later carries every officer left on
 * it. Asking for {@link CrewStation#VEGA} reads exactly what was read before the crew existed
 * ({@code SystemSession.getAIPersonality()}, {@code getVoiceGender()}, no voice name), which is what keeps a ship
 * whose crew is off sounding as it always did.
 */
public final class Crew {

    private Crew() {
    }

    /**
     * Everything a prompt and the voice need to speak as one station.
     *
     * @param station     who is speaking: the station asked for, or VEGA when the crew is not on duty
     * @param voiceName   the officer's own voice as the active engine names it, or null for the ship's voice
     * @param personality the personality the line is phrased in
     * @param gender      the grammatical gender the speaker refers to itself in, the gender of the voice heard
     */
    public record Speaker(CrewStation station, @Nullable String voiceName, ShipPersonality personality,
                         VoiceGender gender) {
        public Speaker {
            Objects.requireNonNull(station, "station");
            Objects.requireNonNull(personality, "personality");
            Objects.requireNonNull(gender, "gender");
        }
    }

    /** The speaker for {@code requested} aboard the ship being flown. */
    public static Speaker speaker(CrewStation requested) {
        ShipDao.Ship ship = requested.isVega() ? null : shipWithCrewOn();
        if (ship == null) {
            SystemSession session = SystemSession.getInstance();
            return new Speaker(CrewStation.VEGA, null, session.getAIPersonality(), session.getVoiceGender());
        }
        ShipCrewManager.Assignment own = ShipCrewManager.getInstance().assignment(ship.getShipId(), requested);
        return officer(requested, own);
    }

    /**
     * How a line is heard: who the HUD names as saying it, and the voice the speech request names.
     *
     * @param station who is heard: the station asked for, or VEGA when the crew is not on duty
     * @param name    the officer's own voice as the active engine names it, or null for the ship's voice - the voice
     *                every line was spoken in before the crew existed
     */
    public record Voice(CrewStation station, @Nullable String name) {
        /** VEGA in the ship's own voice: every line that is no officer's. */
        public static final Voice VEGA = new Voice(CrewStation.VEGA, null);

        public Voice {
            Objects.requireNonNull(station, "station");
        }
    }

    /** How {@code requested}'s line is heard aboard the ship being flown. VEGA answers without reading anything. */
    public static Voice voiceOf(CrewStation requested) {
        if (requested.isVega()) return Voice.VEGA;
        Speaker speaker = speaker(requested);
        return new Voice(speaker.station(), speaker.voiceName());
    }

    /**
     * The officers' own voices aboard the ship being flown, so a stranger on the radio is never drawn in one of them.
     * Empty when the crew is off: VEGA's voice is reserved already.
     */
    public static Set<String> officerVoices() {
        ShipDao.Ship ship = shipWithCrewOn();
        if (ship == null) return Set.of();
        TtsProvider engine = SystemSession.getInstance().getTtsProvider();
        return ShipCrewManager.getInstance().assignments(ship.getShipId()).values().stream()
                .map(ShipCrewManager.Assignment::voice)
                .filter(voice -> isInCast(engine, voice))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Whether {@code station} makes its remarks aboard the ship being flown: the crew is on and the commander ticked
     * the officer's Remarks. Never VEGA, whose unasked speech is the announcements the commander already has.
     */
    public static boolean remarksOn(CrewStation station) {
        if (station.isVega()) return false;
        ShipDao.Ship ship = shipWithCrewOn();
        return ship != null && ShipCrewManager.getInstance().assignment(ship.getShipId(), station).remarks();
    }

    private static Speaker officer(CrewStation station, ShipCrewManager.Assignment own) {
        SystemSession session = SystemSession.getInstance();
        TtsProvider engine = session.getTtsProvider();
        // WHY a voice the engine lacks reads as the ship's: the engine would otherwise collapse it to its default,
        // a stranger nobody picked. An engine switch clears these, so only a hand-edited row can get here.
        String voice = isInCast(engine, own.voice()) ? own.voice() : null;
        VoiceGender gender = voice == null ? session.getVoiceGender() : engine.voiceGender(voice);
        return new Speaker(station, voice, personality(own.personality(), session), gender);
    }

    private static ShipPersonality personality(@Nullable String own, SystemSession session) {
        if (own == null) return session.getAIPersonality();
        try {
            return ShipPersonality.valueOf(own);
        } catch (IllegalArgumentException unknown) {
            // WHY: a personality this build no longer has phrases the line as the ship's, never as nothing.
            return session.getAIPersonality();
        }
    }

    private static boolean isInCast(TtsProvider engine, @Nullable String voice) {
        return voice != null && engine.voiceRoster().anyMatch(voice::equals);
    }

    /** The ship being flown when its crew is on, else null. */
    @Nullable
    private static ShipDao.Ship shipWithCrewOn() {
        ShipDao.Ship ship = ShipManager.getInstance().getShip();
        if (ship == null || ship.getShipId() == null) return null;
        return ShipCrewManager.getInstance().isCrewEnabled(ship.getShipId()) ? ship : null;
    }
}
