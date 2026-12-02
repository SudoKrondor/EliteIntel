// Model, protocol parsing and typewriter for the HUD overlay.
// Platform-agnostic; see hud.h.

#include "hud.h"

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/time.h>

Model model = {
    .alpha = 0.25, .scale = 1.0, .width = 760,
    .place_start = {.kind = HUD_PLACE_NONE, .section = HUD_SEC_FREE, .x = HUD_POS_UNSET, .y = HUD_POS_UNSET},
    .place_move = {.kind = HUD_PLACE_NONE, .section = HUD_SEC_FREE, .x = HUD_POS_UNSET, .y = HUD_POS_UNSET},
    // Below centre: the placement the VR overlay had before it was settable, so
    // a commander who never opens the setting sees no change.
    .vr_position = HUD_VR_BOTTOM,
    // On by default because this branch exists to look at it.
    //
    // Settled by looking at it in the cockpit rather than derived: 340px read as
    // too small against the flat card it replaced, 0.08 barely read as a lean at
    // all, and 0.12 measured off a screenshot at -0.119 was still called slightly
    // shallow. 0.15 is that last nudge.
    //
    // It costs something real, and the cost grows with the angle: 0.15 over 620px
    // drops a row's far end by 93px against a 25px row pitch, so a label and its
    // right-aligned value sit nearly four rows apart at full lean. That is the
    // trade the angle buys, and it is why hud_render's rows would have to stop
    // being label-left / value-right before the lean can usefully go further.
    .tilt = 0.15,
    .tilt_width = 620,
    // Indexed by ColorRole, so the order here is the order of that enum.
    .palette = {
        [HUD_COL_PRIMARY]  = HUD_RGB(HUD_COL_DEFAULT_PRIMARY),
        [HUD_COL_SUCCESS]  = HUD_RGB(HUD_COL_DEFAULT_SUCCESS),
        [HUD_COL_WARNING]  = HUD_RGB(HUD_COL_DEFAULT_WARNING),
        [HUD_COL_DANGER]   = HUD_RGB(HUD_COL_DEFAULT_DANGER),
        [HUD_COL_DISABLED] = HUD_RGB(HUD_COL_DEFAULT_DISABLED),
        [HUD_COL_USER]     = HUD_RGB(HUD_COL_DEFAULT_USER),
        [HUD_COL_AI]       = HUD_RGB(HUD_COL_DEFAULT_AI),
        [HUD_COL_RADIO]    = HUD_RGB(HUD_COL_DEFAULT_RADIO),
    },
};

/// Wire names for VrPosition, in enum order. The protocol carries the name
/// rather than the number so a line stays readable in a log and an older binary
/// meeting a newer name falls back instead of landing somewhere arbitrary.
static const char *const VR_POSITION_NAMES[] = {
    "top", "top_right", "right", "bottom_right",
    "bottom", "bottom_left", "left", "top_left",
};

/// Wire names for the palette roles, in ColorRole order. The CFG key is this
/// name with a `col_` prefix, e.g. `col_radio=B78CD9`. Names rather than indices
/// for the same reason as the positions above: the line stays readable in a log,
/// and a role this binary does not know is ignored instead of landing on
/// whichever slot happened to sit at that number.
static const char *const HUD_COLOR_NAMES[HUD_COL_COUNT] = {
    "primary", "success", "warning", "danger",
    "disabled", "user", "ai", "radio",
};

// -- helpers -----------------------------------------------------------------





static State parse_state(const char *s) {
    if (!s) return ST_NORMAL;
    if (!strcmp(s, "good"))     return ST_GOOD;
    if (!strcmp(s, "warn"))     return ST_WARN;
    if (!strcmp(s, "critical")) return ST_CRITICAL;
    if (!strcmp(s, "blue"))     return ST_BLUE;
    if (!strcmp(s, "white"))    return ST_WHITE;
    return ST_NORMAL;
}

