package be.kdg.ip.platform_service_backend.chat.api.dto;

public record AiChatMessageDto(
        String role,
        String content
) {}

