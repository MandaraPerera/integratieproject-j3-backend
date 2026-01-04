package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.PlayerIsNotInLobbyException;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import jakarta.persistence.EntityManager;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@Testcontainers
@SpringBootTest
@Transactional
public class GameSessionServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    GameSessionService gameSessionService;

    @MockitoBean
    LobbyService lobbyService;

    @Autowired
    LobbyRepository lobbyRepository;

    @Autowired
    GameRepository gameRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void getGameSession_returnsSession_whenPlayerIsInSession() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameSession session = persistSessionWithPlayer(playerId);

        // Act
        GameSession found = gameSessionService.getGameSession(session.getId(), playerId);

        // Assert
        assertThat(found.getId()).isEqualTo(session.getId());
        assertThat(found.hasPlayer(playerId)).isTrue();
    }

    @Test
    void getGameSession_throws_whenPlayerIsNotInSession() {
        // Arrange
        PlayerId inSession = PlayerId.create();
        PlayerId notInSession = PlayerId.create();
        GameSession session = persistSessionWithPlayer(inSession);

        // Act + Assert
        assertThatThrownBy(() -> gameSessionService.getGameSession(session.getId(), notInSession))
                .isInstanceOf(PlayerIsNotInLobbyException.class);
    }

    @Test
    void getGameSession_throws_whenSessionDoesNotExist() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameSessionId missingId = GameSessionId.create();

        // Act + Assert
        assertThatThrownBy(() -> gameSessionService.getGameSession(missingId, playerId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getLobbyId_delegatesToLobbyService() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameSession session = persistSessionWithPlayer(playerId);

        LobbyId lobbyId = LobbyId.create();
        when(lobbyService.getLobbyIdByGameSessionId(session.getId())).thenReturn(lobbyId);

        // Act
        LobbyId result = gameSessionService.getLobbyId(session.getId());

        // Assert
        assertThat(result).isEqualTo(lobbyId);
        verify(lobbyService).getLobbyIdByGameSessionId(session.getId());
        verifyNoMoreInteractions(lobbyService);
    }

    private GameSession persistSessionWithPlayer(PlayerId playerId) {
        Game game = Game.create(
                "Tic Tac Toe", "3x3 game", "strategy", 2, 2,
                "http://game/imageUrl", "http://game/url",
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"))
        );
        gameRepository.save(game);

        Lobby lobby = Lobby.create(game);
        lobby.addHost(playerId, "user-" + playerId.toString());
        lobby.startSession();

        lobbyRepository.save(lobby);

        entityManager.flush();
        entityManager.clear();

        return lobby.getGameSessions().getLast();
    }
}
