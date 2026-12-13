package elite.intel.ai.brain.actions.handlers.commands;

import elite.intel.crew.CrewStation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RegisterCommand {
    /**
     * Optional ordering hints for the LLM action map: ids of OTHER actions
     * (commands or queries) that this action must appear BEFORE in the
     * generated action list. Cross-registry by design (a command may need
     * to precede a query and vice versa). Empty = no ordering constraint;
     * the action falls back to the default id-sorted position. Dangling
     * references (id not present) are ignored with a WARN; cycles abort
     * map generation. Consumed by the action-map generator, NOT here.
     */
    String[] before() default {};

    /**
     * The crew station that speaks this command's outcome aboard a ship whose crew is on, by the station map in
     * docs/CREW_STATIONS.md. VEGA when the command belongs to no station, which is also what every station is on a
     * ship whose crew is off. It decides only who says the result - never whether the command is offered or picked.
     */
    CrewStation station() default CrewStation.VEGA;
}
