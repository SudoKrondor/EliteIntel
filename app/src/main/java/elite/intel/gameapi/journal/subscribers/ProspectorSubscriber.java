package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.FuzzySearch;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.CommodityCatalogue;
import elite.intel.gameapi.journal.events.ProspectedAsteroidEvent;
import elite.intel.session.PlayerSession;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

import static elite.intel.util.StringUtls.capitalizeWords;
import static elite.intel.util.StringUtls.localizedEvent;

@SuppressWarnings("unused")
public class ProspectorSubscriber {

    @Subscribe
    public void onProspectedAsteroidEvent(ProspectedAsteroidEvent event) {
        Thread.ofVirtual().start(() -> {
            learnGoods(event);
            PlayerSession playerSession = PlayerSession.getInstance();
            if (!AnnouncementManager.getInstance().allows(Announcement.MINING)) return;

            String phrase = prospectorPhrase(event, playerSession.getMiningTargets());
            if (phrase.isEmpty()) return;

            // A core is worth cutting in for: it is rare, and the rock drifts out of range while the
            // VEGA finishes whatever it was saying.
            VegaRuntime.narrator(CrewStation.LOGISTICS).announce(phrase, event.isCore());
        });
    }

    /**
     * What the prospector hit is worth saying, or an empty string when it is worth nothing.
     * <p>
     * Two independent reasons to speak, and a core is the one that does not depend on what the
     * commander is mining for: core asteroids are rare, they have to be cracked rather than mined,
     * and passing one by unremarked because its surface minerals were off the target list is a
     * worse miss than one more line of chatter. A rock can be both, and then both are said.
     */
    static String prospectorPhrase(ProspectedAsteroidEvent event, Set<String> miningTargets) {
        StringBuilder sb = new StringBuilder();

        if (event.isCore()) {
            sb.append(localizedEvent("event.mining.motherlodeDetected", spokenMotherlode(event.getMotherlodeMaterial())));
        }

        if (event.getMaterials() != null) {
            for (ProspectedAsteroidEvent.Material material : event.getMaterials()) {
                if (material == null) continue;
                if (material.getName() == null || material.getName().isEmpty()) continue;

                String prospectedMaterial = capitalizeWords(material.getName());
                if (miningTargets.contains(prospectedMaterial)) {
                    if (!sb.isEmpty()) sb.append(" ");
                    sb.append(localizedEvent("event.mining.prospectorDetected",
                            String.format(Locale.ROOT, "%.2f", material.getProportion()), material.getName()));
                    break;
                }
            }
        }

        return sb.toString();
    }

    /**
     * The prospector names each mineral in the rock with its display name beside the symbol, so an ore
     * this build has never heard of is learned here - before the announcement, which then already knows
     * its name. The motherlode is not learned: it comes as a bare symbol with no display name, and a
     * run-together symbol is not a name worth remembering.
     */
    private static void learnGoods(ProspectedAsteroidEvent event) {
        if (event.getMaterials() == null) return;
        CommodityCatalogue.getInstance().learnAll(Arrays.stream(event.getMaterials())
                .filter(material -> material != null && material.getName() != null && !material.getName().isEmpty())
                .map(material -> new CommodityCatalogue.Sighting(material.getName(), material.getNameLocalised()))
                .toList());
    }

    /**
     * {@code MotherlodeMaterial} is a bare FDev symbol with no {@code _Localised} sibling, so the
     * spoken name has to be looked up. A symbol the commodities table does not know still gets
     * announced - the core matters more than the label - with the run-together symbol split back
     * into words so it is not read out as one.
     */
    private static String spokenMotherlode(String symbol) {
        String localized = FuzzySearch.localizedCommodityNameForSymbol(symbol);
        return localized != null ? localized : symbol.replaceAll("(?<=[a-z])(?=[A-Z])", " ");
    }
}
