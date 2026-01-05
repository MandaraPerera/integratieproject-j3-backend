package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionRepository;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@Testcontainers
@SpringBootTest
@Transactional
class GameContextImplIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    GameContext gameContext;

    @MockitoBean
    GameRepository gameRepository;

    @MockitoBean
    GameSessionRepository gameSessionRepository;

    @Test
    void getGamePrice_returnsPrice_whenGameExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        Money price = new Money(BigDecimal.valueOf(4.50), Currency.getInstance("EUR"));

        Game game = mock(Game.class);
        when(game.getPrice()).thenReturn(price);
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

        // Act
        Money result = gameContext.getGamePrice(gameId);

        // Assert
        assertThat(result).isEqualTo(price);
        verify(gameRepository).findById(gameId);
        verify(game).getPrice();
        verifyNoMoreInteractions(gameRepository, game);
        verifyNoInteractions(gameSessionRepository);
    }

    @Test
    void getGamePrice_throwsNotFound_whenGameMissing() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> gameContext.getGamePrice(gameId))
                .isInstanceOf(NotFoundException.class);

        verify(gameRepository).findById(gameId);
        verifyNoMoreInteractions(gameRepository);
        verifyNoInteractions(gameSessionRepository);
    }

    @Test
    void getNameAndCategory_returnsDto_whenGameExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());

        Game game = mock(Game.class);
        when(game.getName()).thenReturn("Tic Tac Toe");
        when(game.getCategory()).thenReturn("BOARD");
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

        // Act
        PurchaseGameDto dto = gameContext.getNameAndCategory(gameId);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.name()).isEqualTo("Tic Tac Toe");
        assertThat(dto.category()).isEqualTo("BOARD");

        verify(gameRepository).findById(gameId);
        verify(game).getName();
        verify(game).getCategory();
        verifyNoMoreInteractions(gameRepository, game);
        verifyNoInteractions(gameSessionRepository);
    }

    @Test
    void getNameAndCategory_throwsNotFound_whenGameMissing() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> gameContext.getNameAndCategory(gameId))
                .isInstanceOf(NotFoundException.class);

        verify(gameRepository).findById(gameId);
        verifyNoMoreInteractions(gameRepository);
        verifyNoInteractions(gameSessionRepository);
    }

    @Test
    void getGamesPlayedByPlayer_returnsCount_fromRepository() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(gameSessionRepository.countSessionsPlayedByPlayer(playerId)).thenReturn(12L);

        // Act
        long result = gameContext.getGamesPlayedByPlayer(playerId);

        // Assert
        assertThat(result).isEqualTo(12L);
        verify(gameSessionRepository).countSessionsPlayedByPlayer(playerId);
        verifyNoMoreInteractions(gameSessionRepository);
        verifyNoInteractions(gameRepository);
    }

    @Test
    void getGamesWonByPlayer_returnsCount_fromRepository() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(gameSessionRepository.countSessionsWonByPlayer(playerId)).thenReturn(7L);

        // Act
        long result = gameContext.getGamesWonByPlayer(playerId);

        // Assert
        assertThat(result).isEqualTo(7L);
        verify(gameSessionRepository).countSessionsWonByPlayer(playerId);
        verifyNoMoreInteractions(gameSessionRepository);
        verifyNoInteractions(gameRepository);
    }

    @Test
    void getGamesDrawnByPlayer_returnsCount_fromRepository() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(gameSessionRepository.countSessionsDrawnByPlayer(playerId)).thenReturn(3L);

        // Act
        long result = gameContext.getGamesDrawnByPlayer(playerId);

        // Assert
        assertThat(result).isEqualTo(3L);
        verify(gameSessionRepository).countSessionsDrawnByPlayer(playerId);
        verifyNoMoreInteractions(gameSessionRepository);
        verifyNoInteractions(gameRepository);
    }
}