/// Reads a comma-separated list of states into a row's track, keeping the
/// first MAX_TRACK. A stop this binary cannot name reads as normal, the same
/// fallback a row's own state gets, so it still holds its place on the line.
static void parse_track(char *s, Row *r) {
    r->track_count = 0;
    if (!s || !*s) return;
    while (r->track_count < MAX_TRACK) {
        char *comma = strchr(s, ',');
        if (comma) *comma = '\0';
        r->track[r->track_count++] = parse_state(s);
        if (!comma) break;
        s = comma + 1;
    }
}

/// Advances a byte index past one whole UTF-8 character. Advancing by bytes
/// would split multi-byte glyphs and render replacement characters mid-word,
/// which matters for every non-English locale the app ships.
static int next_utf8(const char *s, int i) {
    if (!s[i]) return i;
    i++;
    while ((s[i] & 0xC0) == 0x80) i++;
    return i;
}

// -- protocol ----------------------------------------------------------------

/// Splits a tab-separated line in place. Returns the field count.
static int split_tabs(char *line, char *fields[], int max) {
    int n = 0;
    char *p = line;
    while (n < max) {
        fields[n++] = p;
        char *tab = strchr(p, '\t');
        if (!tab) break;
        *tab = '\0';
        p = tab + 1;
    }
    return n;
}

/// Maps the wire code onto a speaker, treating anything unknown as the AI.
///
/// A newer app may send a code this binary has never heard of. Falling back to
/// the AI keeps such a line readable in the colour the overlay has always used
/// for "not the commander", rather than dropping it or drawing it as the
/// commander's own words.
static Speaker parse_speaker(int code) {
    switch (code) {
        case SPK_COMMANDER: return SPK_COMMANDER;
        case SPK_RADIO:     return SPK_RADIO;
        default:            return SPK_AI;
    }
}

static void push_line(const char *speaker, const char *text, Speaker kind) {
    if (model.line_count == MAX_LINES) {
        memmove(&model.lines[0], &model.lines[1], sizeof(Line) * (MAX_LINES - 1));
        model.line_count--;
    }
    Line *l = &model.lines[model.line_count++];
    snprintf(l->speaker, sizeof(l->speaker), "%s", speaker);
    snprintf(l->text, sizeof(l->text), "%s", text);
    l->kind = kind;
    l->visible_bytes = 0;
    // Any still-typing earlier line is completed, so a fast exchange never
    // strands a half-written line above the new one.
    for (int i = 0; i < model.line_count - 1; i++) {
        model.lines[i].visible_bytes = (int) strlen(model.lines[i].text);
    }
}

/// Maps a wire name onto a placement, keeping the current one when the name is
/// not recognised: a newer app naming a position this binary has never heard of
/// leaves the HUD where it is, rather than moving it somewhere unintended.
static VrPosition parse_vr_position(const char *value, VrPosition current) {
    int count = (int) (sizeof(VR_POSITION_NAMES) / sizeof(VR_POSITION_NAMES[0]));
    for (int i = 0; i < count; i++) {
        if (!strcmp(value, VR_POSITION_NAMES[i])) return (VrPosition) i;
    }
    return current;
}

/// Applies `col_<role>=RRGGBB`, quietly ignoring anything it cannot use.
///
/// A role this binary has never heard of, or six characters that are not hex,
/// leaves the palette alone rather than drawing the card in whatever a partial
/// parse produced - an unreadable HUD is worse than an unchanged one, and the
/// commander cannot see this end of the pipe to know why.
static void apply_color(const char *role, const char *value) {
    unsigned int rgb;
    char tail;
    // The %c catches trailing junk: sscanf is happy to stop early, so "FF7100xx"
    // would otherwise parse as FF7100 and a truncated "FF71" as 0xFF71.
    if (strlen(value) != 6 || sscanf(value, "%6x%c", &rgb, &tail) != 1) return;

    for (int i = 0; i < HUD_COL_COUNT; i++) {
        if (strcmp(role, HUD_COLOR_NAMES[i])) continue;
        model.palette[i].r = ((rgb >> 16) & 0xFF) / 255.0;
        model.palette[i].g = ((rgb >> 8) & 0xFF) / 255.0;
        model.palette[i].b = (rgb & 0xFF) / 255.0;
        return;
    }
}

