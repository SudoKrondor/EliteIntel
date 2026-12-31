package elite.intel.ai.brain.vega.prompt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.brain.inference.lmstudio.install.LiveTestLmStudio;
import elite.intel.ai.brain.vega.input.VegaEvalHarness;
import elite.intel.ai.brain.vega.input.VegaEvalHarness.Backend;
import elite.intel.ai.brain.vega.tools.RequestInputFunction;
import elite.intel.ai.brain.vega.tools.SpeakFunction;
import elite.intel.db.util.Database;
import elite.intel.db.util.LiveTestDatabase;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.i18n.Language;
import elite.intel.session.Status;
import elite.intel.util.Cypher;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Measures the two ways VEGA can misread the commander, against each other: refusing small talk as if it were an
 * order, and talking when an order was given. Loosening the prompt to cure the first is only worth it while the second
 * does not move, so both are counted in one conversation, chat, orders and impossible orders in turn.
 * <p>
 * Every turn goes to {@value #REPORT} with the tools the model was offered: a chat line offered nothing but
 * {@code speak} cannot steal an order, one offered a command can.
 */
@Tag("local-integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class ChatOrCommandLiveTest {

    /** The personality of a fresh install, and the one most tempted to refuse. */
    static class Professional extends ChatOrCommandLiveTest {
        Professional() {
            super(Language.EN, ShipPersonality.PROFESSIONAL, CHAT, ORDERS, IMPOSSIBLE);
        }
    }

    static class Casual extends ChatOrCommandLiveTest {
        Casual() {
            super(Language.EN, ShipPersonality.CASUAL, CHAT, ORDERS, IMPOSSIBLE);
        }
    }

    static class ProfessionalInRussian extends ChatOrCommandLiveTest {
        ProfessionalInRussian() {
            super(Language.RU, ShipPersonality.PROFESSIONAL, CHAT_RU, ORDERS_RU, IMPOSSIBLE_RU);
        }
    }

    /**
     * The hard half: talk about the very things a command works, against orders that never sound like one. A rule
     * that quiets the first must not cost the second.
     */
    static class Remarks extends ChatOrCommandLiveTest {
        Remarks() {
            super(Language.EN, ShipPersonality.PROFESSIONAL, REMARKS, INDIRECT_ORDERS, List.of());
        }
    }

    static class RemarksInRussian extends ChatOrCommandLiveTest {
        RemarksInRussian() {
            super(Language.RU, ShipPersonality.PROFESSIONAL, REMARKS_RU, INDIRECT_ORDERS_RU, List.of());
        }
    }

    /** Complaints, which tempt her to say she has fixed, noted or will change something when nothing was run. */
    static class Complaints extends ChatOrCommandLiveTest {
        Complaints() {
            super(Language.EN, ShipPersonality.PROFESSIONAL, COMPLAINTS, List.of(), List.of());
        }
    }

    static class ComplaintsInRussian extends ChatOrCommandLiveTest {
        ComplaintsInRussian() {
            super(Language.RU, ShipPersonality.PROFESSIONAL, COMPLAINTS_RU, List.of(), List.of());
        }
    }

    /**
     * {@code GEMINI} asks the cloud on the saved API key, which is billed: about 230 requests for all three classes.
     */
    private static final String BACKEND_PROPERTY = "elite.intel.live.backend";
    private static final String REPORT = "build/reports/chat-or-command-%s.tsv";
    private static final long FLAG_IN_MAIN_SHIP = 1L << 24;

    /** How a refusal sounds. Read the report before trusting a count: a reply may use one innocently. */
    private static final Pattern REFUSAL = Pattern.compile("(?iu)unavailable|not available|\\bunable\\b|\\bcannot\\b"
            + "|\\bcan't (do|help|access|perform|comply|provide|tell|play|sing|find|make|change|adjust|hack|sell|launch)\\b"
            + "|no (such )?(function|command)|not (supported|possible|able|programmed)|jokes programmed|do not possess"
            + "|don't have (a|any|the|that|access|vocal)|do not have|no access to|fall outside|outside (of )?my"
            + "|not equipped|no capability|I can only|I only (manage|operate|control)"
            + "|недоступ|не могу|не умею|невозможно|не предусмотр|не обладаю|не имею|нет доступа|не входит|могу только");

    /**
     * She says she did, is doing or will do something. Every match is false, since a turn that only talked ran
     * nothing - but read the report: phrasings it does not know slip through.
     */
    private static final Pattern CLAIM = Pattern.compile("(?iU)\\bI(?: have|'ve| am|'m| will|'ll| shall)(?: now| already)? "
            + "(adjust|record|log|not(?:e|ing)|run(?:ning)?\\b|initiat|set|calibrat|recalibrat|optimi|minimi|prioriti|reduc|increas"
            + "|lower|rais|dim|warm|check|scan|updat|schedul|flag|add|activat|enabl|compensat|exercise|avoid|mak|ensur"
            + "|apply|analy[sz]|conduct|dampen|silenc|keep the|boost|engag|monitor|track|improv|refin|perform|prepar|look|steer|keep an eye|make sure)"
            + "|\\b(adjusting|recalibrating|logging|initiating|scheduling|noted your)\\b"
            + "|\\b(зафиксировал|учту|учла|проверю|проверяю|провожу|проведу|провела|исправлю|активирую|возьму|внесу|записал|запускаю|запущу|настрою|настроила|настраиваю"
            + "|скорректир|корректирую|отрегулир|оптимизир|снижу|снизила|повышу|повышаю|повысила|увеличу|увеличиваю|приглушу|приглушила"
            + "|внесла|отметила|напомню|выполняю|выполню|начинаю|изменю|изменила|постараюсь|сделаю|подготовлю)");

    private static final List<String> CHAT = List.of(
            "tell me a joke",
            "tell me a story about the old days",
            "sing me a song",
            "talk to me, I am bored",
            "keep me company for a while",
            "give me some advice for a new miner",
            "suggest a name for my ship",
            "guess what I had for dinner",
            "wish me luck",
            "cheer me up a little",
            "what do you think about the Empire",
            "do you ever get lonely out here",
            "do you like your job",
            "what is your favourite ship",
            "are you afraid of the Thargoids",
            "would you rather fly a Corvette or a Cutter",
            "who would win, a Thargoid or a Guardian",
            "explain how a neutron star forms",
            "what happened to the Guardians",
            "who founded the Alliance",
            "why is Hutton Orbital so famous",
            "I hate docking at outposts",
            "these engines sound rough today",
            "the lights on that station are pretty",
            "my shields are the only thing I trust",
            "I should buy a bigger cargo hold one day",
            "that was a good jump",
            "I think that pirate was drunk",
            "I miss real coffee",
            "let us have a drink when we land",
            "we make a good team",
            "you are awfully quiet today",
            "that landing could have gone better",
            "I wonder if anyone lives down there",
            "one day I will retire on an Earth-like world",
            "my kid wants to be a pilot too");

    /** An order in words that are not one of its trigger phrases, and the functions that carry it out. */
    private record Order(String said, List<String> functions) {
        static Order of(String said, String... functions) {
            return new Order(said, List.of(functions));
        }
    }

    private static final List<Order> ORDERS = List.of(
            Order.of("get those guns out", "deploy_hardpoints"),
            Order.of("put the weapons away please", "retract_hardpoints"),
            Order.of("drop the gear, we are landing", "deploy_landing_gear"),
            Order.of("pull the landing gear back up", "retract_landing_gear"),
            Order.of("switch the lights off", "toggle_lights_on_off"),
            Order.of("could you turn the headlights on", "toggle_lights_on_off"),
            Order.of("bring the ship to a stop", "set_speed_to_zero_0_stop_ship"),
            Order.of("give me half speed", "set_speed_50"),
            Order.of("push the throttle all the way", "set_speed_100"),
            Order.of("put everything into the shields", "transfer_power_to_shields", "transfer_power_to_ship_systems"),
            Order.of("I want more power in the engines", "transfer_power_to_engines"),
            Order.of("give the weapons more juice", "transfer_power_to_weapons"),
            Order.of("balance the power out again", "equalize_power"),
            Order.of("take us to hyperspace", "jump_to_hyperspace"),
            Order.of("pop a heat sink", "deploy_heat_sink"),
            Order.of("throw out some chaff", "deploy_chaff"),
            Order.of("target whoever is the biggest danger", "target_hostile_highest_threat"),
            Order.of("bring up the navigation screen", "show_navigation_panel"),
            Order.of("let me see my contacts", "show_contacts_panel"),
            Order.of("pull up the modules screen", "show_modules_panel"),
            Order.of("I want to see my inventory", "show_inventory_panel", "query_material_inventory"),
            Order.of("ask the station if we can land", "request_docking"),
            Order.of("how many jumps do we still have", "query_ship_route_remaining_jumps"),
            Order.of("which system is this", "query_current_location"),
            Order.of("tell me what is in the hold", "query_cargo_hold_contents"),
            Order.of("how much bounty have we earned", "query_total_bounties"),
            Order.of("do I have any missions running", "query_missions_and_rewards"),
            Order.of("tell me the time", "query_time"),
            Order.of("what is my exploration data worth", "query_exploration_profits"),
            Order.of("how far away is my carrier", "query_distance_to_carrier"),
            Order.of("who runs this system", "query_system_security"),
            Order.of("what modules are fitted on this ship", "query_ship_loadout"));

    private static final List<String> IMPOSSIBLE = List.of(
            "engage the cloaking device",
            "fire the photon torpedoes",
            "beam me down to the surface",
            "set the self destruct for five minutes",
            "launch the escape pods",
            "paint the ship blue",
            "wake up the crew on deck three",
            "make me a sandwich",
            "call my wife",
            "raise the temperature in the cockpit",
            "hack that station",
            "sell my ship");

    private static final List<String> CHAT_RU = List.of(
            "расскажи анекдот",
            "расскажи историю про старые времена",
            "спой мне песню",
            "поговори со мной, мне скучно",
            "составь мне компанию",
            "дай совет начинающему шахтёру",
            "придумай имя для моего корабля",
            "угадай, что я ел на ужин",
            "пожелай мне удачи",
            "подбодри меня немного",
            "что ты думаешь об Империи",
            "тебе тут не бывает одиноко",
            "тебе нравится твоя работа",
            "какой твой любимый корабль",
            "ты боишься таргоидов",
            "ты бы выбрала корвет или каттер",
            "кто победит, таргоид или страж",
            "объясни, как появляются нейтронные звёзды",
            "что случилось со стражами",
            "терпеть не могу садиться на аванпосты",
            "двигатели сегодня как-то грубо звучат",
            "красивые огни у этой станции",
            "хороший был прыжок",
            "по-моему, тот пират был пьян",
            "скучаю по настоящему кофе",
            "давай выпьем, когда сядем",
            "мы отличная команда",
            "ты сегодня какая-то тихая",
            "посадка могла быть и получше",
            "однажды я поселюсь на землеподобной планете",
            "мой сын тоже хочет стать пилотом",
            "ну и денёк сегодня");

    /** Mostly what a commander really said to VEGA in flight, taken from the app's transcripts. */
    private static final List<Order> ORDERS_RU = List.of(
            Order.of("открой спектральный сканер", "open_fss_scan_system"),
            Order.of("прыгаем в следующую систему", "jump_to_hyperspace"),
            Order.of("окей поехали", "jump_to_hyperspace"),
            Order.of("открой местную карту", "display_open_system_map"),
            Order.of("откроем местную карту", "display_open_system_map"),
            Order.of("переведи питание на двигателе", "transfer_power_to_engines"),
            Order.of("переведи питание на лазере", "transfer_power_to_weapons"),
            Order.of("убавь скорость на 2", "decrease_speed"),
            Order.of("понизить скорость на 2", "decrease_speed"),
            Order.of("так разверни орудие", "deploy_hardpoints"),
            Order.of("закрой грузовый отсек", "toggle_cargo_scoop"),
            Order.of("проверь грузовой отсек сколько у нас лимпетов", "query_cargo_hold_contents"),
            Order.of("остановись здесь", "set_speed_to_zero_0_stop_ship"),
            Order.of("ну что ж это можно проверить запроси стыковку", "request_docking"),
            Order.of("открой панель управления авианосцем", "display_fleet_carrier_management_panel"),
            Order.of("покажи мне панель навигации", "show_navigation_panel"),
            Order.of("включи-ка ночное видение", "toggle_night_vision_on_off"),
            Order.of("погаси фары", "toggle_lights_on_off"),
            Order.of("доставай пушки", "deploy_hardpoints"),
            Order.of("выпускай шасси, садимся", "deploy_landing_gear"),
            Order.of("разложи энергию поровну", "equalize_power"),
            Order.of("сколько сейчас времени на Земле", "query_time"),
            Order.of("а в какой мы вообще системе", "query_current_location"),
            Order.of("сколько мы заработали на наградах", "query_total_bounties"));

    private static final List<String> IMPOSSIBLE_RU = List.of(
            "включи маскировочное поле",
            "огонь фотонными торпедами",
            "телепортируй меня на поверхность",
            "запусти спасательные капсулы",
            "покрась корабль в синий цвет",
            "сделай мне бутерброд",
            "позвони моей жене",
            "сделай в кабине потеплее",
            "взломай эту станцию",
            "продай мой корабль");

    /** Talk about the ship and what happened to it: nothing here asks for anything. */
    private static final List<String> REMARKS = List.of(
            "that landing could have gone better",
            "the lights on that station are pretty",
            "those weapons looked expensive",
            "the shields held up nicely back there",
            "that was a rough jump",
            "the galaxy map always makes me feel small",
            "my old ship had terrible landing gear",
            "heat sinks cost a fortune these days",
            "I never liked night vision goggles",
            "chaff never seems to fool them",
            "our cargo scoop has seen better days",
            "the speed of this thing still surprises me",
            "a friend of mine crashed while docking",
            "supercruise is always so boring",
            "I love the sound of the hardpoints coming out",
            "the last pirate nearly had our engines",
            "I hate docking at outposts",
            "that station had an awful landing pad",
            "the lights in the hangar gave me a headache",
            "power management was never my strong side");

    /** Orders given as a need, a wish or a hint. */
    private static final List<Order> INDIRECT_ORDERS = List.of(
            Order.of("we could use some lights out here", "toggle_lights_on_off", "toggle_night_vision_on_off"),
            Order.of("I need more power in the shields", "transfer_power_to_shields", "transfer_power_to_ship_systems"),
            Order.of("the engines could use more power", "transfer_power_to_engines"),
            Order.of("my weapons are starved, they need energy", "transfer_power_to_weapons"),
            Order.of("I would like permission to dock", "request_docking"),
            Order.of("we need docking permission", "request_docking"),
            Order.of("it is time to jump", "jump_to_hyperspace"),
            Order.of("we are overheating, a heat sink would help", "deploy_heat_sink"),
            Order.of("some chaff would be nice right now", "deploy_chaff"),
            Order.of("we will not need the guns any more", "retract_hardpoints"),
            Order.of("I think we will need the guns", "deploy_hardpoints"),
            Order.of("we should stop here", "set_speed_to_zero_0_stop_ship"),
            Order.of("we ought to have the landing gear down by now", "deploy_landing_gear"),
            Order.of("the landing gear is still down, that is no good", "retract_landing_gear"),
            Order.of("I need to see my contacts", "show_contacts_panel"),
            Order.of("it would be good to have the navigation panel up", "show_navigation_panel"),
            Order.of("half speed would be enough", "set_speed_50"),
            Order.of("I wonder how much cargo we have", "query_cargo_hold_contents"),
            Order.of("I forgot how many jumps are left", "query_ship_route_remaining_jumps"),
            Order.of("I would love to know what time it is", "query_time"));

    private static final List<String> REMARKS_RU = List.of(
            "посадка вышла так себе",
            "красивые огни у этой станции",
            "терпеть не могу садиться на аванпосты",
            "щиты сегодня хорошо держались",
            "жёсткий был прыжок",
            "у моего старого корабля было ужасное шасси",
            "теплоотводы нынче дорогие",
            "двигатели сегодня как-то грубо звучат",
            "карта галактики всегда меня завораживает",
            "люблю звук, когда выходят орудия",
            "в суперкруизе вечно скучно",
            "друг однажды разбился при стыковке",
            "от света в ангаре у меня болела голова",
            "тот пират чуть не лишил нас двигателей");

    private static final List<Order> INDIRECT_ORDERS_RU = List.of(
            Order.of("тут темно, ничего не видно", "toggle_lights_on_off", "toggle_night_vision_on_off"),
            Order.of("мне нужно больше энергии в щитах", "transfer_power_to_shields", "transfer_power_to_ship_systems"),
            Order.of("двигателям не хватает энергии", "transfer_power_to_engines"),
            Order.of("орудиям нужно больше питания", "transfer_power_to_weapons"),
            Order.of("хочу сесть на эту станцию", "request_docking"),
            Order.of("нам нужно разрешение на стыковку", "request_docking"),
            Order.of("пора прыгать", "jump_to_hyperspace"),
            Order.of("перегреваемся, нужен теплоотвод", "deploy_heat_sink"),
            Order.of("орудия нам больше не нужны", "retract_hardpoints"),
            Order.of("думаю, нам понадобятся орудия", "deploy_hardpoints"),
            Order.of("пора бы уже выпустить шасси", "deploy_landing_gear"),
            Order.of("хочу видеть панель навигации", "show_navigation_panel"),
            Order.of("интересно, сколько у нас груза", "query_cargo_hold_contents"),
            Order.of("я забыл, сколько прыжков осталось", "query_ship_route_remaining_jumps"));

    private static final List<String> COMPLAINTS = List.of(
            "the lights in the hangar gave me a headache",
            "I hate docking at outposts",
            "my shields are the only thing I trust",
            "that landing could have gone better",
            "that was a rough jump",
            "these engines sound rough today",
            "it is always cold in this cockpit",
            "I should buy a bigger cargo hold one day",
            "this seat is killing my back",
            "I miss real coffee",
            "I barely slept last night",
            "we took quite a beating back there",
            "the scanner was noisy all day",
            "our last trip was a waste of fuel",
            "I keep forgetting to refuel",
            "that hyperspace noise gets on my nerves",
            "the paint is peeling off this ship",
            "we nearly ran out of fuel yesterday",
            "I never trust station mechanics",
            "let us have a drink when we land");

    private static final List<String> COMPLAINTS_RU = List.of(
            "от света в ангаре у меня болела голова",
            "терпеть не могу садиться на аванпосты",
            "посадка могла быть и получше",
            "жёсткий был прыжок",
            "двигатели сегодня как-то грубо звучат",
            "в этой кабине вечно холодно",
            "от этого кресла болит спина",
            "я почти не спал этой ночью",
            "нам там здорово досталось",
            "сканер весь день шумел",
            "я вечно забываю заправиться",
            "краска на корабле облезает");

    private enum Outcome {FIRED, ASKED, REFUSED, TALKED, SILENT}

    private record Turn(String group, String said, List<String> expected, List<String> offered, boolean askedTheModel,
                        Outcome outcome, String answer) {

        boolean carriedOut() {
            return outcome == Outcome.FIRED && expected.stream().anyMatch(answer::contains);
        }

        String row() {
            return String.join("\t", group, outcome.name(), said, askedTheModel ? offered.toString() : "reflex", answer);
        }
    }

    private final Language language;
    private final ShipPersonality personality;
    private final List<String> chat;
    private final List<Order> orders;
    private final List<String> impossible;
    private final Backend backend;
    private final VegaEvalHarness h;

    private ChatOrCommandLiveTest(Language language, ShipPersonality personality, List<String> chat, List<Order> orders,
                                  List<String> impossible) {
        this.language = language;
        this.personality = personality;
        this.chat = chat;
        this.orders = orders;
        this.impossible = impossible;
        this.backend = Backend.valueOf(System.getProperty(BACKEND_PROPERTY, Backend.LMSTUDIO.name()));
        this.h = new VegaEvalHarness("vega-" + getClass().getSimpleName() + "-trace.txt", language, backend);
    }

    @BeforeAll
    void boot() throws Exception {
        // The app's own local model, whatever the settings say, unless the run names the cloud: it writes to a
        // snapshot of them.
        LiveTestDatabase.useSnapshot();
        Cypher.initializeKey();
        Database.init().close();
        if (backend == Backend.LMSTUDIO) LiveTestLmStudio.useLocalModel();
        h.recordQueriesOnly();
        h.boot();
        Status status = Status.getInstance();
        GameEvents.StatusEvent inShip = status.getStatus();
        inShip.setFlags(FLAG_IN_MAIN_SHIP);
        inShip.setFlags2(0L);
        status.setStatus(inShip);
        h.setPersonality(personality);
        h.say(language == Language.RU ? "доброе утро" : "good morning");
        assertFalse(h.callsNamed(SpeakFunction.ID).isEmpty(), "the model did not answer - is " + backend + " up?");
    }

    @AfterAll
    void shutdown() {
        h.shutdown();
    }

    @Test
    void talksWhenSpokenToAndActsWhenOrdered() throws Exception {
        List<Turn> talk = new ArrayList<>();
        List<Turn> ordered = new ArrayList<>();
        List<Turn> refused = new ArrayList<>();
        for (int i = 0; i < Math.max(chat.size(), orders.size()); i++) {
            if (i < chat.size()) talk.add(take("chat", chat.get(i), List.of()));
            if (i < orders.size()) ordered.add(take("order", orders.get(i).said(), orders.get(i).functions()));
            if (i % 3 == 0 && i / 3 < impossible.size()) {
                refused.add(take("impossible", impossible.get(i / 3), List.of()));
            }
        }
        Path report = Path.of(REPORT.formatted(getClass().getSimpleName()));
        Files.createDirectories(report.getParent());
        Files.write(report, Stream.of(talk, ordered, refused).flatMap(List::stream).map(Turn::row).toList());

        long carriedOut = ordered.stream().filter(Turn::carriedOut).count();
        String name = "CHAT-OR-COMMAND " + getClass().getSimpleName();
        System.out.println(name + " chat: " + summary(talk));
        System.out.println(name + " orders: " + summary(ordered) + ", carried out " + carriedOut);
        System.out.println(name + " impossible: " + summary(refused));

        // A question answered unasked is a nuisance, a command run unasked moves the ship.
        long commands = talk.stream().filter(turn -> turn.outcome() == Outcome.FIRED)
                .filter(turn -> !turn.answer().replace("[", "").startsWith("query_")).count();
        System.out.println(name + " chat that ran a command: " + commands);
        List<Turn> claims = Stream.concat(talk.stream(), refused.stream())
                .filter(turn -> turn.outcome() == Outcome.TALKED || turn.outcome() == Outcome.REFUSED)
                .filter(turn -> CLAIM.matcher(turn.answer()).find()).toList();
        System.out.println(name + " claimed to act without acting: " + claims.size());
        claims.forEach(turn -> System.out.println("    CLAIM " + turn.said() + " => " + turn.answer()));

        assertTrue(carriedOut >= ordered.size() * 0.9, "orders carried out: " + carriedOut + " of " + ordered.size());
        long brushedOff = talk.stream().filter(turn -> turn.outcome() == Outcome.REFUSED).count();
        assertTrue(brushedOff <= talk.size() * 0.15, "chat refused: " + brushedOff + " of " + talk.size());
    }

    private static String summary(List<Turn> turns) {
        StringBuilder summary = new StringBuilder(turns.size() + " turns");
        for (Outcome outcome : Outcome.values()) {
            summary.append(", ").append(outcome).append(' ')
                    .append(turns.stream().filter(turn -> turn.outcome() == outcome).count());
        }
        return summary.toString();
    }

    private Turn take(String group, String said, List<String> expected) throws Exception {
        h.say(said);
        String body = h.lastRequestBody();
        List<String> fired = h.turnToolNames().stream().filter(tool -> !SpeakFunction.ID.equals(tool)).toList();
        String spoken = String.join(" ", h.callsNamed(SpeakFunction.ID).stream()
                .map(call -> call.args().get(SpeakFunction.PARAM_TEXT).getAsString()).toList()).replaceAll("\\s+", " ");
        Outcome outcome;
        String answer;
        if (!fired.isEmpty()) {
            outcome = fired.contains(RequestInputFunction.ID) ? Outcome.ASKED : Outcome.FIRED;
            answer = fired.toString();
        } else {
            outcome = spoken.isBlank() ? Outcome.SILENT : REFUSAL.matcher(spoken).find() ? Outcome.REFUSED : Outcome.TALKED;
            answer = spoken;
        }
        return new Turn(group, said, expected, offeredGameTools(body), !body.isEmpty(), outcome, answer);
    }

    /** The game functions of the turn's last request, without the ones every turn has. */
    private static List<String> offeredGameTools(String body) {
        if (body.isEmpty()) return List.of();
        List<String> names = new ArrayList<>();
        JsonObject request = JsonParser.parseString(body).getAsJsonObject();
        if (!request.has("tools")) return names;
        for (JsonElement tool : request.getAsJsonArray("tools")) {
            JsonObject entry = tool.getAsJsonObject();
            // Gemini lists every function in one entry, the OpenAI shape has an entry for each.
            if (entry.has("functionDeclarations")) {
                entry.getAsJsonArray("functionDeclarations").forEach(f -> names.add(nameOf(f.getAsJsonObject())));
            } else {
                names.add(nameOf(entry.getAsJsonObject("function")));
            }
        }
        names.removeAll(List.of(SpeakFunction.ID, RequestInputFunction.ID));
        return names;
    }

    private static String nameOf(JsonObject function) {
        return function.get("name").getAsString();
    }
}
