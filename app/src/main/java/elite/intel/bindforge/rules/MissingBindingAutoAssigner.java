package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.BindingsWriter;
import elite.intel.bindforge.io.KeyBindingsParser.ReadOnlyBindingSlot;
import elite.intel.bindforge.io.KeyBindingsParser.ReadOnlyBindingSlots;
import elite.intel.bindforge.model.BindingModifier;
import elite.intel.bindforge.model.BindingSlotType;
import elite.intel.bindforge.model.GameKeyboardLayout;

import java.util.*;

/**
 * Plans safe keyboard assignments for controls that have no keyboard binding.
 * <p>
 * This class is pure and file-free: it works from the parsed read-only slot map
 * and produces a list of intended changes plus a list of skips with reasons. The
 * caller turns them into edits not applied (via {@link BindingsWriter}), and APPLY
 * writes them like every other edit.
 * <p>
 * Three invariants drive the design:
 * <ul>
 *   <li><b>Add, never replace.</b> An edit is only ever produced for an empty
 *       ({@code {NoDevice}}) slot. An assignment the commander made in the game -
 *       keyboard, HOTAS, joystick, mouse or gamepad - is never overwritten, in any
 *       code path, for any control, however badly EliteIntel wants a key for it.</li>
 *   <li><b>Never collide.</b> A chord (key + optional modifier) is used at most
 *       once: not if it already appears anywhere in the file, and not twice within
 *       one batch.</li>
 *   <li><b>Never bind a modifier on its own.</b> Every assignment is a main key,
 *       optionally with modifiers - never {@code Left Alt} by itself.</li>
 *   <li><b>Never hold a modifier that fires something else.</b> A modifier the commander has
 *       bound on its own to a control live alongside the target (UI Focus on {@code Left Shift})
 *       is never handed out with it - see {@link BindingConflictScanner}'s modifier shadow.</li>
 *   <li><b>Never touch the game menu.</b> Elite's {@code Pause} control is left unbound, and whatever
 *       key a commander has put on it is taken out of the pool entirely - see {@link ReservedKeyChords}.</li>
 *   <li><b>Never arm a control that throws the cargo away.</b> See {@link #LEFT_TO_THE_COMMANDER}.</li>
 * </ul>
 * <p>
 * Elite Dangerous gives each control exactly two slots, so a control with a device
 * in both of them cannot gain a keyboard binding without giving one up. That trade
 * is the commander's to make, never this application's: such a control is reported
 * as {@link SkipReason#BOTH_SLOTS_OCCUPIED} and left exactly as the game wrote it.
 */
public class MissingBindingAutoAssigner {

    public enum SkipReason {
        /**
         * Both Primary and Secondary already hold an assignment, so there is no empty
         * slot to fill and nothing here may be taken away. The commander has to free a
         * slot in the game (or bind the key by hand) for this control to gain one.
         */
        BOTH_SLOTS_OCCUPIED,
        /**
         * No empty, safely-editable slot exists for this action.
         */
        NO_EDITABLE_SLOT,
        /**
         * The safe key pool was exhausted before this action could be assigned.
         */
        NO_FREE_KEY,
        /**
         * The game-menu control ({@code Pause}), which is left unbound on purpose - see
         * {@link ReservedKeyChords}. {@code Esc} already opens that menu, and a key put here stops
         * being usable for anything else, so this is the one unbound control we do not fill.
         */
        GAME_MENU_LEFT_UNBOUND,
        /**
         * A control listed in {@link #LEFT_TO_THE_COMMANDER}: destructive enough that it is only
         * ever bound deliberately, by hand.
         */
        LEFT_UNBOUND_ON_PURPOSE
    }

    /**
     * Controls this application will not hand a key to, however unbound they are.
     * <p>
     * Ejecting the cargo cannot be undone and cannot be done by halves: the hold empties into space,
     * and on a full trade run that is the whole run. EliteIntel drives none of these - no built-in
     * command presses them ({@code Bindings.GameCommand#isDrivenByApp} is false for both) - so a key
     * assigned here buys the commander nothing and leaves an irreversible control sitting on a chord
     * they never chose and will not remember. A commander who wants one binds it themselves, which is
     * the point at which they have decided they want it.
     * <p>
     * Distinct from {@link SkipReason#GAME_MENU_LEFT_UNBOUND}, which is about a key being spent for
     * nothing; this is about what the control does when it is pressed.
     */
    static final Set<String> LEFT_TO_THE_COMMANDER = Set.of("EjectAllCargo", "EjectAllCargo_Buggy");

    public record PlannedEdit(String bindingId, BindingSlotType slotType, String key, BindingModifier modifier) {
    }