/// Turns the placement keys of one CFG line into a request. Decided once the
/// whole line is read, because the keys arrive in any order and `x`/`y` mean an
/// anchor point next to `move` or `restore` but a top-left corner on their own.
/// Both coordinates or neither: one axis of a position is not a position.
static void apply_placement(HudPlaceKind kind, HudSection section, int x, int y) {
    int has_point = x != HUD_POS_UNSET && y != HUD_POS_UNSET;
    if (kind == HUD_PLACE_NONE) {
        if (!has_point) return;
        kind = HUD_PLACE_SETTLE;
    } else if (section == HUD_SEC_FREE) {
        return;                     // an unknown section name moves nothing
    }
    HudPlaceRequest *slot = kind == HUD_PLACE_MOVE ? &model.place_move : &model.place_start;
    slot->kind = kind;
    slot->section = section;
    slot->x = has_point ? x : HUD_POS_UNSET;
    slot->y = has_point ? y : HUD_POS_UNSET;
}

static void apply_cfg(char *fields[], int n) {
    HudPlaceKind place_kind = HUD_PLACE_NONE;
    HudSection place_section = HUD_SEC_FREE;
    int place_x = HUD_POS_UNSET, place_y = HUD_POS_UNSET;
    for (int i = 1; i < n; i++) {
        char *eq = strchr(fields[i], '=');
        if (!eq) continue;
        *eq = '\0';
        const char *k = fields[i], *v = eq + 1;
        if      (!strcmp(k, "alpha")) model.alpha = atof(v);
        else if (!strcmp(k, "scale")) model.scale = atof(v);
        else if (!strcmp(k, "width")) model.width = atoi(v);
        else if (!strcmp(k, "x"))     place_x = atoi(v);
        else if (!strcmp(k, "y"))     place_y = atoi(v);
        else if (!strcmp(k, "move"))    { place_kind = HUD_PLACE_MOVE;    place_section = hud_section_parse(v); }
        else if (!strcmp(k, "restore")) { place_kind = HUD_PLACE_RESTORE; place_section = hud_section_parse(v); }
        else if (!strcmp(k, "vrpos")) model.vr_position = parse_vr_position(v, model.vr_position);
        // Settable so an angle can be tried without a rebuild, which is the whole
        // job while this is still an experiment. tilt=0 restores the flat card.
        else if (!strcmp(k, "tilt"))      model.tilt = atof(v);
        else if (!strcmp(k, "tiltwidth")) model.tilt_width = atoi(v);
        else if (!strncmp(k, "col_", 4))  apply_color(k + 4, v);
        else if (!strcmp(k, "hidden"))    model.hidden = atoi(v) != 0;
    }
    apply_placement(place_kind, place_section, place_x, place_y);
}

