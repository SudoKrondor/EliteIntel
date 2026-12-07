package elite.intel.ui.overlay;

import java.util.List;

/**
 * Which page of a long card the overlay shows.
 * <p>
 * The overlay has room for {@link #ROWS} rows, so a long list - bookmarks, ship builds, HGE candidates, saved
 * routes - is read there a page at a time, turned by voice. The card itself carries every row, plus the page the
 * commander last turned to. A display with room for the whole list scrolls it and brings that page into view, and
 * the overlay cuts the page out with {@link #overlayView}.
 *
 * @param index the page the commander turned to, from 0. It may lie past the end of a list that shrank since, in
 *              which case the last page shows.
 */
public record HudPage(int index) {

    /**
     * A row per slot the renderer has - {@code MAX_ROWS} in {@code overlay/src/hud.h}.
     */
    public static final int ROWS = 8;

    /**
     * How many pages this many rows fill. Never 0: an empty list is still one (empty) page.
     */
    public static int count(int rowCount) {
        return Math.max(1, (rowCount + ROWS - 1) / ROWS);
    }

    /**
     * The page the overlay actually shows of this many rows, from 0: {@link #index} brought back inside the list.
     */
    public int shown(int rowCount) {
        return Math.clamp(index, 0, count(rowCount) - 1);
    }

    /**
     * Where that page starts in the list.
     */
    public int firstRow(int rowCount) {
        return shown(rowCount) * ROWS;
    }

    /**
     * How many rows that page holds: {@link #ROWS}, or what is left on the last page.
     */
    public int rowsShown(int rowCount) {
        return Math.min(ROWS, rowCount - firstRow(rowCount));
    }

    /**
     * What the overlay shows of a card: the card itself when it has no pages, otherwise the rows of its page, with
     * the page number in the subtitle after the card's own subtitle, if it has one.
     */
    static HudObjective overlayView(HudObjective card) {
        HudPage page = card.page();
        if (page == null) return card;
        int pages = count(card.rows().size());
        int shown = page.shown(card.rows().size());
        int from = shown * ROWS;
        List<HudRow> rows = card.rows().subList(from, from + page.rowsShown(card.rows().size()));
        String number = String.valueOf(shown + 1);
        String of = String.valueOf(pages);
        // WHY these two keys: they are the page subtitles the paged cards wrote before the overlay did the paging.
        // "bookmarkPage" is the bare page number every list without a subtitle of its own uses; "hgePage" puts the
        // card's subtitle in front of it.
        String subtitle = card.subtitle() == null || card.subtitle().isBlank()
                ? HudText.get("overlay.card.subtitle.bookmarkPage", number, of)
                : HudText.get("overlay.card.subtitle.hgePage", card.subtitle(), number, of);
        return new HudObjective(card.id(), card.title(), subtitle, rows, card.priority());
    }
}
