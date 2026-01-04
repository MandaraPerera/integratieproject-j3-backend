package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.config.KeycloakWebhookVerifier;
import be.kdg.ip.platform_service_backend.user.application.KeycloakEventService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/keycloak")
public class KeycloakEventController {

    private final ObjectMapper objectMapper;
    private final KeycloakWebhookVerifier verifier;
    private final KeycloakEventService keycloakEventService;

    public KeycloakEventController(
            ObjectMapper objectMapper,
            KeycloakWebhookVerifier verifier,
            KeycloakEventService keycloakEventService
    ) {
        this.objectMapper = objectMapper;
        this.verifier = verifier;
        this.keycloakEventService = keycloakEventService;
    }

    @PostMapping(path = "/events", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> receive(
            @RequestHeader(value = "X-Keycloak-Signature", required = false) String signature,
            @RequestBody byte[] body
    ) throws Exception {
        if (!StringUtils.hasText(signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!verifier.isValid(signature, body)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        JsonNode event = objectMapper.readTree(body);
        keycloakEventService.handleEvent(event);

        return ResponseEntity.noContent().build();
    }
}
