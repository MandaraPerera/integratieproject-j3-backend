package be.kdg.ip.platform_service_backend.chat.application;

import be.kdg.ip.platform_service_backend.chat.api.request.ChatRequest;
import be.kdg.ip.platform_service_backend.chat.api.response.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@Testcontainers
@SpringBootTest(properties = {
        "ai.service.url=http://ai-service"
})
class ChatServiceTest {

    @Autowired
    ChatService chatService;

    @Autowired
    RestTemplate restTemplate;

    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void sendMessage_callsAiService_andReturnsResponse() {
        // Arrange
        mockServer.expect(requestTo("http://ai-service/api/chat"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andRespond(withSuccess(
                        """
                        {
                          "answer": "Hello human"
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        ChatRequest request = new ChatRequest(
                "Hello?",
                new ChatRequest.ChatContext("chess","Chess", ""),
                List.of(new ChatRequest.ChatMessage("user", "Hi"))
        );

        // Act
        ChatResponse response = chatService.sendMessage(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.answer()).isEqualTo("Hello human");

        mockServer.verify();
    }

    @Test
    void ingestSitemap_callsAiServiceSuccessfully() {
        // Arrange
        mockServer.expect(requestTo("http://ai-service/api/ingest/sitemap"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.teamId").value("6"))
                .andExpect(jsonPath("$.sitemapUrl").value("http://example.com/sitemap.xml"))
                .andRespond(withSuccess());

        // Act
        chatService.ingestSitemap("http://example.com/sitemap.xml");

        // Assert
        mockServer.verify();
    }
}
