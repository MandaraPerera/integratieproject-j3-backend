package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = {GameContextImpl.class})
class GameContextImplIT {

    @Autowired
    GameContext gameContext;

    @MockitoBean
    GameRepository gameRepository;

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
    }
}
