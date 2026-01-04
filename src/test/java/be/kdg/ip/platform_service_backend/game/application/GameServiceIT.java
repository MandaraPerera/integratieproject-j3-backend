package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameRegisteredEvent;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@Transactional
public class GameServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    GameService gameService;

    @Test
    void register_persistsGame_andFindGameReturnsIt() {
        // Arrange
        String gameName = "Tic Tac Toe";
        GameRegisteredEvent event = validEvent(gameName);

        // Act
        gameService.register(event);

        // Assert
        List<Game> active = gameService.findGames();
        assertThat(active).isNotEmpty();
        assertThat(active).anyMatch(g -> gameName.equals(g.getName()));
    }

    @Test
    void findById_returnsPersistedGame() {
        // Arrange
        String gameName = "Blokus";
        gameService.register(validEvent(gameName));

        Game persisted = gameService.findGames()
                .stream().filter(g -> g.getName().equals(gameName)).findFirst().orElseThrow();
        GameId gameId = persisted.getId();

        // Act
        Game found = gameService.findById(gameId);

        // Assert
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(persisted.getId());
        assertThat(found.getName()).isEqualTo(persisted.getName());
    }

    private static GameRegisteredEvent validEvent(String name) {
        return new GameRegisteredEvent(
                name,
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
    }
}
