package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.game.application.LobbyService;
import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LobbyController.class)
@Import(SecurityConfig.class)
class LobbyControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LobbyService lobbyService;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void getLobby_returnsLobbyDto_andUsesPlayerIdFromJwtSubject() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();
        Lobby lobby = sampleLobbyWithHost(playerId);

        when(lobbyService.findById(
                argThat(id -> id.equals(lobby.getId())),
                argThat(pid -> pid.equals(playerId))
        )).thenReturn(lobby);

        // Act + Assert
        mockMvc.perform(get("/api/lobby/{lobbyId}", lobby.getId().id())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString(lobby.getId().id().toString())));

        verify(lobbyService).findById(
                argThat(id -> id.equals(lobby.getId())),
                argThat(pid -> pid.equals(playerId))
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void getJoinableLobbiesForGame_returnsList() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameId gameId = GameId.create();

        Lobby l1 = sampleLobbyWithHost(PlayerId.create());
        Lobby l2 = sampleLobbyWithHost(PlayerId.create());

        when(lobbyService.findJoinableLobbiesForGame(argThat(gid -> gid.equals(gameId))))
                .thenReturn(List.of(l1, l2));

        // Act + Assert
        mockMvc.perform(get("/api/lobby/get-open")
                        .param("gameId", gameId.id().toString())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // Again: no assumptions about response field names
                .andExpect(content().string(containsString(l1.getId().id().toString())))
                .andExpect(content().string(containsString(l2.getId().id().toString())));

        verify(lobbyService).findJoinableLobbiesForGame(argThat(gid -> gid.equals(gameId)));
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void createLobby_returns201_andLocationHeaderContainsCreatedLobbyId() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();
        String username = "alice";

        GameId gameId = GameId.create();
        Lobby created = sampleLobbyWithHost(playerId);

        when(lobbyService.create(
                argThat(gid -> gid.equals(gameId)),
                argThat(pid -> pid.equals(playerId)),
                eq(username)
        )).thenReturn(created);

        String body = """
                {"gameId":"%s"}
                """.formatted(gameId.id());

        // Act + Assert
        mockMvc.perform(post("/api/lobby/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .with(jwt().jwt(j -> j
                                .subject(playerId.id().toString())
                                .claim("preferred_username", username))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        containsString("/api/lobby/" + created.getId().id())))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString(created.getId().id().toString())));

        verify(lobbyService).create(
                argThat(gid -> gid.equals(gameId)),
                argThat(pid -> pid.equals(playerId)),
                eq(username)
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void createLobby_returns400_whenValidationFails() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();

        // Act + Assert (missing gameId)
        mockMvc.perform(post("/api/lobby/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .with(jwt().jwt(j -> j
                                .subject(playerId.id().toString())
                                .claim("preferred_username", "alice"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lobbyService);
    }

    @Test
    void joinLobby_callsService_withPlayerIdAndUsername() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();
        String username = "bob";

        Lobby lobby = sampleLobbyWithHost(playerId);
        LobbyId lobbyId = lobby.getId();

        when(lobbyService.join(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId)),
                eq(username)
        )).thenReturn(lobby);

        // Act + Assert
        mockMvc.perform(post("/api/lobby/{lobbyId}/join", lobbyId.id())
                        .with(jwt().jwt(j -> j
                                .subject(playerId.id().toString())
                                .claim("preferred_username", username))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString(lobbyId.id().toString())));

        verify(lobbyService).join(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId)),
                eq(username)
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void leaveLobby_callsService_withPlayerId() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();

        Lobby lobby = sampleLobbyWithHost(playerId);
        LobbyId lobbyId = lobby.getId();

        when(lobbyService.leave(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        )).thenReturn(lobby);

        // Act + Assert
        mockMvc.perform(post("/api/lobby/{lobbyId}/leave", lobbyId.id())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(lobbyService).leave(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void openMatchmaking_callsService_withPlayerId() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();

        Lobby lobby = sampleLobbyWithHost(playerId);
        LobbyId lobbyId = lobby.getId();

        when(lobbyService.openMatchmaking(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        )).thenReturn(lobby);

        // Act + Assert
        mockMvc.perform(patch("/api/lobby/{lobbyId}/open-matchmaking", lobbyId.id())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(lobbyService).openMatchmaking(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void closeMatchmaking_callsService_withPlayerId() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();

        Lobby lobby = sampleLobbyWithHost(playerId);
        LobbyId lobbyId = lobby.getId();

        when(lobbyService.closeMatchmaking(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        )).thenReturn(lobby);

        // Act + Assert
        mockMvc.perform(patch("/api/lobby/{lobbyId}/close-matchmaking", lobbyId.id())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(lobbyService).closeMatchmaking(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void startSession_callsService_withPlayerId() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();

        Lobby lobby = sampleLobbyWithHost(playerId);
        LobbyId lobbyId = lobby.getId();

        when(lobbyService.startGameSession(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        )).thenReturn(lobby);

        // Act + Assert
        mockMvc.perform(post("/api/lobby/{lobbyId}/start", lobbyId.id())
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(lobbyService).startGameSession(
                argThat(id -> id.equals(lobbyId)),
                argThat(pid -> pid.equals(playerId))
        );
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void getLobby_returns400_whenLobbyIdIsNotUuid() throws Exception {
        mockMvc.perform(get("/api/lobby/{lobbyId}", "not-a-uuid")
                        .with(jwt().jwt(j -> j.subject(PlayerId.create().id().toString()))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lobbyService);
    }

    @Test
    void getActiveLobby_returns204_whenNoActiveLobby() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();

        when(lobbyService.findActiveLobby(argThat(pid -> pid.equals(playerId))))
                .thenReturn(null);

        // Act + Assert
        mockMvc.perform(get("/api/lobby/active")
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(lobbyService).findActiveLobby(argThat(pid -> pid.equals(playerId)));
        verifyNoMoreInteractions(lobbyService);
    }

    @Test
    void getActiveLobby_returnsLobbyIdString_whenActiveLobbyExists() throws Exception {
        // Arrange
        PlayerId playerId = PlayerId.create();
        Lobby lobby = sampleLobbyWithHost(playerId);
        LobbyId lobbyId = lobby.getId();

        when(lobbyService.findActiveLobby(argThat(pid -> pid.equals(playerId))))
                .thenReturn(lobbyId);

        // Act + Assert
        mockMvc.perform(get("/api/lobby/active")
                        .with(jwt().jwt(j -> j.subject(playerId.id().toString()))))
                .andExpect(status().isOk())
                .andExpect(content().string(lobbyId.id().toString()));

        verify(lobbyService).findActiveLobby(argThat(pid -> pid.equals(playerId)));
        verifyNoMoreInteractions(lobbyService);
    }

    private static Lobby sampleLobbyWithHost(PlayerId hostPlayerId) {
        Game game = Game.create(
                "Tic Tac Toe", "desc", "strategy", 2, 4,
                "http://img", "http://url",
                new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR")));
        Lobby lobby = Lobby.create(game);
        lobby.addHost(hostPlayerId, "host");
        return lobby;
    }
}
