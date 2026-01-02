package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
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

    @Autowired
    EntityManager entityManager;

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

        entityManager.flush();
        entityManager.clear();

        PlayerId playerId = new PlayerId(playerUuid);

        assertThat(playerRepository.findById(playerId)).isPresent();
        assertThat(libraryRepository.findByPlayerId(playerId)).isPresent();
    }

    @Test
    void handleEvent_updatesPlayerFields_onUpdateProfile() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        JsonNode register = objectMapper.readTree("""
                {
                  "type":"REGISTER",
                  "userId":"%s",
                  "details":{
                    "username":"it-bob",
                    "email":"it-bob@test.local",
                    "first_name":"Bob",
                    "last_name":"Before"
                  }
                }
                """.formatted(playerUuid));

        keycloakEventService.handleEvent(register);
        entityManager.flush();
        entityManager.clear();

        JsonNode update = objectMapper.readTree("""
                {
                  "type":"UPDATE_PROFILE",
                  "userId":"%s",
                  "details":{
                    "updated_email":"it-bob+new@test.local",
                    "updated_first_name":"Bobby",
                    "updated_last_name":"After"
                  }
                }
                """.formatted(playerUuid));

        keycloakEventService.handleEvent(update);

        entityManager.flush();
        entityManager.clear();

        Player reloaded = playerRepository.findById(playerId).orElseThrow();
        assertThat(reloaded.getEmail()).isEqualTo("it-bob+new@test.local");
        assertThat(reloaded.getFirstName()).isEqualTo("Bobby");
        assertThat(reloaded.getLastName()).isEqualTo("After");
    }

    @Test
    void handleEvent_doesNothing_onUpdateProfile_whenNoUpdatedFieldsPresent() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        JsonNode register = objectMapper.readTree("""
                {
                  "type":"REGISTER",
                  "userId":"%s",
                  "details":{
                    "username":"it-charlie",
                    "email":"it-charlie@test.local",
                    "first_name":"Charlie",
                    "last_name":"Stable"
                  }
                }
                """.formatted(playerUuid));

        keycloakEventService.handleEvent(register);
        entityManager.flush();
        entityManager.clear();

        Player before = playerRepository.findById(playerId).orElseThrow();
        String beforeEmail = before.getEmail();
        String beforeFirst = before.getFirstName();
        String beforeLast = before.getLastName();

        JsonNode updateNoChanges = objectMapper.readTree("""
                {
                  "type":"UPDATE_PROFILE",
                  "userId":"%s",
                  "details":{
                    "previous_email":"it-charlie@test.local",
                    "previous_first_name":"Charlie",
                    "previous_last_name":"Stable"
                  }
                }
                """.formatted(playerUuid));

        keycloakEventService.handleEvent(updateNoChanges);

        entityManager.flush();
        entityManager.clear();

        Player after = playerRepository.findById(playerId).orElseThrow();
        assertThat(after.getEmail()).isEqualTo(beforeEmail);
        assertThat(after.getFirstName()).isEqualTo(beforeFirst);
        assertThat(after.getLastName()).isEqualTo(beforeLast);
    }
}
