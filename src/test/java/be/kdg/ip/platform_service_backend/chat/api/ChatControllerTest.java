package be.kdg.ip.platform_service_backend.chat.api;

import be.kdg.ip.platform_service_backend.chat.api.response.ChatResponse;
import be.kdg.ip.platform_service_backend.chat.application.ChatService;
import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChatController.class)
@Import(SecurityConfig.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ChatService chatService;

    @Test
    @WithMockUser
    void sendMessage_returnsChatResponse() throws Exception {
        // Arrange
        ChatResponse response = new ChatResponse("Hello!", "");

        when(chatService.sendMessage(any())).thenReturn(response);

        var requestBody = new Object() {
            public final String question = "Hi";
            public final Object context = new Object() {
                public final String gameName = "Chess";
                public final String pageUrl = "http://page";
            };
            public final Object[] history = new Object[]{
                    new Object() {
                        public final String role = "user";
                        public final String content = "Hello";
                    }
            };
        };

        // Act + Assert
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.answer").value("Hello!"));

        verify(chatService).sendMessage(any());
    }

    @Test
    @WithMockUser
    void ingestSitemap_returnsOk() throws Exception {
        // Arrange
        var requestBody = new Object() {
            public final String sitemapUrl = "http://example.com/sitemap.xml";
        };

        // Act + Assert
        mockMvc.perform(post("/api/chat/ingest/sitemap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk());

        verify(chatService).ingestSitemap("http://example.com/sitemap.xml");
    }
}
