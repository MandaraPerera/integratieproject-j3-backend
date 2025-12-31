package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameRegisteredEvent;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class GameServiceTest {

    private GameRepository gameRepository;
    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameRepository = mock(GameRepository.class);
        gameService = new GameService(gameRepository);
    }

    @Test
    void findById_returnsGame_whenFound() {
        // Arrange
        GameId gameId = mock(GameId.class);
        Game game = mock(Game.class);
        when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

        // Act
        Game foundGame = gameService.findById(gameId);

        // Assert
        assertThat(foundGame).isSameAs(game);
        verify(gameRepository).findById(gameId);
        verifyNoMoreInteractions(gameRepository);
    }

    @Test
    void findById_throws_whenNotFound() {
        // Arrange
        GameId gameId = mock(GameId.class);

        NotFoundException notFound = new NotFoundException("Game not found");
        when(gameId.notFound()).thenReturn(notFound);

        when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> gameService.findById(gameId)).isSameAs(notFound);

        verify(gameRepository).findById(gameId);
        verifyNoMoreInteractions(gameRepository);
    }

    @Test
    void findActiveGames_delegatesToRepository() {
        // Arrange
        List<Game> games = List.of(mock(Game.class), mock(Game.class));
        when(gameRepository.findActiveGames()).thenReturn(games);

        // Act
        List<Game> result = gameService.findActiveGames();

        // Assert
        assertThat(result).isSameAs(games);
        verify(gameRepository).findActiveGames();
        verifyNoMoreInteractions(gameRepository);
    }

    @Test
    void register_savesMappedGame() {
        // Arrange
        GameRegisteredEvent event = new GameRegisteredEvent(
                "TicTacToe",
                "Classic game",
                "strategy",
                2,
                2,
                "http://image",
                "http://game",
                1999,
                2,
                "EUR"
        );

        // Act
        gameService.register(event);

        var captor = ArgumentCaptor.forClass(Game.class);
        verify(gameRepository).save(captor.capture());

        // Assert
        Game saved = captor.getValue();
        assertThat(saved).isNotNull();
    }
}
