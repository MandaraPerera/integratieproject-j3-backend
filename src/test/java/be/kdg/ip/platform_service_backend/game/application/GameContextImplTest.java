package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class GameContextImplTest {

    private GameRepository gameRepository;
    private GameContextImpl gameContext;

    @BeforeEach
    void setUp() {
        gameRepository = mock(GameRepository.class);
        gameContext = new GameContextImpl(gameRepository);
    }

    @Test
    void getGamePrice_returnsPrice_whenGameExists() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        Money price = new Money(BigDecimal.valueOf(9.99), Currency.getInstance("EUR"));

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
    }
}
