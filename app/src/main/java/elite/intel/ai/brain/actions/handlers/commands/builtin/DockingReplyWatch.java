package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.common.eventbus.Subscribe;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.journal.events.BaseEvent;
import elite.intel.gameapi.journal.events.DockingDeniedEvent;
import elite.intel.gameapi.journal.events.DockingRequestedEvent;

import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Listens for the journal's proof that a docking request reached a station, for as long as a docking request
 * command is running. On the bus only between construction and {@link #close()}; it lives outside the scanned
 * subscriber packages so startup never registers it.
 */
final class DockingReplyWatch implements AutoCloseable {

    private final BlockingQueue<BaseEvent> replies = new LinkedBlockingQueue<>();

    DockingReplyWatch() {
        GameEventBus.register(this);
    }

    @Subscribe
    public void onDockingRequested(DockingRequestedEvent event) {
        offer(event);
    }

    @Subscribe
    public void onDockingDenied(DockingDeniedEvent event) {
        offer(event);
    }

    private void offer(BaseEvent event) {
        if (!event.isReplay()) {
            replies.add(event);
        }
    }

    void forgetEarlierReplies() {
        replies.clear();
    }

    /**
     * @return true if a reply arrived within the timeout; false on timeout or interruption (the interrupt flag is
     * kept for the caller to see)
     */
    boolean awaitReply(Duration timeout) {
        try {
            return replies.poll(timeout.toMillis(), TimeUnit.MILLISECONDS) != null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public void close() {
        GameEventBus.unregister(this);
    }
}
