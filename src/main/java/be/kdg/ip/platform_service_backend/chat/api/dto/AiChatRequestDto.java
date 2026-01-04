package be.kdg.ip.platform_service_backend.chat.api.dto;

import java.util.List;

public record AiChatRequestDto(
        String question,
        AiChatContextDto context,
        List<AiChatMessageDto> history
) {}

