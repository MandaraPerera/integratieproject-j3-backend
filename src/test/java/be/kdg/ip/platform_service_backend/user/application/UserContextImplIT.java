package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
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

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@Testcontainers
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserContextImplIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    UserContextImpl userContext;

    @Autowired
    LibraryService libraryService;

    @Autowired
    LibraryRepository libraryRepository;

    @MockitoBean
    PlayerRepository playerRepository;

    @Test
    void addGameToPlayer_persistsPurchasedGame_whenLibraryExists() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());

        // Act
        userContext.addGameToPlayer(playerId, gameId);

        // Assert
        Library lib = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(lib.isPurchased(gameId)).isTrue();
    }

    @Test
    void addGameToPlayer_throws_whenLibraryMissing() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        // Act + Assert
        assertThatThrownBy(() -> userContext.addGameToPlayer(playerId, gameId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getCountryAndBirthdate_returnsDto_whenPlayerExists() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        Player player = mock(Player.class, RETURNS_DEEP_STUBS);
        when(player.getCountry().name()).thenReturn("BE");
        when(player.getBirthDate()).thenReturn(null);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        // Act
        PurchasePlayerDto dto = userContext.getCountryAndBirthdate(playerId);

        // Assert
        assertThat(dto).isEqualTo(new PurchasePlayerDto("BE", null));
        verify(playerRepository).findById(playerId);
        verifyNoMoreInteractions(playerRepository);
    }

    @Test
    void getCountryAndBirthdate_throwsNotFound_whenPlayerMissing() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(playerRepository.findById(playerId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> userContext.getCountryAndBirthdate(playerId))
                .isInstanceOf(NotFoundException.class);

        verify(playerRepository).findById(playerId);
        verifyNoMoreInteractions(playerRepository);
    }

    @Test
    void isNotPurchasedByPlayer_returnsTrue_whenNotPurchased() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());

        // Act
        boolean result = userContext.isNotPurchasedByPlayer(gameId, playerId);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void isNotPurchasedByPlayer_returnsFalse_whenPurchased() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());
        userContext.addGameToPlayer(playerId, gameId); // persists purchase

        // Act
        boolean result = userContext.isNotPurchasedByPlayer(gameId, playerId);

        // Assert
        assertThat(result).isFalse();
    }
}
