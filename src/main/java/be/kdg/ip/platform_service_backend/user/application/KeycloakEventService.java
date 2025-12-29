package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KeycloakEventService {

    private final PlayerService playerService;

    public KeycloakEventService(PlayerService playerService) {
        this.playerService = playerService;
    }

    public void handleEvent(JsonNode event) {
        String type = text(event, "type");
        if (!"REGISTER".equals(type)) return;

        String keycloakUserId = text(event, "userId");
        if (keycloakUserId == null) return;
        UUID playerId = UUID.fromString(keycloakUserId);

        JsonNode details = event.get("details");
        String username = text(details, "username");
        String email = text(details, "email");
        String firstName = text(details, "first_name");
        String lastName = text(details, "last_name");

        playerService.registerPlayerFromKeycloak(new PlayerId(playerId), username, email, firstName, lastName);
    }

    private static String text(JsonNode node, String field) {
        if (node == null) return null;
        JsonNode v = node.get(field);
        return (v == null || v.isNull()) ? null : v.asText();
    }
}