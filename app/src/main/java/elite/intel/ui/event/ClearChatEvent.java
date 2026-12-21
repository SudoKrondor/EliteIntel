package elite.intel.ui.event;

/**
 * Clears the AI tab's conversation when the services start: VEGA's memory of it starts afresh with them. The system
 * log is kept across the restart, so a support bundle sent after one still shows VEGA's lines from before it
 * (support report JD56RU, 2026-12-20); the log is bounded by its own transcript cap.
 */
public class ClearChatEvent {
}
