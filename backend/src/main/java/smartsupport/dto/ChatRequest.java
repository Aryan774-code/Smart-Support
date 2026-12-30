package smartsupport.dto;

import java.util.List;

/** The whole conversation so far, oldest message first. */
public record ChatRequest(List<ChatMessage> messages) {

    /** sender is "user" or "bot", as in the frontend. */
    public record ChatMessage(String sender, String text) {
    }
}
