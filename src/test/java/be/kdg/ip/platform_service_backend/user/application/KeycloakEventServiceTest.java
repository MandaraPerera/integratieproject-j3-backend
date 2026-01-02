package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class KeycloakEventServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private PlayerService playerService;
    private KeycloakEventService keycloakEventService;

    @BeforeEach
    void setUp() {
        playerService = mock(PlayerService.class);
        keycloakEventService = new KeycloakEventService(playerService);
    }

    @Test
    void handleEvent_doesNothing_whenTypeMissing() throws Exception {
        JsonNode event = objectMapper.readTree("""
                { "userId": "11111111-1111-1111-1111-111111111111", "details": {} }
                """);

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_register_callsRegisterPlayer_whenValid() throws Exception {
        UUID userId = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "REGISTER",
                  "userId": "%s",
                  "details": {
                    "username": "alice",
                    "email": "alice@test.com",
                    "first_name": "Alice",
                    "last_name": "A"
                  }
                }
                """.formatted(userId));

        keycloakEventService.handleEvent(event);

        verify(playerService).registerPlayerFromKeycloak(
                argThat((PlayerId pid) -> pid.id().equals(userId)),
                eq("alice"),
                eq("alice@test.com"),
                eq("Alice"),
                eq("A")
        );
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void handleEvent_register_doesNothing_whenMissingRequiredDetails() throws Exception {
        UUID userId = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "REGISTER",
                  "userId": "%s",
                  "details": {
                    "username": "alice",
                    "email": "alice@test.com"
                  }
                }
                """.formatted(userId));

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_register_doesNothing_whenUserIdMissing() throws Exception {
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "REGISTER",
                  "details": {
                    "username": "alice",
                    "email": "alice@test.com",
                    "first_name": "Alice",
                    "last_name": "A"
                  }
                }
                """);

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_register_doesNothing_whenUserIdInvalidUuid() throws Exception {
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "REGISTER",
                  "userId": "not-a-uuid",
                  "details": {
                    "username": "alice",
                    "email": "alice@test.com",
                    "first_name": "Alice",
                    "last_name": "A"
                  }
                }
                """);

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_updateProfile_callsUpdateProfile_whenAtLeastOneUpdatedFieldPresent() throws Exception {
        UUID userId = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "UPDATE_PROFILE",
                  "userId": "%s",
                  "details": {
                    "updated_email": "new@test.com"
                  }
                }
                """.formatted(userId));

        keycloakEventService.handleEvent(event);

        verify(playerService).updateProfileFromKeycloak(
                argThat((PlayerId pid) -> pid.id().equals(userId)),
                eq("new@test.com"),
                isNull(),
                isNull()
        );
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void handleEvent_updateProfile_callsUpdateProfile_withAllUpdatedFields_whenPresent() throws Exception {
        UUID userId = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "UPDATE_PROFILE",
                  "userId": "%s",
                  "details": {
                    "updated_email": "new@test.com",
                    "updated_first_name": "NewFirst",
                    "updated_last_name": "NewLast"
                  }
                }
                """.formatted(userId));

        keycloakEventService.handleEvent(event);

        verify(playerService).updateProfileFromKeycloak(
                argThat((PlayerId pid) -> pid.id().equals(userId)),
                eq("new@test.com"),
                eq("NewFirst"),
                eq("NewLast")
        );
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void handleEvent_updateProfile_doesNothing_whenNoUpdatedFieldsPresent() throws Exception {
        UUID userId = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                {
                  "type": "UPDATE_PROFILE",
                  "userId": "%s",
                  "details": {
                    "previous_email": "old@test.com"
                  }
                }
                """.formatted(userId));

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_updateProfile_doesNothing_whenDetailsMissing() throws Exception {
        UUID userId = UUID.randomUUID();
        JsonNode event = objectMapper.readTree("""
                { "type": "UPDATE_PROFILE", "userId": "%s" }
                """.formatted(userId));

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }

    @Test
    void handleEvent_unknownType_doesNothing() throws Exception {
        JsonNode event = objectMapper.readTree("""
                { "type": "SOMETHING_ELSE", "userId": "11111111-1111-1111-1111-111111111111", "details": {} }
                """);

        keycloakEventService.handleEvent(event);

        verifyNoInteractions(playerService);
    }
}
