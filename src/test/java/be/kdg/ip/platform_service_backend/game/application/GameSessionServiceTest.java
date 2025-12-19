package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.PlayerIsNotInLobbyException;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionRepository;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class GameSessionServiceTest {

    private GameSessionRepository gameSessionRepository;
    private LobbyService lobbyService;
    private GameSessionService gameSessionService;

    @BeforeEach
    void setUp() {
        gameSessionRepository = mock(GameSessionRepository.class);
        lobbyService = mock(LobbyService.class);
        gameSessionService = new GameSessionService(gameSessionRepository, lobbyService);
    }

    @Test
    void getGameSession_returnsSession_whenPlayerIsInSession() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameSessionId sessionId = GameSessionId.create();

        GameSession session = GameSession.create(
                List.of(new GameSessionPlayer(playerId, "user")),
                "http://url/game/"
        );

        when(gameSessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // Act
        GameSession result = gameSessionService.getGameSession(sessionId, playerId);

        // Assert
        assertThat(result).isSameAs(session);
        verify(gameSessionRepository).findById(sessionId);
        verifyNoInteractions(lobbyService);
        verifyNoMoreInteractions(gameSessionRepository);
    }

    @Test
    void getGameSession_throws_whenPlayerIsNotInSession() {
        // Arrange
        PlayerId inSession = PlayerId.create();
        PlayerId notInSession = PlayerId.create();
        GameSessionId sessionId = GameSessionId.create();

        GameSession session = GameSession.create(
                List.of(new GameSessionPlayer(inSession, "user")),
                "http://url/game/"
        );

        when(gameSessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // Act + Assert
        assertThatThrownBy(() -> gameSessionService.getGameSession(sessionId, notInSession))
                .isInstanceOf(PlayerIsNotInLobbyException.class);

        verify(gameSessionRepository).findById(sessionId);
        verifyNoInteractions(lobbyService);
        verifyNoMoreInteractions(gameSessionRepository);
    }

    @Test
    void getGameSession_throws_notFoundException_whenSessionDoesNotExist() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameSessionId sessionId = mock(GameSessionId.class);

        NotFoundException notFound = new NotFoundException("GameSession not found");
        when(sessionId.notFound()).thenReturn(notFound);

        when(gameSessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> gameSessionService.getGameSession(sessionId, playerId))
                .isSameAs(notFound);

        verify(gameSessionRepository).findById(sessionId);
        verifyNoInteractions(lobbyService);
        verifyNoMoreInteractions(gameSessionRepository);
    }

    @Test
    void getLobbyId_delegatesToLobbyService() {
        // Arrange
        GameSessionId sessionId = GameSessionId.create();
        LobbyId lobbyId = LobbyId.create();

        when(lobbyService.getLobbyIdByGameSessionId(sessionId)).thenReturn(lobbyId);

        // Act
        LobbyId result = gameSessionService.getLobbyId(sessionId);

        // Assert
        assertThat(result).isEqualTo(lobbyId);
        verify(lobbyService).getLobbyIdByGameSessionId(sessionId);
        verifyNoInteractions(gameSessionRepository);
        verifyNoMoreInteractions(lobbyService);
    }
}
