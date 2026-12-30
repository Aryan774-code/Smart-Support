package smartsupport.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import smartsupport.dto.ChatRequest;
import smartsupport.dto.ChatRequest.ChatMessage;
import smartsupport.dto.ChatResponse;
import smartsupport.service.ClaudeService;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ClaudeService claudeService;

    public ChatController(ClaudeService claudeService) {
        this.claudeService = claudeService;
    }

    @PostMapping
    public ChatResponse handleChat(@RequestBody ChatRequest request) {
        List<ChatMessage> messages = request.messages();
        if (messages == null || messages.isEmpty()
                || messages.stream().anyMatch(m -> m == null || m.text() == null || m.text().isBlank())
                || !"user".equals(messages.get(messages.size() - 1).sender())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The last message must be a non-empty user message.");
        }
        return new ChatResponse(claudeService.reply(messages));
    }
}