    public record SkippedBinding(String bindingId, SkipReason reason) {
    }

    public record Plan(List<PlannedEdit> edits, List<SkippedBinding> skipped) {
        public Plan {
            edits = List.copyOf(edits);
            skipped = List.copyOf(skipped);
        }
    }

    /**
     * Plans assignments for the unbound controls VEGA needs - {@code required} - and nothing else, in stable
     * (case-insensitive bindingId) order.
     * <p>
     * WHY only those: this used to fill every unbound control in the file. A binds file made for a HOTAS or a
     * gamepad has no keyboard bindings at all, so a commander's file came back with two hundred-odd chords on
     * emotes, vanity cameras and Galnet audio that nothing presses and nobody chose - and they later asked who
     * bound them. A control VEGA does not press gains nothing from a key. The commander can still fill any
     * single control from its row ({@link #planOne}), which is a choice they make one control at a time.
     *
     * @param required the controls VEGA presses: the built-in ones and those the commander's custom commands use
     * @param layout   the layout the file names its keys by; it decides the key pool (see {@link SafeKeyboardKeys})
     */
    public Plan planAll(Map<String, ReadOnlyBindingSlots> slots, Set<String> required, GameKeyboardLayout layout) {
        return planAll(slots, required, Set.of(), layout);
    }

    /**
     * {@link #planAll(Map, Set, GameKeyboardLayout)}, and also a free chord in the empty slot of each of {@code blocked}
     * - a control VEGA presses whose chord is in a blocking conflict - so VEGA has a clean slot to press
     * ({@link BindingConflictScanner#pressedBindings}). The blocked chord stays where it is: no existing binding is
     * changed. A blocked control with no empty slot is skipped, as an unbound one is.
     *
     * @param blocked controls to give a second, clean chord - {@link BindingConflictScanner#blockedRequired}
     */
    public Plan planAll(Map<String, ReadOnlyBindingSlots> slots, Set<String> required, Set<String> blocked,
                        GameKeyboardLayout layout) {
        List<SafeKeyboardKeys.Chord> pool = SafeKeyboardKeys.orderedChords(layout);
        Set<SafeKeyboardKeys.Chord> occupied = new HashSet<>(occupiedChords(slots));
        Set<String> gameMenuKeys = ReservedKeyChords.gameMenuKeysFromSlots(slots);
        Map<String, Set<String>> bareModifierOwners = bareModifierOwners(slots);
        List<PlannedEdit> edits = new ArrayList<>();
        List<SkippedBinding> skipped = new ArrayList<>();
        List<String> targets = new ArrayList<>(unboundTargets(slots, required));
        blocked.stream().filter(slots::containsKey).filter(id -> !targets.contains(id)).forEach(targets::add);
        targets.sort(String.CASE_INSENSITIVE_ORDER);
        for (String bindingId : targets) {
            assignOne(bindingId, slots.get(bindingId), pool, occupied, gameMenuKeys, bareModifierOwners, edits, skipped);
        }
        return new Plan(edits, skipped);
    }

    /**
     * True when this control already has a usable keyboard binding in either
     * slot. This is the single definition of "bound" shared with the UI, so the
     * Missing tab and {@link #planAll} always agree on what counts as missing.
     */
    public boolean isKeyboardBound(ReadOnlyBindingSlots binding) {
        return isKeyboardUsable(binding.primary()) || isKeyboardUsable(binding.secondary());
    }

    /**
     * Whether an assignment here could ever go in: not a control left unbound on purpose, and with a slot free to take a
     * key. So a row can leave out a button that would only refuse. Whether a free key remains is not asked, because that
     * changes as the file does and the commander is told when it runs out.
     */
    public boolean canAssign(String bindingId, ReadOnlyBindingSlots binding) {
        return !ReservedKeyChords.GAME_MENU_ACTION.equals(bindingId)
                && !LEFT_TO_THE_COMMANDER.contains(bindingId)
                && chooseWritableSlot(binding) != null;
    }

    /**
     * Plans an assignment for a single binding (the per-row "auto fix" action).
     * Returns an empty plan if the binding is unknown or already keyboard-bound.
     */
    public Plan planOne(String bindingId, Map<String, ReadOnlyBindingSlots> slots, GameKeyboardLayout layout) {
        List<PlannedEdit> edits = new ArrayList<>();
        List<SkippedBinding> skipped = new ArrayList<>();
        ReadOnlyBindingSlots binding = slots.get(bindingId);
        if (binding == null || isKeyboardBound(binding)) {
            return new Plan(edits, skipped);
        }
        Set<SafeKeyboardKeys.Chord> occupied = new HashSet<>(occupiedChords(slots));
        assignOne(bindingId, binding, SafeKeyboardKeys.orderedChords(layout), occupied, ReservedKeyChords.gameMenuKeysFromSlots(slots),
                bareModifierOwners(slots), edits, skipped);
        return new Plan(edits, skipped);
    }

