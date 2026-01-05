package be.kdg.ip.platform_service_backend.chat.api.response;

public record ChatResponse(
        String answer,
        String error
) {}
