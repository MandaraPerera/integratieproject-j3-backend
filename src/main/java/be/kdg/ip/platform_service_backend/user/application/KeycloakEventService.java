package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KeycloakEventService {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(KeycloakEventService.class);

    private final PlayerService playerService;

    public KeycloakEventService(PlayerService playerService) {
        this.playerService = playerService;
    }

    public void handleEvent(JsonNode event) {
        String type = text(event, "type");
        if (type == null) {
            logger.warn("Received Keycloak event without type: {}", event);
            return;
        }

        switch (type) {
            case "REGISTER" -> registerPlayer(event);
            case "UPDATE_PROFILE" -> updateProfile(event);
        }
    }

    private Event validateEvent(JsonNode event) {
        String keycloakUserId = text(event, "userId");
        if (keycloakUserId == null) {
            logger.warn("UPDATE_PROFILE: missing userId for event: {}", event);
            return null;
        }

        final UUID playerId;
        try {
            playerId = UUID.fromString(keycloakUserId);
        } catch (IllegalArgumentException ex) {
            logger.warn("UPDATE_PROFILE: invalid userId UUID: {}", keycloakUserId);
            return null;
        }

        JsonNode details = event.get("details");
        if (details == null || details.isNull()) {
            logger.warn("UPDATE_PROFILE: missing details for userId={}", keycloakUserId);
            return null;
        }

        return new Event(new PlayerId(playerId), details);
    }

    private void registerPlayer(JsonNode event) {
        Event validated = validateEvent(event);
        if (validated == null) return;

        String username = text(validated.details(), "username");
        String email = text(validated.details(), "email");
        String firstName = text(validated.details(), "first_name");
        String lastName = text(validated.details(), "last_name");

        if (username == null || email == null || firstName == null || lastName == null) {
            logger.warn(
                    "REGISTER: missing username/email/first_name/last_name for userId={}",
                    validated.playerId().id()
            );
            return;
        }

        playerService.registerPlayerFromKeycloak(validated.playerId(), username, email, firstName, lastName);
    }

    private void updateProfile(JsonNode event) {
        Event validated = validateEvent(event);
        if (validated == null) return;

        String updatedEmail = text(validated.details(), "updated_email");
        String updatedFirstName = text(validated.details(), "updated_first_name");
        String updatedLastName = text(validated.details(), "updated_last_name");


        if (updatedEmail == null && updatedFirstName == null && updatedLastName == null) {
            logger.warn("UPDATE_PROFILE: no updated_* fields present for userId={}", validated.playerId().id());
            return;
        }

        playerService.updateProfileFromKeycloak(validated.playerId(), updatedEmail, updatedFirstName, updatedLastName);
    }

    private static String text(JsonNode node, String field) {
        if (node == null) return null;
        JsonNode v = node.get(field);
        return (v == null || v.isNull()) ? null : v.asText();
    }

    private record Event(
            PlayerId playerId,
            JsonNode details
    ) {
    }
}
