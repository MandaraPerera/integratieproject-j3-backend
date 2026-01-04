package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.user.api.response.PlayerStatsResponse;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.exception.PlayerUsernameNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PlayerServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    PlayerService playerService;

    @Autowired
    PlayerRepository playerRepository;

    @Autowired
    LibraryRepository libraryRepository;

    @MockitoBean
    GameContext gameContext;

    @Test
    void registerPlayerFromKeycloak_persistsPlayer_andLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        playerService.registerPlayerFromKeycloak(playerId, "alice", "alice@test.com", "Alice", "A");

        Player stored = playerRepository.findById(playerId).orElseThrow();
        assertThat(stored.getId()).isEqualTo(playerId);
        assertThat(stored.getUsername()).isEqualTo("alice");
        assertThat(stored.getEmail()).isEqualTo("alice@test.com");
        assertThat(stored.getFirstName()).isEqualTo("Alice");
        assertThat(stored.getLastName()).isEqualTo("A");

        Library lib = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(stored.getLibraryId()).isEqualTo(lib.getId());
    }

    @Test
    void findByUsername_returnsPlayer_whenExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "bob", "bob@test.com", "Bob", "B");

        Player found = playerService.findByUsername("bob");

        assertThat(found.getId()).isEqualTo(playerId);
        assertThat(found.getUsername()).isEqualTo("bob");
    }

    @Test
    void findByUsername_throws_whenMissing() {
        assertThatThrownBy(() -> playerService.findByUsername("missing"))
                .isInstanceOf(PlayerUsernameNotFoundException.class);
    }

    @Test
    void updateProfileFromKeycloak_updatesEmailAndNames() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "alice", "old@test.com", "Old", "Name");

        playerService.updateProfileFromKeycloak(playerId, "new@test.com", "New", "Name");

        Player reloaded = playerRepository.findById(playerId).orElseThrow();
        assertThat(reloaded.getEmail()).isEqualTo("new@test.com");
        assertThat(reloaded.getFirstName()).isEqualTo("New");
        assertThat(reloaded.getLastName()).isEqualTo("Name");
    }

    @Test
    void updatePlayerProfile_updatesBirthdateCountryGender() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "alice", "alice@test.com", "Alice", "A");

        LocalDate birthDate = LocalDate.of(1999, 12, 31);
        playerService.updatePlayerProfile(playerId, birthDate, Country.BELGIUM, Gender.FEMALE);

        Player reloaded = playerRepository.findById(playerId).orElseThrow();
        assertThat(reloaded.getBirthDate()).isEqualTo(birthDate);
        assertThat(reloaded.getCountry()).isEqualTo(Country.BELGIUM);
        assertThat(reloaded.getGender()).isEqualTo(Gender.FEMALE);
    }

    @Test
    void findById_throwsNotFound_whenMissing() {
        PlayerId missing = new PlayerId(UUID.randomUUID());

        assertThatThrownBy(() -> playerService.findById(missing))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findOtherPlayer_returnsPlayer_whenExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "other", "other@test.com", "Other", "O");

        Player found = playerService.findOtherPlayer(playerId);

        assertThat(found.getId()).isEqualTo(playerId);
        assertThat(found.getUsername()).isEqualTo("other");
    }

    @Test
    void getStats_returnsPlayedWonDrawn_fromGameContext() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        when(gameContext.getGamesPlayedByPlayer(playerId)).thenReturn(12L);
        when(gameContext.getGamesWonByPlayer(playerId)).thenReturn(7L);
        when(gameContext.getGamesDrawnByPlayer(playerId)).thenReturn(3L);

        // Act
        PlayerStatsResponse stats = playerService.getStats(playerId);

        // Assert
        assertThat(stats).isEqualTo(new PlayerStatsResponse(12L, 7L, 3L));
    }
}