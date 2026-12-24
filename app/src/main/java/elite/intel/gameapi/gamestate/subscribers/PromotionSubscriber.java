package elite.intel.gameapi.gamestate.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.announcements.Announcement;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.gameapi.journal.events.PromotionEvent;
import elite.intel.gameapi.journal.events.dto.RankAndProgressDto;
import elite.intel.session.PlayerSession;
import elite.intel.util.Ranks;

import static elite.intel.util.StringUtls.localizedEvent;

public class PromotionSubscriber {

    @Subscribe
    public void onPromotionEvent(PromotionEvent event) {
        Integer imperialNavyRank = event.getEmpire();
        Integer combatRank = event.getCombat();
        Integer tradeRank = event.getTrade();
        Integer exploreRank = event.getExplore();
        Integer soldier = event.getSoldier();
        Integer federalNavyRank = event.getFederation();
        Integer exobiologyRank = event.getExobiologist();

        PlayerSession session = PlayerSession.getInstance();
        RankAndProgressDto rankAndProgressDto = session.getRankAndProgressDto();

        // Whatever career this promotion is in, the highest rank held moves with it - a commander who
        // just turned Elite has earned Shinrarta Dezhra now, not at the next game load.
        for (Integer careerRank : new Integer[]{combatRank, tradeRank, exploreRank, soldier, exobiologyRank, event.getCqc()}) {
            rankAndProgressDto.raiseCareerRank(careerRank);
        }
        session.setRankAndProgressDto(rankAndProgressDto);

        if (imperialNavyRank != null) {
            String string = Ranks.getImperialRankMap().get(imperialNavyRank);
            congratulate(localizedEvent("event.promotion.imperialNavy", string));
            rankAndProgressDto.setCombatRankEmpire(event.getEmpire());
            session.setRankAndProgressDto(rankAndProgressDto);
        }
        if (federalNavyRank != null) {
            String string = Ranks.getFederationRankMap().get(federalNavyRank);
            congratulate(localizedEvent("event.promotion.federalNavy", string));
            rankAndProgressDto.setCombatRankFederation(event.getFederation());
            session.setRankAndProgressDto(rankAndProgressDto);
        }
        if (combatRank != null) {
            String string = Ranks.getCombatRankMap().get(combatRank);
            congratulate(localizedEvent("event.promotion.combat", string));
            rankAndProgressDto.setCombatRank(string);
            session.setRankAndProgressDto(rankAndProgressDto);
        }

        //other ranks are not used for honorifics etc. the data will update on next game session load.
        if (tradeRank != null) {
            String string = Ranks.getTradeRankMap().get(tradeRank);
            congratulate(localizedEvent("event.promotion.trade", string));
        }
        if (exploreRank != null) {
            String string = Ranks.getExplorationRankMap().get(exploreRank);
            congratulate(localizedEvent("event.promotion.exploration", string));
        }
        if (exobiologyRank != null) {
            String string = Ranks.getExobiologyRankMap().get(exobiologyRank);
            congratulate(localizedEvent("event.promotion.exobiology", string));
        }
        if (soldier != null) {
            String string = Ranks.getMercenaryRankMap().get(soldier);
            congratulate(localizedEvent("event.promotion.soldier", string));
        }
    }

    private static void congratulate(String promotion) {
        if (!AnnouncementManager.getInstance().allows(Announcement.PROMOTIONS)) return;
        VegaRuntime.narrator().narrate(promotion, "Congratulate the commander on their promotion and state the new rank clearly.");
    }
}
