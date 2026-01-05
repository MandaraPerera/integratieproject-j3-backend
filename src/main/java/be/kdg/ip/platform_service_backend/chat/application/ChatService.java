package be.kdg.ip.platform_service_backend.chat.application;

import be.kdg.ip.platform_service_backend.chat.api.exception.AiServiceCommunicationException;
import be.kdg.ip.platform_service_backend.chat.api.request.ChatRequest;
import be.kdg.ip.platform_service_backend.chat.api.request.IngestSitemapAIRequest;
import be.kdg.ip.platform_service_backend.chat.api.response.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class ChatService {

    private final RestClient restClient;
    private static final String TEAM_ID = "6";

    public ChatService(
            @Qualifier("aiApi") final RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public ChatResponse sendMessage(ChatRequest request) {
        try {
            var response = restClient
                    .post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(ChatResponse.class);

            log.info("Sent chat to AI: {}", request);
            assert response != null;
            log.info("AI ingest sitemap responded: answer={}, error={}", response.answer(), response.error());

            return response;
        } catch (final HttpStatusCodeException e) {
            throw new AiServiceCommunicationException(
                "Failed to send chat: status=" + e.getStatusCode() + " body=" + e.getResponseBodyAsString(), e);
        }
    }


    public void ingestSitemap(String sitemapUrl) {
        try {
            IngestSitemapAIRequest request = new IngestSitemapAIRequest(TEAM_ID, sitemapUrl);

            var response = restClient
                    .post()
                    .uri("/api/ingest/sitemap")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Ingest sitemap request: {}", request);
            log.info("AI ingest sitemap responded: status={}, url={}", response.getStatusCode(), sitemapUrl);
        } catch (final HttpStatusCodeException e) {
            throw new AiServiceCommunicationException(
                "Failed to ingest sitemap: status=" + e.getStatusCode() + " body=" + e.getResponseBodyAsString(), e);
        }
    }
}
