package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.config.KeycloakWebhookVerifier;
import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.user.application.KeycloakEventService;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(KeycloakEventController.class)
@Import(SecurityConfig.class)
class KeycloakEventControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    KeycloakWebhookVerifier verifier;

    @MockitoBean
    KeycloakEventService keycloakEventService;

    @Test
    void receive_returns401_whenSignatureMissing() throws Exception {
        byte[] body = "{\"type\":\"REGISTER\"}".getBytes();

        mockMvc.perform(post("/api/keycloak/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(verifier, keycloakEventService);
    }

    @Test
    void receive_returns401_whenSignatureInvalid() throws Exception {
        byte[] body = "{\"type\":\"REGISTER\"}".getBytes();
        String signature = "bad-sig";

        when(verifier.isValid(eq(signature), any(byte[].class))).thenReturn(false);

        mockMvc.perform(post("/api/keycloak/events")
                        .header("X-Keycloak-Signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());

        verify(verifier).isValid(eq(signature), any(byte[].class));
        verifyNoInteractions(keycloakEventService);
        verifyNoMoreInteractions(verifier);
    }

    @Test
    void receive_returns204_andDelegates_whenSignatureValid() throws Exception {
        byte[] body = """
                {
                  "type": "REGISTER",
                  "userId": "11111111-1111-1111-1111-111111111111",
                  "details": { "username":"alice" }
                }
                """.getBytes();
        String signature = "ok-sig";

        when(verifier.isValid(eq(signature), any(byte[].class))).thenReturn(true);

        mockMvc.perform(post("/api/keycloak/events")
                        .header("X-Keycloak-Signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        ArgumentCaptor<JsonNode> captor = ArgumentCaptor.forClass(JsonNode.class);
        verify(verifier).isValid(eq(signature), any(byte[].class));
        verify(keycloakEventService).handleEvent(captor.capture());
        verifyNoMoreInteractions(verifier, keycloakEventService);

        assertThat(captor.getValue().get("type").asText()).isEqualTo("REGISTER");
    }
}
