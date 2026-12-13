package elite.intel.crew.remarks;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.crew.Crew;
import elite.intel.crew.CrewStation;
import elite.intel.db.dao.ConstructionSiteDao.Site;
import elite.intel.db.managers.ConstructionSiteManager;
import elite.intel.gameapi.colonisation.ActiveConstructionSite;
import elite.intel.gameapi.colonisation.CarrierStockpile;
import elite.intel.gameapi.colonisation.ConstructionCargo;
import elite.intel.gameapi.colonisation.ConstructionCargo.Outstanding;
import elite.intel.gameapi.colonisation.ConstructionShopping;
import elite.intel.gameapi.colonisation.ConstructionShopping.Line;
import elite.intel.gameapi.colonisation.ShoppingShelves;
import elite.intel.gameapi.colonisation.ShoppingShelves.Shop;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.PlayerSession;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import static elite.intel.util.StringUtls.localizedEvent;

/**
 * The quartermaster's remark: opening a market's commodities while a construction build is live, which of the
 * build's goods this market has, and which still have to be bought elsewhere.
 * <p>
 * It is the other half of {@code ConstructionShoppingAnnouncer}'s "nothing left to buy here", and reads the build
 * the same way - the depot's manifest less the hold, measured against the carrier's stockpile - so the two never
 * disagree about a good. A market with nothing the build still needs says nothing: that is no part of the trip.
 * <p>
 * Two goods at most are named in each sentence and the rest summed up (the commander's call, 2026-12-13): a build
 * wants a dozen goods, and the whole list would take longer to say than to read off the HUD card.
 * <p>
 * Once per market, latched like the announcer's line, so reopening the screen to buy more does not repeat it.
 */
public class BuildGoodsHereRemark {

    /** The market this was last said for, or {@code 0}. A MarketID, so another shop arms it again. */
    private final AtomicLong saidFor = new AtomicLong(0);

    @Subscribe
    public void onMarket(GameEvents.MarketEvent event) {
        if (!Crew.remarksOn(CrewStation.LOGISTICS)) return;
        Site site = ConstructionSiteManager.getInstance().currentSite();
        if (!ActiveConstructionSite.isLive(site)) return;
        Optional<Shop> shop = ShoppingShelves.getInstance().current();
        if (shop.isEmpty()) return;
        if (saidFor.get() == shop.get().marketId()) return;

        List<Outstanding> manifest = ConstructionCargo.outstanding(
                ConstructionSiteManager.getInstance().requirements(site.getMarketId()),
                ConstructionCargo.heldBySymbol(PlayerSession.getInstance().getShipCargo()));
        if (manifest.isEmpty()) return;
        CarrierStockpile.Stash stash = CarrierStockpile.forBuild(site, symbols(manifest)).orElse(null);

        List<Line> here = ConstructionShopping.stillShort(
                ConstructionShopping.soldHere(manifest, shop.get().stock(), stash));
        List<Line> elsewhere = ConstructionShopping.stillToAcquire(manifest, stash).stream()
                .filter(line -> !shop.get().stock().contains(line.symbol()))
                .toList();
        Optional<String> line = line(names(here), names(elsewhere));
        if (line.isEmpty()) return;
        saidFor.set(shop.get().marketId());
        EventNarrator.say(CrewStation.LOGISTICS, line.get());
    }

    /** The line to say, or empty when this market has nothing the build still needs. */
    static Optional<String> line(List<String> here, List<String> elsewhere) {
        if (here.isEmpty()) return Optional.empty();
        String hereLine = named("event.crew.goodsHere", here);
        if (elsewhere.isEmpty()) return Optional.of(hereLine);
        return Optional.of(hereLine + " " + named("event.crew.goodsElsewhere", elsewhere));
    }

    /** One sentence naming at most two goods: the {@code .one}, {@code .two} or {@code .more} form of {@code key}. */
    private static String named(String key, List<String> goods) {
        return switch (goods.size()) {
            case 1 -> localizedEvent(key + ".one", goods.get(0));
            case 2 -> localizedEvent(key + ".two", goods.get(0), goods.get(1));
            default -> localizedEvent(key + ".more", goods.get(0), goods.get(1));
        };
    }

    private static List<String> names(List<Line> lines) {
        return lines.stream().map(line -> ConstructionCargo.displayName(line.good())).toList();
    }

    private static Set<String> symbols(List<Outstanding> manifest) {
        return manifest.stream().map(Outstanding::symbol).collect(Collectors.toUnmodifiableSet());
    }
}
