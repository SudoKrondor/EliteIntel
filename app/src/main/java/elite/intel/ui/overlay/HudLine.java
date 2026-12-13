package elite.intel.ui.overlay;

/**
 * One line of the conversation, as the HUD displays show it.
 * <p>
 * Only the commander and the ship's AI speak on the HUD. Radio traffic - stations, carriers, other commanders - is
 * heard but never shown: it filled the card's few conversation lines with chatter the commander had not asked
 * for, and pushed out the line they look back for, such as the port VEGA just named.
 *
 * @param id      rises with every line the feed hands out, so a display that is sent the last few lines again on
 *                connecting can tell the ones it already has
 * @param speaker who said it, which is what the line is coloured by
 * @param name    what to label the line with: the commander's name, the ship's for VEGA, or a crew officer's
 *                role when the ship's crew is on
 * @param text    what was said
 */
public record HudLine(long id, Speaker speaker, String name, String text) {

    public enum Speaker {
        /**
         * The commander, word for word as the speech recognition heard them.
         */
        COMMANDER,
        /**
         * VEGA, the ship's AI, or one of its crew officers.
         */
        AI
    }
}