    private void assignOne(
            String bindingId,
            ReadOnlyBindingSlots binding,
            List<SafeKeyboardKeys.Chord> pool,
            Set<SafeKeyboardKeys.Chord> occupied,
            Set<String> gameMenuKeys,
            Map<String, Set<String>> bareModifierOwners,
            List<PlannedEdit> edits,
            List<SkippedBinding> skipped
    ) {
        // The game menu is the one control we deliberately leave unbound: Esc opens it anyway, and a key
        // sitting on it is spent - Elite fires the menu on that key however it is modified. Reported as a
        // skip rather than passed over silently, so the commander who runs auto-fix and still sees it in
        // the Missing list is told why. See ReservedKeyChords.
        if (ReservedKeyChords.GAME_MENU_ACTION.equals(bindingId)) {
            skipped.add(new SkippedBinding(bindingId, SkipReason.GAME_MENU_LEFT_UNBOUND));
            return;
        }
        // Reported as a skip for the same reason: the commander who runs auto-fix and still sees it in
        // the Missing list is told why, rather than left thinking auto-fix missed one.
        if (LEFT_TO_THE_COMMANDER.contains(bindingId)) {
            skipped.add(new SkippedBinding(bindingId, SkipReason.LEFT_UNBOUND_ON_PURPOSE));
            return;
        }
        BindingSlotType slotType = chooseWritableSlot(binding);
        if (slotType == null) {
            skipped.add(new SkippedBinding(bindingId, slotSkipReason(binding)));
            return;
        }
        SafeKeyboardKeys.Chord chord = firstFreeChord(pool, occupied, gameMenuKeys,
                shadowedModifiers(bindingId, bareModifierOwners));
        if (chord == null) {
            skipped.add(new SkippedBinding(bindingId, SkipReason.NO_FREE_KEY));
            return;
        }
        occupied.add(chord);
        edits.add(new PlannedEdit(bindingId, slotType, chord.key(), chord.modifier()));
    }

    private List<String> unboundTargets(Map<String, ReadOnlyBindingSlots> slots, Set<String> required) {
        List<String> targets = new ArrayList<>();
        for (Map.Entry<String, ReadOnlyBindingSlots> entry : slots.entrySet()) {
            if (required.contains(entry.getKey()) && !isKeyboardBound(entry.getValue())) {
                targets.add(entry.getKey());
            }
        }
        targets.sort(String.CASE_INSENSITIVE_ORDER);
        return targets;
    }

    private boolean isKeyboardUsable(ReadOnlyBindingSlot slot) {
        return slot != null && slot.keyboardUsable();
    }

    /**
     * Prefer the empty Primary slot; fall back to an empty Secondary.
     */
    private BindingSlotType chooseWritableSlot(ReadOnlyBindingSlots binding) {
        if (isWritableEmpty(binding.primary())) {
            return BindingSlotType.PRIMARY;
        }
        if (isWritableEmpty(binding.secondary())) {
            return BindingSlotType.SECONDARY;
        }
        return null;
    }

    private SkipReason slotSkipReason(ReadOnlyBindingSlots binding) {
        boolean primaryOccupied = isNonEmptyOccupied(binding.primary());
        boolean secondaryOccupied = isNonEmptyOccupied(binding.secondary());
        return primaryOccupied && secondaryOccupied
                ? SkipReason.BOTH_SLOTS_OCCUPIED
                : SkipReason.NO_EDITABLE_SLOT;
    }

    /**
     * A slot we can safely write to: present, and the canonical Elite empty slot.
     */
    private boolean isWritableEmpty(ReadOnlyBindingSlot slot) {
        return slot != null
                && "{NoDevice}".equals(slot.device())
                && (slot.key() == null || slot.key().isBlank());
    }

    private boolean isNonEmptyOccupied(ReadOnlyBindingSlot slot) {
        return slot != null && !isWritableEmpty(slot);
    }

    private SafeKeyboardKeys.Chord firstFreeChord(List<SafeKeyboardKeys.Chord> pool, Set<SafeKeyboardKeys.Chord> occupied,
                                                  Set<String> gameMenuKeys, Set<String> shadowedModifiers) {
        for (SafeKeyboardKeys.Chord chord : pool) {
            if (!occupied.contains(chord) && isAssignable(chord, gameMenuKeys)
                    && (chord.modifier() == null || !shadowedModifiers.contains(chord.modifier().key()))) {
                return chord;
            }
        }
        return null;
    }

