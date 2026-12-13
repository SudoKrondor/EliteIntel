package elite.intel.crew.remarks;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.crew.Crew;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.CartographicDataManager;
import elite.intel.gameapi.cartography.CartographicBody;
import elite.intel.gameapi.cartography.CartographicValue;
import elite.intel.gameapi.journal.events.FSSAllBodiesFoundEvent;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static elite.intel.util.StringUtls.localizedEvent;
import static elite.intel.util.TTSFriendlyNumberConverter.formatCreditsForSpeech;

/**
 * The science officer's remark: once the FSS has found every body in a system, which of them are worth mapping and
 * what mapping them would pay.
 * <p>
 * The moment is the end of the FSS because that is when the list is whole and the commander is deciding where to fly
 * next; said after every scan it would be a running commentary. Bodies already mapped are left out, and so is every
 * star: the DSS maps only planets.
 */
public class WorthMappingRemark {

    /**
     * What a body must pay once mapped to be named, in credits. WHY this figure: it keeps the terraformables, water
     * worlds, Earth-likes and ammonia worlds a commander maps for money, and drops the rocks and icy bodies that pay
     * tens of thousands - naming those would make the remark noise in every system.
     */
    static final long WORTH_MAPPING = 500_000;

    @Subscribe
    public void onAllBodiesFound(FSSAllBodiesFoundEvent event) {
        if (event.isReplay() || !Crew.remarksOn(CrewStation.SCIENCE)) return;
        List<CartographicBody> bodies = CartographicDataManager.getInstance().bodiesIn(event.getSystemAddress());
        line(bodies, event.getSystemName()).ifPresent(line -> EventNarrator.say(CrewStation.SCIENCE, line));
    }

    /** One body worth mapping, by the name a commander calls it. */
    record Candidate(String name, long valueMapped) {
    }

    /**
     * The line to say, or empty when nothing in the system is worth mapping. Two bodies at most are named and the
     * rest summed into the total, so the line stays short in a rich system.
     */
    static Optional<String> line(List<CartographicBody> bodies, String systemName) {
        List<Candidate> worth = worthMapping(bodies, systemName);
        if (worth.isEmpty()) return Optional.empty();
        String pays = formatCreditsForSpeech(worth.stream().mapToLong(Candidate::valueMapped).sum());
        return Optional.of(switch (worth.size()) {
            case 1 -> localizedEvent("event.crew.worthMapping.one", worth.get(0).name(), pays);
            case 2 -> localizedEvent("event.crew.worthMapping.two", worth.get(0).name(), worth.get(1).name(), pays);
            default -> localizedEvent("event.crew.worthMapping.more", worth.get(0).name(), worth.get(1).name(), pays);
        });
    }

    /** The unmapped planets that would pay at least {@link #WORTH_MAPPING} once mapped, the richest first. */
    static List<Candidate> worthMapping(List<CartographicBody> bodies, String systemName) {
        return bodies.stream()
                .filter(body -> !body.isStar() && !body.mapped())
                // WHY efficient: a commander mapping for the money meets the probe target, and the line is a
                // promise about what they will be paid for doing it.
                .map(body -> new Candidate(shortName(body.bodyName(), systemName),
                        CartographicValue.body(body.withMapping(true))))
                .filter(candidate -> candidate.valueMapped() >= WORTH_MAPPING)
                .sorted(Comparator.comparingLong(Candidate::valueMapped).reversed())
                .toList();
    }

    /** "A 3" for "Col 285 Sector AB-C d12 A 3": the system is where we are, so saying it again is noise. */
    static String shortName(String bodyName, String systemName) {
        if (bodyName == null || systemName == null) return bodyName;
        String prefix = systemName + " ";
        if (bodyName.regionMatches(true, 0, prefix, 0, prefix.length()) && bodyName.length() > prefix.length()) {
            return bodyName.substring(prefix.length());
        }
        return bodyName;
    }
}
