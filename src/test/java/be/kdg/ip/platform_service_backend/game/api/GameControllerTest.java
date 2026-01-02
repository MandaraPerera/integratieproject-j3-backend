package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.game.application.GameService;
import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GameController.class)
@Import(SecurityConfig.class)
class GameControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    GameService gameService;

    @Test
    void getGame_returnsGameDto() throws Exception {
        // Arrange
        GameId gameId = GameId.create();
        Game game = new Game(
                gameId,
                "Tic Tac Toe",
                "3x3 game",
                "strategy",
                2,
                2,
                "http://image",
                "http://game",
                true,
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"))
        );

        when(gameService.findById(argThat(gid -> gid.id().equals(gameId.id())))).thenReturn(game);

        // Act + Assert
        mockMvc.perform(get("/api/games/{gameId}", gameId.id()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(gameId.id().toString()))
                .andExpect(jsonPath("$.name").value("Tic Tac Toe"))
                .andExpect(jsonPath("$.description").value("3x3 game"))
                .andExpect(jsonPath("$.category").value("strategy"))
                .andExpect(jsonPath("$.minPlayers").value(2))
                .andExpect(jsonPath("$.maxPlayers").value(2))
                .andExpect(jsonPath("$.imageUrl").value("http://image"))
                .andExpect(jsonPath("$.url").value("http://game"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void getActiveGames_returnsListOfPreviews() throws Exception {
        // Arrange
        GameId gameId1 = GameId.create();
        GameId gameId2 = GameId.create();

        Game g1 = new Game(
                gameId1,
                "Tic Tac Toe",
                "desc",
                "strategy",
                2,
                2,
                "http://img1",
                "http://url1",
                true,
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"))
        );
        Game g2 = new Game(
                gameId2,
                "Blokus",
                "desc",
                "strategy",
                2,
                4,
                "http://img2",
                "http://url2",
                true,
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"))
        );

        when(gameService.findActiveGames()).thenReturn(List.of(g1, g2));

        // Act + Assert
        mockMvc.perform(get("/api/games/active"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id").value(gameId1.id().toString()))
                .andExpect(jsonPath("$[0].imageUrl").value("http://img1"))

                .andExpect(jsonPath("$[1].id").value(gameId2.id().toString()))
                .andExpect(jsonPath("$[1].imageUrl").value("http://img2"));
    }

    @Test
    void getGame_returns404_whenNotFound() throws Exception {
        // Arrange
        GameId gameId = GameId.create();
        when(gameService.findById(argThat(gid -> gid.id().equals(gameId.id()))))
                .thenThrow(new NotFoundException("Game not found"));

        // Act + Assert
        mockMvc.perform(get("/api/games/{gameId}", gameId.id()))
                .andExpect(status().isNotFound());
    }
}
