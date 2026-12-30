package elite.intel.ai.brain.vega.prompt;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A small instruction on how to shape one spoken line, drawn at random each time.
 * <p>
 * WHY drawn here and not left to the model: it does not see what it said last time, so "say it differently" gets the
 * same sentence back from a small local model on every jump. Two of the cloud providers do not accept a temperature
 * either. A different cue is a different request.
 */
public final class WordingCue {

    static final List<String> CUES = List.of(
            "Open with the most important fact.",
            "Open with a few words of reaction in character, then give the facts.",
            "Say it as one flowing sentence.",
            "Say it as two short, clipped sentences, like a radio call.",
            "Open with a name or a figure from the data.",
            "Give the facts first and close with a few words in character.",
            "Say it casually, as an aside to someone sitting next to you.");

    private WordingCue() {
    }

    public static String next() {
        return "Wording this time: " + CUES.get(ThreadLocalRandom.current().nextInt(CUES.size()));
    }
}