/// Returns 1 when the command changed what is on screen.
int hud_handle_command(char *line, int *quit) {
    char *f[16];
    int n = split_tabs(line, f, 16);
    if (n == 0) return 0;

    if (!strcmp(f[0], "V")) {
        if (n < 2 || atoi(f[1]) != PROTOCOL_VERSION) {
            fprintf(stderr, "overlay: unsupported protocol version %s (need %d)\n",
                    n > 1 ? f[1] : "?", PROTOCOL_VERSION);
            exit(3);
        }
        return 0;
    }
    if (!strcmp(f[0], "QUIT")) { *quit = 1; return 0; }
    if (!strcmp(f[0], "CFG"))  { apply_cfg(f, n); return 1; }

    if (!strcmp(f[0], "OBJ")) {
        memset(&model.staging, 0, sizeof(model.staging));
        snprintf(model.staging.title, sizeof(model.staging.title), "%s", n > 1 ? f[1] : "");
        snprintf(model.staging.subtitle, sizeof(model.staging.subtitle), "%s", n > 2 ? f[2] : "");
        model.staging.present = 1;
        return 0;
    }
    if (!strcmp(f[0], "ROW") && model.staging.row_count < MAX_ROWS) {
        Row *r = &model.staging.rows[model.staging.row_count++];
        memset(r, 0, sizeof(*r));
        snprintf(r->label, sizeof(r->label), "%s", n > 1 ? f[1] : "");
        snprintf(r->value, sizeof(r->value), "%s", n > 2 ? f[2] : "");
        r->state = parse_state(n > 3 ? f[3] : NULL);
        parse_track(n > 4 ? f[4] : NULL, r);
        return 0;
    }
    if (!strcmp(f[0], "BAR") && model.staging.row_count < MAX_ROWS) {
        Row *r = &model.staging.rows[model.staging.row_count++];
        memset(r, 0, sizeof(*r));
        snprintf(r->label, sizeof(r->label), "%s", n > 1 ? f[1] : "");
        r->current = n > 2 ? atoi(f[2]) : 0;
        r->max     = n > 3 ? atoi(f[3]) : 0;
        r->state   = parse_state(n > 4 ? f[4] : NULL);
        return 0;
    }
    if (!strcmp(f[0], "END")) {
        // Commit atomically: the card never renders half-built.
        model.obj = model.staging;
        return 1;
    }
    if (!strcmp(f[0], "CLR")) {
        memset(&model.obj, 0, sizeof(model.obj));
        return 1;
    }
    if (!strcmp(f[0], "SAY")) {
        push_line(n > 1 ? f[1] : "", n > 3 ? f[3] : "",
                  parse_speaker(n > 2 ? atoi(f[2]) : SPK_COMMANDER));
        return 1;
    }
    return 0;  // unknown verb: ignored on purpose, see PROTOCOL.md
}


/// Reports where the card is pinned, the one piece of state the overlay owns and
/// the app cannot derive: the commander drags the card with the mouse, and only
/// the overlay knows the monitor a section is measured against. Flushed
/// immediately because the app reads by line.
void hud_report_placement(const HudPlacement *p) {
    const char *name = hud_section_name(p->anchor);
    if (!name) return;
    printf("PLACE\t%s\t%d\t%d\n", name, p->ax, p->ay);
    fflush(stdout);
}

int hud_place_pending(void) {
    return model.place_start.kind != HUD_PLACE_NONE || model.place_move.kind != HUD_PLACE_NONE;
}

void hud_report_mode(const char *mode, const char *detail) {
    if (detail) printf("MODE\t%s\t%s\n", mode, detail);
    else        printf("MODE\t%s\n", mode);
    fflush(stdout);
}

/// Splits raw stdin bytes into protocol lines. Owns the line buffer so both
/// shells get identical behaviour: the buffering rule is part of the protocol,
/// not part of a window.
///
/// An over-long line is DISCARDED, not fatal and not resynced mid-line. The X11
/// shell used to exit when the buffer filled with no newline in it, so one long
/// AI reply killed the overlay; the Win32 shell instead cleared the buffer and
/// fed the tail of that line to the parser as if it were a fresh command. Both
/// were the same missing decision. The producer bounds line length, so reaching
/// this is already a bug somewhere else - drop the line and keep drawing.
int hud_feed(const char *bytes, int len, int *quit) {
    static char buf[MAX_LINE];
    static int  used = 0;
    static int  discarding = 0;
    int dirty = 0;

    for (int i = 0; i < len; i++) {
        char c = bytes[i];
        if (c == '\n') {
            if (discarding) {
                discarding = 0;
            } else {
                buf[used] = '\0';
                if (hud_handle_command(buf, quit)) dirty = 1;
            }
            used = 0;
            continue;
        }
        if (c == '\r') continue;              // tolerate CRLF from a Windows producer
        if (discarding) continue;
        if (used == MAX_LINE - 1) {
            discarding = 1;
            used = 0;
            continue;
        }
        buf[used++] = c;
    }
    return dirty;
}

/// Advances the newest line by one character. Shells call this on a timer; the
/// overlay owns the animation so it never depends on pipe timing.
int hud_tick_typewriter(void) {
    if (model.line_count == 0) return 0;
    Line *l = &model.lines[model.line_count - 1];
    int len = (int) strlen(l->text);
    if (l->visible_bytes >= len) return 0;
    l->visible_bytes = next_utf8(l->text, l->visible_bytes);
    return 1;
}
