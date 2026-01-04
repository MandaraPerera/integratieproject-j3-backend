package be.kdg.ip.platform_service_backend.chat.api.dto;

public record AiChatContextDto(
        String team_id,
        String game_name,
        String page_url
) {}

