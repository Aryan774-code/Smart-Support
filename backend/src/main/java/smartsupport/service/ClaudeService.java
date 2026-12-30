package smartsupport.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import smartsupport.dto.ChatRequest.ChatMessage;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClaudeService {

    private static final String SYSTEM_PROMPT = "You are the assistant in the Smart Support app. "
            + "Answer helpfully and concisely. Write plain text without Markdown, because the app shows it as is.";

    private final AnthropicClient client;
    private final String model;
    private final long maxTokens;

    public ClaudeService(AnthropicClient client,
                         @Value("${claude.model}") String model,
                         @Value("${claude.max-tokens}") long maxTokens) {
        this.client = client;
        this.model = model;
        this.maxTokens = maxTokens;
    }

    public String reply(List<ChatMessage> messages) {
        MessageCreateParams.Builder params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(maxTokens)
                .system(SYSTEM_PROMPT)
                // If the model declines a request, let the API retry it on a suitable model.
                .fallbacksDefault()
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01);

        for (ChatMessage message : messages) {
            if ("bot".equals(message.sender())) {
                params.addAssistantMessage(message.text());
            } else {
                params.addUserMessage(message.text());
            }
        }

        BetaMessage response = client.beta().messages().create(params.build());

        if (response.stopReason().filter(BetaStopReason.REFUSAL::equals).isPresent()) {
            return "Claude declined to answer this request.";
        }
        String text = response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(block -> block.text())
                .collect(Collectors.joining());
        return text.isBlank() ? "Claude returned an empty answer. Please try again." : text;
    }
}
