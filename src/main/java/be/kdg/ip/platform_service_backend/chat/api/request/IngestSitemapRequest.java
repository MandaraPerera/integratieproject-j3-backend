package be.kdg.ip.platform_service_backend.chat.api.request;

import jakarta.validation.constraints.NotBlank;

public record IngestSitemapRequest(
        @NotBlank String sitemapUrl
) {
}

