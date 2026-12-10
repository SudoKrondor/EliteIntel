# Location Bookmarks: Search and Categories

**Status:** V2.0, branch `V2.0-Bookmark-Search-and-Categories`. Krondor agreed to the feature being tried on its own
branch (2026-12-07). Search box: spec, build and a try in the app 2026-12-08. Categories: spec and build
2026-12-08, then code-review fixes the same day, waiting on `app:test` and a try in the app.

The Bookmarks page of the Commander tab (`LocationBookmarksTabPanel`) lists every bookmark in the order the HUD <!-- terminology-ok: the tab is named Commander -->
card numbers them. With a few dozen bookmarks the list is hard to scan. A search box narrows the table to the
bookmarks that match what the user types.

The search is UI only. It changes nothing in the database, the export file, the HUD card or the voice commands.

---

## Search box

### Where it sits

In the bottom button bar, between the move buttons on the left (Move Up, Move Down) and the tick-box actions on the
right (Set Category, Export, Import, Delete). It is the existing `HudSearchField` in its `STANDARD` variant: search icon,
placeholder text, and the × that clears it.

**Why not a full-width bar above the table**, as on Built-in Commands and Custom Commands: Alan chose the bottom bar
(2026-12-08). The page is one table with one button bar, and the search sits with the other controls that act on
the list.

### What it matches

Each row is matched against four things, all as the user sees them in the app's language:

- the Name column text (the user's own name for the bookmark, or else the place, as `LocationBookmarkCard.label`
  gives it),
- the star system,
- the bookmark's kind (`bookmarks.kind.*`: Star system, Station, Planetary port, Planet, Planet surface),
- the bookmark's category, when it has one (see [Categories](#categories)).

Case is ignored, and part of a word matches. The box is split on spaces and **every word must appear somewhere** in
those four, in any order. A blank box matches every row.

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

## Categories

Each bookmark can carry **one category**, a short name the user types, such as *Exobiology* or *Trade*. A bookmark
with no category has none; there is no "Uncategorized" entry stored. This first step is **UI only**: it proves
categories work before any voice command uses them (see [Later](#later-voice-commands)).

**Why one category and not several tags** (Alan, 2026-12-08): the voice commands planned for later file a bookmark
into one category and list one category, and one value per bookmark keeps both simple to say and to hear.

### What the user sees

- **Category column** in the Bookmarks table, after Star System.
- **Category field** in the bookmark dialog (double-click a row), under Display Name. A plain text field, at most
  **50 characters**, counted as the user sees them (an emoji is one). Leading and trailing spaces are dropped, a run
  of spaces inside it is kept as one, and a blank field clears the category.
- **Set Category button** with Export, Import and Delete. It asks for a name and applies it to the ticked rows that
  are showing, as Export and Delete do. A blank name clears the category on those rows.
- **Search** also looks through the category, so typing *exobiology* in the search box lists that category.

A category exists only while a bookmark carries it. There is no separate list of categories to manage, and no
rename-everywhere: to rename one, search for it, tick the rows and use Set Category.

**Case does not make two categories** (Krondor, 2026-12-09, from the code review). A category typed in another case
than one already in use is saved under the spelling in use: "engineers" typed where "Engineers" exists files into
"Engineers" (`LocationBookmark.spelledAs`), when saved from the dialog, by Set Category and on import. The rows being
changed do not count as "in use", so ticking every bookmark of a category and retyping it is how its spelling
changes. The search already ignores case, and the planned voice filter needs one answer to "is this the same
category?".

**Why no category list or manager** (Alan, 2026-12-08): keep it simple until categories have proven themselves.

### Export and import

- An export writes each bookmark's category as a new `category` field in the same file format. **The format number
  stays 1**, so older versions still import the file and just leave the category out (Gson ignores a field it does
  not know).
- An import keeps the category written in the file. An entry that is a duplicate is still not imported, so its
  category is not merged into the existing bookmark - import adds, it never changes what is there.
- A category longer than 50 characters in a hand-edited file is cut to 50.
- A category that differs only in case from one already in use, or from one earlier in the same file, comes in
  under that spelling.

**A category never makes a bookmark unique** (Alan, 2026-12-08). Two bookmarks are the same place when
`LocationBookmark.samePlaceAs` says so: same system and station or planet, and for a surface spot the same
coordinates to within 0.001 degrees. A second bookmark of the same place is refused as a duplicate whatever its
category, when saved and when imported.

### Sources

| Shown or used | Comes from |
|---|---|
| Category column, dialog field, search text | New nullable `category` column on `location_bookmark`, added by a new commander migration (next free V2.0 number, `20001`) | <!-- terminology-ok: the database is per game commander -->
| Reading it | `LocationBookmarkDao.BookmarkMapper`, into a new `category` component of the `LocationBookmark` record |
| Saving from the dialog | `LocationBookmarkManager.update`: the name and category in one transaction |
| Set Category on ticked rows | `LocationBookmarkManager.setCategory`: one update per ticked id, all in one transaction |
| Category text box (both dialogs) | `LocationBookmarkCategoryField`, which stops typing and pastes at 50 characters |
| Export and import | `LocationBookmarkFile` `Entry`, one new field |
| Column header, field label, button, prompt, save error | New `gui*.properties` keys in all nine bundles |

**Saving.** Both saves run off the Swing thread, as a move does, and the table re-reads the list afterwards. Each save
is one transaction, so a failure changes nothing: it is logged, the user sees a message saying nothing was changed,
and the table still re-reads so it shows what is really saved (Alan, 2026-12-08, from the code review).

### Later: voice commands

Not part of this step. Planned once the UI version has been used for a while:

- "Bookmark this in exobiology" - save the current location with a category.
- "Show my exobiology bookmarks" - the HUD card lists only that category, each row keeping its list number.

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
| 2026-12-08 | Categories: one per bookmark, a plain text field, UI only for now | Alan |
| 2026-12-08 | Category column; the search box also matches the category | Alan |
| 2026-12-08 | Set Category button for the ticked, showing rows | Alan |
| 2026-12-08 | Export carries the category in format 1; import keeps it | Alan |
| 2026-12-08 | Category limit raised from 25 to 50 characters, counted as the user sees them | Alan |
| 2026-12-09 | Case does not make two categories: the spelling in use wins; inner spaces collapse to one | Krondor |
| 2026-12-08 | Dialog save and Set Category each one transaction, off the Swing thread, with an error message | Alan |

## Open questions

- **European Portuguese wording.** `bookmarks.search.placeholder` in `gui_pt.properties` reads *Buscar marcadores...*,
  but the bundle's other search boxes use *Procurar*. A Portuguese speaker should say which is right. Raised by the
  code review, 2026-12-08.
