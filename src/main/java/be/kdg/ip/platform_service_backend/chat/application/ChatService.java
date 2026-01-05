package be.kdg.ip.platform_service_backend.chat.application;

import be.kdg.ip.platform_service_backend.chat.api.dto.AiChatContextDto;
import be.kdg.ip.platform_service_backend.chat.api.dto.AiChatMessageDto;
import be.kdg.ip.platform_service_backend.chat.api.dto.AiChatRequestDto;
import be.kdg.ip.platform_service_backend.chat.api.request.ChatRequest;
import be.kdg.ip.platform_service_backend.chat.api.request.IngestSitemapAIRequest;
import be.kdg.ip.platform_service_backend.chat.api.response.ChatResponse;
import be.kdg.ip.platform_service_backend.chat.exception.AiServiceCommunicationException;
import be.kdg.ip.platform_service_backend.chat.exception.AiServiceNullResponseException;
import be.kdg.ip.platform_service_backend.chat.exception.AiServiceUrlConfigurationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class ChatService {

    private final RestTemplate restTemplate;
    private final String aiServiceUrl;
    private static final String TEAM_ID = "6";

    private final RestClient restClient;

    public ChatService(
            @Qualifier("aiApi") final RestClient restClient,
            @Value("${ai.service.url}") String aiServiceUrl,
            RestTemplate restTemplate
    ) {
        this.aiServiceUrl = aiServiceUrl;
        this.restTemplate = restTemplate;
        this.restClient = restClient;
    }

    public ChatResponse sendMessage(ChatRequest request) {
        AiChatRequestDto aiRequest = new AiChatRequestDto(
                request.question(),
                new AiChatContextDto(
                        TEAM_ID,
                        request.context().gameName(),
                        request.context().pageUrl()
                ),
                request.history().stream()
                        .map(msg -> new AiChatMessageDto(msg.role(), msg.content()))
                        .toList()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AiChatRequestDto> entity = new HttpEntity<>(aiRequest, headers);

        String url = buildChatUrl(aiServiceUrl);

        try {
            ChatResponse response = restTemplate.postForObject(url, entity, ChatResponse.class);

            if (response == null) {
                throw new AiServiceNullResponseException("AI service returned null response");
            }

            return response;
        } catch (RestClientException e) {
            throw new AiServiceCommunicationException("Failed to communicate with AI service: " + e.getMessage(), e);
        }
    }

    private String buildChatUrl(String configuredUrl) {
        // If the URL already contains /api/chat, use it as-is
        if (configuredUrl.contains("/api/chat")) {
            return configuredUrl;
        }

        // Otherwise, extract base URL and append /api/chat
        try {
            java.net.URI uri = java.net.URI.create(configuredUrl);
            String baseUrl = uri.getScheme() + "://" + uri.getHost() + (uri.getPort() != -1 ? ":" + uri.getPort() : "");
            return baseUrl + "/api/chat";
        } catch (Exception e) {
            // Fallback: try to extract base URL by removing path
            int pathStart = configuredUrl.indexOf("/", configuredUrl.indexOf("://") + 3);
            if (pathStart > 0) {
                return configuredUrl.substring(0, pathStart) + "/api/chat";
            }
            throw new AiServiceUrlConfigurationException(
                    "Could not build chat URL from ai.service.url: " + configuredUrl
            );
        }
    }


    public void ingestSitemap(String sitemapUrl) {
        try {
            var response = restClient
                    .post()
                    .uri("/api/ingest/sitemap")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new IngestSitemapAIRequest(TEAM_ID, sitemapUrl))
                    .retrieve()
                    .toBodilessEntity();

            log.info("AI ingest sitemap responded: status={}, url={}", response.getStatusCode(), sitemapUrl);
        } catch (final HttpStatusCodeException e) {
            throw new AiServiceCommunicationException(
                "Failed to ingest sitemap: status=" + e.getStatusCode() + " body=" + e.getResponseBodyAsString(), e);
        }
    }
}