    /**
     * The modifier keys {@code bindingId} must not be given, because each is bound on its own to a
     * control that is live alongside it - pressing the chord would fire that control first.
     * <p>
     * Judged per target with the same context rule the conflict scan uses
     * ({@link BindingConflictRules#isSafeShadow}), so on-foot Sprint on {@code Left Shift} does not
     * take Shift away from a ship control. A context-blind version of a guard like this once emptied
     * the pool on real files; this one only ever removes a modifier the scan would report.
     */
    private Set<String> shadowedModifiers(String bindingId, Map<String, Set<String>> bareModifierOwners) {
        Set<String> shadowed = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : bareModifierOwners.entrySet()) {
            for (String owner : entry.getValue()) {
                if (!owner.equals(bindingId) && !BindingConflictRules.isSafeShadow(bindingId, owner)) {
                    shadowed.add(entry.getKey());
                    break;
                }
            }
        }
        return shadowed;
    }

    /**
     * Modifier key → the actions bound to that key on its own (keyboard, no modifiers), from either slot.
     */
    private Map<String, Set<String>> bareModifierOwners(Map<String, ReadOnlyBindingSlots> slots) {
        Map<String, Set<String>> owners = new HashMap<>();
        for (Map.Entry<String, ReadOnlyBindingSlots> entry : slots.entrySet()) {
            addIfBareModifier(entry.getKey(), entry.getValue().primary(), owners);
            addIfBareModifier(entry.getKey(), entry.getValue().secondary(), owners);
        }
        return owners;
    }

    private void addIfBareModifier(String action, ReadOnlyBindingSlot slot, Map<String, Set<String>> owners) {
        if (slot == null || !"Keyboard".equals(slot.device()) || slot.key() == null
                || !isModifierKey(slot.key()) || !slot.bindingModifiers().isEmpty()) {
            return;
        }
        owners.computeIfAbsent(slot.key(), k -> new TreeSet<>()).add(action);
    }

    /**
     * The shape rules for an auto-assigned chord, enforced here as well as in the pool so a
     * later widening of {@link SafeKeyboardKeys} cannot quietly break them: a real main key,
     * never a modifier on its own, never a blank modifier, and never the numpad (a commander
     * may not have one - they bind those by hand).
     * <p>
     * The game-menu key is filtered here rather than in the pool because it comes from the file, not
     * from a constant. Note it is the whole key that goes: the {@code occupied} set only holds the one
     * chord the game menu literally occupies, which would still leave Alt+P and Shift+P free to hand
     * out on a file whose {@code Pause} is on {@code Key_P} - and Elite opens the menu on all three.
     */
    private boolean isAssignable(SafeKeyboardKeys.Chord chord, Set<String> gameMenuKeys) {
        String key = chord.key();
        if (key == null || key.isBlank() || isModifierKey(key) || isNumpadKey(key) || gameMenuKeys.contains(key)) {
            return false;
        }
        return chord.modifier() == null || chord.modifier().isSupportedKeyboardModifier();
    }

    private boolean isModifierKey(String key) {
        return BindingModifier.isSupportedKeyboardModifier("Keyboard", key);
    }

    private boolean isNumpadKey(String key) {
        return key.startsWith("Key_Numpad");
    }

    /**
     * Collects every keyboard chord already present in the file. Only keyboard
     * assignments can collide with a keyboard chord; controller bindings are
     * irrelevant here. A chord is key + its single supported modifier (or none).
     */
    private Set<SafeKeyboardKeys.Chord> occupiedChords(Map<String, ReadOnlyBindingSlots> slots) {
        Set<SafeKeyboardKeys.Chord> occupied = new HashSet<>();
        for (ReadOnlyBindingSlots binding : slots.values()) {
            addChordIfKeyboard(binding.primary(), occupied);
            addChordIfKeyboard(binding.secondary(), occupied);
        }
        return occupied;
    }

    private void addChordIfKeyboard(ReadOnlyBindingSlot slot, Set<SafeKeyboardKeys.Chord> occupied) {
        if (slot == null || !"Keyboard".equals(slot.device())) {
            return;
        }
        String key = slot.key();
        if (key == null || key.isBlank() || "Key_".equals(key)) {
            return;
        }
        occupied.add(new SafeKeyboardKeys.Chord(key, singleSupportedModifier(slot)));
    }

    private BindingModifier singleSupportedModifier(ReadOnlyBindingSlot slot) {
        List<BindingModifier> modifiers = slot.bindingModifiers();
        if (modifiers.size() == 1 && modifiers.get(0).isSupportedKeyboardModifier()) {
            return modifiers.get(0);
        }
        return null;
    }
}
