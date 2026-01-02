package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.game.application.GameSessionService;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GameSessionController.class)
@Import(SecurityConfig.class)
class GameSessionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    GameSessionService gameSessionService;

    @Test
    void getGameSessionInProgress_returnsResponse_andUsesPlayerIdFromJwtSubject() throws Exception {
        // Arrange
        GameSessionId sessionId = GameSessionId.create();
        PlayerId playerId = PlayerId.create();
        LobbyId lobbyId = LobbyId.create();

        GameSession session = new GameSession(
                sessionId,
                Instant.now(),
                null,
                "http://game/" + sessionId.id(),
                null,
                List.of(
                        new GameSessionPlayer(playerId, "p1"),
                        new GameSessionPlayer(PlayerId.create(), "p2")
                )
        );

        when(gameSessionService.getGameSession(
                argThat(id -> id.id().equals(sessionId.id())),
                argThat(pid -> pid.id().equals(playerId.id()))
        )).thenReturn(session);

        when(gameSessionService.getLobbyId(argThat(id -> id.id().equals(sessionId.id()))))
                .thenReturn(lobbyId);

        // Act + Assert
        mockMvc.perform(get("/api/game-sessions/{gameSessionId}", sessionId.id())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.gameUrl").value(session.getGameUrl()))
                .andExpect(jsonPath("$.lobbyId").value(lobbyId.id().toString()))
                .andExpect(jsonPath("$.ended").value(false))
                .andExpect(jsonPath("$.winner").doesNotExist())
                .andExpect(jsonPath("$.players.length()").value(2))
                .andExpect(jsonPath("$.players[0]").value(playerId.id().toString()));

        verify(gameSessionService).getGameSession(
                argThat(id -> id.id().equals(sessionId.id())),
                argThat(pid -> pid.id().equals(playerId.id()))
        );
        verify(gameSessionService).getLobbyId(argThat(id -> id.id().equals(sessionId.id())));
        verifyNoMoreInteractions(gameSessionService);
    }

    @Test
    void getGameSessionInProgress_includesWinner_whenEndedWithWinner() throws Exception {
        // Arrange
        UUID sessionUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        UUID winnerUuid = UUID.randomUUID();
        UUID lobbyUuid = UUID.randomUUID();

        GameSessionId sessionId = new GameSessionId(sessionUuid);
        PlayerId playerId = new PlayerId(playerUuid);
        PlayerId winnerId = new PlayerId(winnerUuid);
        LobbyId lobbyId = new LobbyId(lobbyUuid);

        GameSession session = new GameSession(
                sessionId,
                Instant.now().minusSeconds(10),
                Instant.now(),
                "http://game/" + sessionUuid,
                winnerId,
                List.of(new GameSessionPlayer(playerId, "p1"))
        );

        when(gameSessionService.getGameSession(any(), any())).thenReturn(session);
        when(gameSessionService.getLobbyId(any())).thenReturn(lobbyId);

        // Act + Assert
        mockMvc.perform(get("/api/game-sessions/{gameSessionId}", sessionUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ended").value(true))
                .andExpect(jsonPath("$.winner").value(winnerUuid.toString()))
                .andExpect(jsonPath("$.players.length()").value(1))
                .andExpect(jsonPath("$.players[0]").value(playerUuid.toString()));
    }

    @Test
    void getGameSessionInProgress_returns400_whenPathVariableNotUuid() throws Exception {
        mockMvc.perform(get("/api/game-sessions/{gameSessionId}", "not-a-uuid")
                        .with(jwt().jwt(j -> j.subject(UUID.randomUUID().toString()))))
                .andExpect(status().isBadRequest());
    }
}
