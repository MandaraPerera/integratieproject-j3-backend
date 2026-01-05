package be.kdg.ip.platform_service_backend.chat.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ChatRequest(
        @NotBlank String question,
        String playerId,
        @NotNull ChatContext context,
        @NotNull List<ChatMessage> history
) {
    public record ChatContext(
            @NotBlank String teamId,
            String gameName,
            @NotBlank String pageUrl
    ) {}

    public record ChatMessage(
            @NotBlank String role,
            @NotBlank String content
    ) {}
}
