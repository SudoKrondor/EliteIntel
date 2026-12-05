package elite.intel.ui.event;

import elite.intel.ui.theme.ColorTheme;

/**
 * The commander applied a colour theme, already stored as the one in use: the main window switches to it and rebuilds
 * itself in its colours, without a restart ({@code AppView}). Published by the Color Themes tab, on the event thread.
 */
public record ColorThemeAppliedEvent(ColorTheme theme) {
}
