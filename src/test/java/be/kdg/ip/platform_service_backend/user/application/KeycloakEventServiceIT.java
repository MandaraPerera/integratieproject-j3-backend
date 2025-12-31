package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class KeycloakEventServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    KeycloakEventService keycloakEventService;

    @Autowired
    PlayerRepository playerRepository;

    @Autowired
    LibraryRepository libraryRepository;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void handleEvent_persistsPlayer_andCreatesLibrary_onRegister() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        JsonNode event = objectMapper.readTree("""
                {
                  "type":"REGISTER",
                  "userId":"%s",
                  "details":{
                    "username":"it-alice",
                    "email":"it-alice@test.local",
                    "first_name":"Alice",
                    "last_name":"Integration"
                  }
                }
                """.formatted(playerUuid));

        keycloakEventService.handleEvent(event);

        PlayerId playerId = new PlayerId(playerUuid);

        assertThat(playerRepository.findById(playerId)).isPresent();
        assertThat(libraryRepository.findByPlayerId(playerId)).isPresent();
    }
}
