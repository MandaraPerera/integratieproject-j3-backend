package be.kdg.ip.platform_service_backend.chat.api.request;

import jakarta.validation.constraints.NotBlank;

public record IngestSitemapAIRequest(
        @NotBlank String teamId,
        @NotBlank String sitemapUrl
) {
}
