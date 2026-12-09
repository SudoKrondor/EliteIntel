# Location Bookmarks: Search and Categories

**Status:** V2.0, branch `V2.0-Bookmark-Search-and-Categories`. Krondor agreed to the feature being tried on its own
branch (2026-12-07). Spec for the search box written 2026-12-08; search box built 2026-12-09, waiting on `app:test` and a try in the app. Categories come later and will
get their own section here.

The Bookmarks page of the Commander tab (`LocationBookmarksTabPanel`) lists every bookmark in the order the HUD <!-- terminology-ok: the tab is named Commander -->
card numbers them. With a few dozen bookmarks the list is hard to scan. A search box narrows the table to the
bookmarks that match what the user types.

The search is UI only. It changes nothing in the database, the export file, the HUD card or the voice commands.

---

## Search box

### Where it sits

In the bottom button bar, between the move buttons on the left (Move Up, Move Down) and the tick-box actions on the
right (Export, Import, Delete). It is the existing `HudSearchField` in its `STANDARD` variant: search icon,
placeholder text, and the × that clears it.

**Why not a full-width bar above the table**, as on Built-in Commands and Custom Commands: Alan chose the bottom bar
(2026-12-08). The page is one table with one button bar, and the search sits with the other controls that act on
the list.

### What it matches

Each row is matched against three things, all as the user sees them in the app's language:

- the Name column text (the user's own name for the bookmark, or else the place, as `LocationBookmarkCard.label`
  gives it),
- the star system,
- the bookmark's kind (`bookmarks.kind.*`: Star system, Station, Planetary port, Planet, Planet surface).

Case is ignored, and part of a word matches. The box is split on spaces and **every word must appear somewhere** in
those three, in any order. A blank box matches every row.

**Why every word, when the other two searches match one literal phrase** (Alan, 2026-12-08): a bookmark's place is
split across fields. "nut babcock" names the system and the station of one bookmark, and "surface hip" its kind and
system. A single phrase finds neither.

### How the table behaves while a search is active

| What | Behaviour | Why |
|---|---|---|
| Filtering | Live, on every edit; no Enter | Same as the other search fields |
| Row numbers | Each row keeps its real list number (a filtered table may show 2, 7, 11) | The number is the one "navigate to bookmark N" takes |
| Move Up / Move Down, Alt+Up / Alt+Down | Disabled until the box is cleared | Moving a row past hidden ones changes HUD numbers and pages the user cannot see |
| Page-break lines | Not drawn | They mark HUD card pages, which follow the full list |
| Header tick box | Ticks and unticks the visible rows only | |
| Ticks on hidden rows | Kept, and count again once the box is cleared | A search does not throw away work |
| Export, Delete | Act only on ticked rows that are visible | Nothing hidden is exported or deleted by surprise |
| List refresh (voice save or delete, rename, import) | The search is applied again to the new list | |
| Commander switch | The box is cleared | A different commander's bookmarks | <!-- terminology-ok: bookmarks are stored per game commander -->
| App start | The box starts empty | A list that opens filtered looks like lost bookmarks |
| Keyboard | No Ctrl+F, no Esc; the × clears | Esc-clears-search was rejected for V1.2 (see [UI Component Map](02-features/bindforge/ui-component-map.md), gap 6) |

### Sources

| Shown or used | Comes from |
|---|---|
| Rows in the table | `LocationBookmarkManager.inOrder()` (already loaded by the page) |
| Row number | The row's place in that full list, as today |
| Name text matched | `LocationBookmarkCard.label(bookmark)`, the same text the Name column shows |
| Star system matched | `LocationBookmark.starSystem()` |
| Kind matched | `bookmarks.kind.<KIND>` in the `gui*.properties` bundles (already in all nine) |
| Placeholder | New key `bookmarks.search.placeholder`, in all nine `gui*.properties` bundles |
| × tooltip | The existing `actions.commands.search.clearTooltip`, as Custom Commands uses it |
| Ticks | The table model's existing tick set, keyed by bookmark id |

---

## Decisions

| Date | Decision | By |
|---|---|---|
| 2026-12-07 | Search and categories may be tried on a dedicated branch | Krondor |
| 2026-12-08 | Search box first; UI only | Alan |
| 2026-12-08 | Search box in the bottom bar, `HudSearchField` STANDARD | Alan |
| 2026-12-08 | Match name, star system and kind; every word, any order | Alan |
| 2026-12-08 | Export and Delete act only on visible ticked rows | Alan |
| 2026-12-08 | Move Up / Move Down disabled while searching | Alan |
| 2026-12-08 | No Ctrl+F or Esc; the × clears | Alan |
| 2026-12-08 | Box starts empty at launch and on a commander switch | Alan | <!-- terminology-ok: bookmarks are stored per game commander -->
