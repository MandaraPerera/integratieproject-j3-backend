package be.kdg.ip.platform_service_backend.user.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class KeycloakEventServiceTest {

    private PlayerService playerService;
    private KeycloakEventService keycloakEventService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        playerService = mock(PlayerService.class);
        keycloakEventService = new KeycloakEventService(playerService);
    }

    @Test
    void handleEvent_doesNothing_whenTypeNotRegister() throws Exception {
        JsonNode event = objectMapper.readTree("""
                {"type":"LOGIN"}
                """);

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_doesNothing_whenUserIdMissing() throws Exception {
        JsonNode event = objectMapper.readTree("""
                {"type":"REGISTER"}
                """);

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_registersPlayer_whenValidRegisterEvent() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                {
                  "type":"REGISTER",
                  "userId":"%s",
                  "details":{
                    "username":"alice",
                    "email":"alice@test.local",
                    "first_name":"Alice",
                    "last_name":"Doe"
                  }
                }
                """.formatted(playerUuid));

        keycloakEventService.handleEvent(event);

        verify(playerService).registerPlayerFromKeycloak(
                argThat(pid -> pid.id().equals(playerUuid)),
                eq("alice"),
                eq("alice@test.local"),
                eq("Alice"),
                eq("Doe")
        );
        verifyNoMoreInteractions(playerService);
    }
}
