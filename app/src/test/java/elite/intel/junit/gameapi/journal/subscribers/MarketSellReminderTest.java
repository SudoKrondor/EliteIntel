package elite.intel.junit.gameapi.journal.subscribers;

import com.google.gson.JsonObject;
import elite.intel.db.dao.DestinationReminderDao.Reminder;
import elite.intel.db.dao.TradeRouteDao;
import elite.intel.db.managers.ReminderManager;
import elite.intel.db.util.Database;
import elite.intel.gameapi.journal.events.MarketSellEvent;
import elite.intel.gameapi.journal.subscribers.MarketSellEventSubscriber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * A sale with no trade leg left clears the reminder the trade left, and only that one.
 */
class MarketSellReminderTest {

    private static final long MARKET = 3223343616L;
    private static final int DEBOUNCE_MS = 50;
    private static final int BRIEFING_QUIET_MS = 150;
    /**
     * Well past the quiet period, so a reminder still there was kept rather than not reached yet.
     */
    private static final int SETTLED_MS = 1000;

    private final ReminderManager reminders = ReminderManager.getInstance();
    private final MarketSellEventSubscriber subscriber =
            new MarketSellEventSubscriber(DEBOUNCE_MS, BRIEFING_QUIET_MS);

    @BeforeEach
    void setUp() {
        clearRoute();
        reminders.clearAll();
    }

    @AfterEach
    void tearDown() {
        subscriber.shutdown();
        clearRoute();
        reminders.clearAll();
    }

    @Test
    void aSaleWithNoRouteKeepsAnErrandNoTradeLeft() throws InterruptedException {
        reminders.setReminder("Visit Bart Station port.", "Alioth");

        sellAndSettle();

        Reminder kept = reminders.getReminder();
        assertNotNull(kept, "a sale does not finish an errand from a search");
        assertEquals("Visit Bart Station port.", kept.getReminder());
    }

    @Test
    void theSaleThatEndsTheRouteClearsTheTradesReminder() throws InterruptedException {
        saveOneLegRoute();
        reminders.setTradeReminder("Sell at Hutton Orbital", "Alpha Centauri");

        subscriber.onMarketSellEvent(sale(MARKET));

        awaitTrue(() -> reminders.getReminder() == null);
    }

    @Test
    void anErrandSetOverTheTradesIsNotTheTrades() throws InterruptedException {
        reminders.setTradeReminder("Sell at Hutton Orbital", "Alpha Centauri");
        reminders.setReminder("Visit Bart Station port.", "Alioth");

        sellAndSettle();

        assertNotNull(reminders.getReminder());
        assertFalse(reminders.getReminder().isFromTrade());
    }

    /**
     * The reminder the briefing itself pins is the trade's, so the sale that ends the route takes it down.
     */
    @Test
    void theNextLegsReminderIsTheTrades() throws InterruptedException {
        saveOneLegRoute();
        reminders.setNote("Meet the wing");

        subscriber.onMarketSellEvent(sale(MARKET + 1));

        awaitTrue(() -> reminders.getReminder() != null);
        assertTrue(reminders.getReminder().isFromTrade());
        assertEquals("Meet the wing", reminders.getNote(), "the next leg never takes the commander's own reminder");
    }

    // ── fixtures ─────────────────────────────────────────────────────────────

    private void sellAndSettle() throws InterruptedException {
        subscriber.onMarketSellEvent(sale(MARKET));
        Thread.sleep(SETTLED_MS);
    }

    private static void awaitTrue(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > deadline) fail("Condition not met within 5 seconds");
            Thread.sleep(25);
        }
    }

    private static void clearRoute() {
        Database.withDao(TradeRouteDao.class, dao -> {
            dao.clear();
            return null;
        });
    }

    private static void saveOneLegRoute() {
        Database.withDao(TradeRouteDao.class, dao -> {
            TradeRouteDao.TradeRoute leg = new TradeRouteDao.TradeRoute();
            leg.setLegNumber(1);
            leg.setTotalLegs(1);
            leg.setJson("{\"stopNumber\":1"
                    + ",\"sourceSystem\":\"Sol\",\"sourceStation\":\"Abraham Lincoln\""
                    + ",\"destinationSystem\":\"Alpha Centauri\",\"destinationStation\":\"Hutton Orbital\""
                    + ",\"commodities\":[{\"name\":\"Gold\",\"amount\":100}]"
                    + ",\"destinationMarketId\":" + MARKET + "}");
            dao.save(leg);
            return null;
        });
    }

    private static MarketSellEvent sale(long marketId) {
        JsonObject json = new JsonObject();
        json.addProperty("timestamp", Instant.now().toString());
        json.addProperty("event", "MarketSell");
        json.addProperty("MarketID", marketId);
        json.addProperty("Type", "gold");
        json.addProperty("Count", 10);
        json.addProperty("SellPrice", 1000);
        json.addProperty("TotalSale", 10000);
        json.addProperty("AvgPricePaid", 500);
        return new MarketSellEvent(json);
    }
}
