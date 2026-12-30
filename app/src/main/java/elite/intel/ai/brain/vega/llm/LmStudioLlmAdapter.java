package elite.intel.ai.brain.vega.llm;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.vega.model.llm.LlmRequest;

/**
 * LM Studio (local, OpenAI-compatible) provider adapter: the {@link OpenAiCompatibleLlmAdapter} protocol with
 * the configured served model, {@code tool_choice=required}, and no Mistral {@code prompt_cache_key}. The model
 * name (e.g. a loaded Gemma) comes from the LM Studio settings.
 */
public final class LmStudioLlmAdapter extends OpenAiCompatibleLlmAdapter {

    public LmStudioLlmAdapter(String model) {
        super(model, "required", false, true); // local models accept a custom temperature
    }

    @Override
    protected void addRequestParameters(JsonObject body) {
        // Off for plain-text rounds too: left to think, Gemma spent 500 to 1000 tokens on one reworded sentence, which
        // arrived after its deadline.
        body.addProperty("reasoning_effort", "none");
        body.addProperty("stream", false);
    }

    @Override
    protected void addToolRequestParameters(JsonObject body, LlmRequest request) {
        // Parallel calls follow what the caller can settle: a turn that reads one invocation must not be sent a
        // response with several, and one that settles a batch would otherwise never receive one here.
        body.addProperty("parallel_tool_calls", request.maxToolCalls() > 1);
    }
}
