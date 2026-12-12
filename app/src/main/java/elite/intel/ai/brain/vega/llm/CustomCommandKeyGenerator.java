package elite.intel.ai.brain.vega.llm;

import elite.intel.ai.LlmProviderResolver;
import elite.intel.ai.brain.actions.handlers.commands.custom.ActionKeySimilarity;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandKeyDeriver;
import elite.intel.ai.brain.vega.model.llm.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Generates a custom command's English {@code actionKey} from its trigger phrases via the LLM.
 * <p>
 * The action key must be an ASCII snake_case identifier: in VEGA it becomes the LLM tool name
 * ({@code GameToolCandidates} → {@link LlmToolDefinition}), and provider
 * tool-name schemas (OpenAI, Anthropic, Gemini, ...) accept only {@code [a-zA-Z0-9_-]}. A Java-derived key
 * that preserved the commander's own script (e.g. Cyrillic {@code лететь_к_миссии}) is rejected by those
 * APIs, so a non-English commander's custom command would never call. Deriving the key in-language cannot
 * solve this; only the model can translate the intent to an English identifier. That is what this does.
 * <p>
 * It lives in {@code vega.llm} (not with the custom-command code) on purpose: it rides the surviving
 * VEGA LLM plumbing - {@link VegaLlmGatewayFactory} for provider selection and the gateway's
 * plain-text {@link LlmGateway#completePlainText} turn (no tools) for a text-in/text-out call across
 * every wired provider. Placing it here keeps a one-way dependency ({@code vega.llm} → custom-command
 * for {@link CustomCommandKeyDeriver}); the reverse edge would be a package cycle.
 * <p>
 * When no provider is wired (an unconfigured or unsupported cloud provider) the factory throws and this
 * surfaces the failure as a {@link KeyGenerationException} - the caller is expected to warn the commander,
 * not silently fall back to an in-language key that would not route.
 */
public final class CustomCommandKeyGenerator {

    private static final Logger log = LogManager.getLogger(CustomCommandKeyGenerator.class);

    /**
     * Hard cap on the round-trip; the editor is modal, so a hung request must not wedge the UI thread's worker.
     */
    private static final long TIMEOUT_MS = TimeUnit.SECONDS.toMillis(30);

    private static final String SYSTEM_PROMPT = """
            You turn a voice command's trigger phrases into a routing identifier for a game assistant.
            The phrases may be in any language. Output ONE English snake_case identifier that names the
            command's intent: lowercase ASCII letters, digits and underscores only, two to five words,
            no leading or trailing underscore. Translate non-English phrases to English first, then name
            the intent - do not transliterate the foreign words.
            Reply with ONLY the identifier: no quotes, no punctuation, no explanation, no code fences.
            Example input: выбрать специальный инструмент скафандра, выбрать инструмент
            Example output: select_suit_specific_tool""";

    private CustomCommandKeyGenerator() {
    }

    /**
     * Generates a unique English action key for {@code phrases}.
     *
     * @param phrases   the command's comma-separated trigger phrases (the colloquial meanings), any language
     * @param takenKeys action keys already used by other commands and by the built-in ones; the result is never one
     *                  of them, nor {@linkplain ActionKeySimilarity almost the same} as one
     * @return a routing-safe, unique English snake_case key
     * @throws KeyGenerationException when no cloud provider is selected, the model does not respond in
     *                                time, it returns nothing usable, or it names an intent another command
     *                                already owns
     */
    public static String generate(String phrases, Collection<String> takenKeys) throws KeyGenerationException {
        if (phrases == null || phrases.isBlank()) {
            throw new KeyGenerationException("No trigger phrases to generate a key from.");
        }

        if (LlmProviderResolver.isCloudProviderMissing()) {
            // The factory would hand back the stand-in gateway, which answers nothing; say why instead.
            throw new KeyGenerationException(
                    "No cloud AI provider is selected. Choose one on the AI Services tab, then try again.");
        }
        LlmGateway gateway = VegaLlmGatewayFactory.create();
        // The gateway owns a single-thread executor; close it once the (single, blocking) call has returned
        // so repeated generations do not leak a thread each.
        try (gateway) {
            return generate(gateway, phrases, takenKeys);
        }
    }

    /**
     * Test seam: run the generation against an injected gateway, skipping provider detection.
     */
    static String generate(LlmGateway gateway, String phrases, Collection<String> takenKeys) throws KeyGenerationException {
        if (phrases == null || phrases.isBlank()) {
            throw new KeyGenerationException("No trigger phrases to generate a key from.");
        }

        LlmRequest request = new LlmRequest(
                UUID.randomUUID().toString(),
                List.of(
                        LlmMessage.of(LlmMessageRole.SYSTEM, SYSTEM_PROMPT),
                        LlmMessage.of(LlmMessageRole.USER, phrases)),
                List.of(),
                PromptCacheProfile.KEY_GENERATION);

        String raw;
        try {
            raw = gateway.completePlainText(request).get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            throw new KeyGenerationException("The language model did not respond in time. Please try again.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new KeyGenerationException("Key generation was interrupted.");
        } catch (ExecutionException e) {
            if (e.getCause() instanceof TimeoutException) {
                throw new KeyGenerationException("The language model did not respond in time. Please try again.");
            }
            log.warn("Action-key generation failed", e);
            throw new KeyGenerationException("Key generation failed. Check your provider and connection, then try again.");
        } catch (Exception e) {
            log.warn("Action-key generation failed", e);
            throw new KeyGenerationException("Key generation failed. Check your provider and connection, then try again.");
        }

        String base = CustomCommandKeyDeriver.toBaseKey(raw);
        if (base.isBlank()) {
            // Null/blank from the plain-text turn usually means an empty or error response from the provider
            // (e.g. bad API key), not a legitimately empty answer.
            log.warn("Action-key generation produced no usable key from model output: {}", raw);
            throw new KeyGenerationException("The language model did not return a usable key. Please try again.");
        }
        // WHY refuse rather than suffix: the model named these phrases' intent as it named another command's, word
        // for word or in all but filler words and order, so the router cannot tell them apart either. An "open_comms_2" beside "open_comms" is a
        // sibling tool that defeats the reflex and leaves the model to pick one at random - most often a
        // duplicated command whose phrases were only lightly edited.
        Optional<String> taken = takenKeys == null ? Optional.empty()
                : ActionKeySimilarity.firstNearlySame(base, takenKeys);
        if (taken.isPresent()) {
            throw new KeyGenerationException("These phrases describe the same command as the existing '" + taken.get()
                    + "'. Reword them to say what this command does differently.");
        }
        return base;
    }

    /**
     * Signals that an action key could not be generated; its message is safe to show the commander.
     */
    public static final class KeyGenerationException extends Exception {
        public KeyGenerationException(String message) {
            super(message);
        }
    }
}
