package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.exceptions.GameNotActiveException;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.*;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameSessionEndedEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.StartGameSessionEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.StartGameSessionPublisher;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics.GameSessionEndedPublisher;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics.GameSessionStartedPublisher;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.user.UserContext;
import be.kdg.ip.platform_service_backend.user.application.PlayerService;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class LobbyServiceTest {

    private LobbyRepository lobbyRepository;
    private GameService gameService;
    private PlayerService playerService;
    private StartGameSessionPublisher startGameSessionPublisher;
    private PlayerRepository playerRepository;
    private LobbyService lobbyService;

    @BeforeEach
    void setUp() {
        lobbyRepository = mock(LobbyRepository.class);
        gameService = mock(GameService.class);
        playerService = mock(PlayerService.class);
        UserContext userContext = mock(UserContext.class);
        startGameSessionPublisher = mock(StartGameSessionPublisher.class);
        GameSessionStartedPublisher gameSessionStartedPublisher = mock(GameSessionStartedPublisher.class);
        GameSessionEndedPublisher gameSessionEndedPublisher = mock(GameSessionEndedPublisher.class);
        playerRepository = mock(PlayerRepository.class);

        lobbyService = new LobbyService(
                lobbyRepository,
                gameService,
                playerService,
                userContext,
                startGameSessionPublisher,
                gameSessionStartedPublisher,
                gameSessionEndedPublisher
        );
    }

    /*
     * findById()
     * */

    @Test
    void findById_returnsLobby_whenPlayerIsInLobby() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        Lobby lobby = lobbyWithHost(playerId, "host");

        LobbyId lobbyId = lobby.getId();
        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        // Act
        Lobby found = lobbyService.findById(lobbyId, playerId);

        // Assert
        assertThat(found).isSameAs(lobby);
        verify(lobbyRepository).findById(lobbyId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void findById_throws_whenLobbyNotFound() {
        // Arrange
        LobbyId lobbyId = mock(LobbyId.class);
        NotFoundException notFound = new NotFoundException("Lobby not found");

        when(lobbyId.notFound()).thenReturn(notFound);
        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.findById(lobbyId, PlayerId.create()))
                .isSameAs(notFound);

        verify(lobbyRepository).findById(lobbyId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void findById_throws_whenPlayerNotInLobby() {
        // Arrange
        PlayerId host = PlayerId.create();
        PlayerId outsider = PlayerId.create();

        Lobby lobby = lobbyWithHost(host, "host");
        LobbyId lobbyId = lobby.getId();

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.findById(lobbyId, outsider))
                .isInstanceOf(PlayerIsNotInLobbyException.class);

        verify(lobbyRepository).findById(lobbyId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * create()
     * */

    @Test
    void create_throws_whenPlayerAlreadyInActiveLobby() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        when(lobbyRepository.isPlayerInActiveLobby(playerId)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.create(GameId.create(), playerId, "u"))
                .isInstanceOf(PlayerAlreadyInActiveLobbyException.class);

        verify(lobbyRepository).isPlayerInActiveLobby(playerId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void create_throws_whenGameNotActive() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameId gameId = GameId.create();

        when(lobbyRepository.isPlayerInActiveLobby(playerId)).thenReturn(false);

        Game inactiveGame = mock(Game.class);
        when(gameService.findById(gameId)).thenReturn(inactiveGame);
        when(inactiveGame.isActive()).thenReturn(false);

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.create(gameId, playerId, "u"))
                .isInstanceOf(GameNotActiveException.class);

        verify(lobbyRepository).isPlayerInActiveLobby(playerId);
        verify(gameService).findById(gameId);
        verify(inactiveGame).isActive();
        verifyNoMoreInteractions(lobbyRepository, gameService, inactiveGame);
        verifyNoInteractions(startGameSessionPublisher);
    }

    @Test
    void create_savesLobby_withHost_whenOk() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        GameId gameId = GameId.create();

        when(lobbyRepository.isPlayerInActiveLobby(playerId)).thenReturn(false);

        Game activeGame = mock(Game.class);
        when(gameService.findById(gameId)).thenReturn(activeGame);
        when(activeGame.isActive()).thenReturn(true);

        // Act
        Lobby created = lobbyService.create(gameId, playerId, "host");

        // Assert
        assertThat(created).isNotNull();
        assertThat(created.isPlayerInLobby(playerId)).isTrue();
        assertThat(created.getHost().getPlayerId()).isEqualTo(playerId);

        verify(lobbyRepository).isPlayerInActiveLobby(playerId);
        verify(gameService).findById(gameId);

        ArgumentCaptor<Lobby> captor = ArgumentCaptor.forClass(Lobby.class);
        verify(lobbyRepository).save(captor.capture());

        Lobby saved = captor.getValue();
        assertThat(saved.isPlayerInLobby(playerId)).isTrue();
        assertThat(saved.getHost().getPlayerId()).isEqualTo(playerId);

        verifyNoMoreInteractions(lobbyRepository, gameService);
        verifyNoInteractions(startGameSessionPublisher);
    }

    /*
     * findById()
     * */

    @Test
    void join_throws_whenPlayerAlreadyInActiveLobby() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        when(lobbyRepository.isPlayerInActiveLobby(playerId)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.join(LobbyId.create(), playerId, "u"))
                .isInstanceOf(PlayerAlreadyInActiveLobbyException.class);

        verify(lobbyRepository).isPlayerInActiveLobby(playerId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void join_throws_whenPlayerAlreadyInLobby() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        Lobby lobby = lobbyWithHost(playerId, "u");

        when(lobbyRepository.isPlayerInActiveLobby(playerId)).thenReturn(false);
        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.join(lobby.getId(), playerId, "u"))
                .isInstanceOf(PlayerInLobbyException.class);

        verify(lobbyRepository).isPlayerInActiveLobby(playerId);
        verify(lobbyRepository).findById(lobby.getId());
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void join_throws_whenSessionInProgress() {
        // Arrange
        PlayerId host = PlayerId.create();
        PlayerId joiner = PlayerId.create();

        Lobby lobby = lobbyWithHost(host, "host");
        lobby.openMatchmaking();
        lobby.startSession();

        when(lobbyRepository.isPlayerInActiveLobby(joiner)).thenReturn(false);
        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.join(lobby.getId(), joiner, "joiner"))
                .isInstanceOf(LobbyInProgressException.class);

        verify(lobbyRepository).isPlayerInActiveLobby(joiner);
        verify(lobbyRepository).findById(lobby.getId());
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void join_addsPlayer_andSaves_whenOk() {
        // Arrange
        PlayerId host = PlayerId.create();
        PlayerId joiner = PlayerId.create();

        Lobby lobby = lobbyWithHost(host, "host");
        lobby.openMatchmaking();

        when(lobbyRepository.isPlayerInActiveLobby(joiner)).thenReturn(false);
        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act
        Lobby result = lobbyService.join(lobby.getId(), joiner, "joiner");

        // Assert
        assertThat(result.isPlayerInLobby(joiner)).isTrue();

        verify(lobbyRepository).isPlayerInActiveLobby(joiner);
        verify(lobbyRepository).findById(lobby.getId());
        verify(lobbyRepository).save(lobby);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * leave()
     * */

    @Test
    void leave_throws_whenPlayerNotInLobby() {
        // Arrange
        PlayerId host = PlayerId.create();
        PlayerId outsider = PlayerId.create();

        Lobby lobby = lobbyWithHost(host, "host");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.leave(lobby.getId(), outsider))
                .isInstanceOf(PlayerIsNotInLobbyException.class);

        verify(lobbyRepository).findById(lobby.getId());
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void leave_removesPlayer_andSaves_whenOk() {
        // Arrange
        PlayerId host = PlayerId.create();
        PlayerId player = PlayerId.create();

        Lobby lobby = lobbyWithHost(host, "host");
        lobby.addPlayer(player, "p");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act
        Lobby result = lobbyService.leave(lobby.getId(), player);

        // Assert
        assertThat(result.isPlayerInLobby(player)).isFalse();

        verify(lobbyRepository).findById(lobby.getId());
        verify(lobbyRepository).save(lobby);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * openMatchmaking()
     * */

    @Test
    void openMatchmaking_throws_whenNotHost() {
        // Arrange
        PlayerId host = PlayerId.create();
        PlayerId notHost = PlayerId.create();
        Lobby lobby = lobbyWithHost(host, "host");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.openMatchmaking(lobby.getId(), notHost))
                .isInstanceOf(PlayerIsNotHostException.class);

        verify(lobbyRepository).findById(lobby.getId());
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void openMatchmaking_setsFlag_andSaves_whenHost() {
        // Arrange
        PlayerId host = PlayerId.create();
        Lobby lobby = lobbyWithHost(host, "host");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act
        Lobby result = lobbyService.openMatchmaking(lobby.getId(), host);

        // Assert
        assertThat(result.isMatchmakingOpen()).isTrue();

        verify(lobbyRepository).findById(lobby.getId());
        verify(lobbyRepository).save(lobby);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * closeMatchmaking()
     * */

    @Test
    void closeMatchmaking_setsFlag_andSaves_whenHost() {
        // Arrange
        PlayerId host = PlayerId.create();
        Lobby lobby = lobbyWithHost(host, "host");
        lobby.openMatchmaking();

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act
        Lobby result = lobbyService.closeMatchmaking(lobby.getId(), host);

        // Assert
        assertThat(result.isMatchmakingOpen()).isFalse();

        verify(lobbyRepository).findById(lobby.getId());
        verify(lobbyRepository).save(lobby);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * startGameSession()
     * */

    @Test
    void startGameSession_throws_whenNotHost() {
        // Arrange
        PlayerId host = PlayerId.create();
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        playerRepository.save(player);
        PlayerId notHost = PlayerId.create();

        Game game = mock(Game.class);
        when(game.getName()).thenReturn("Tic Tac Toe");
        when(game.getUrl()).thenReturn("http://ttt/");

        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, "host");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.startGameSession(lobby.getId(), notHost))
                .isInstanceOf(PlayerIsNotHostException.class);

        verify(lobbyRepository).findById(lobby.getId());
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void startGameSession_publishesTicTacToe_whenGameNameMatches() {
        // Arrange
        PlayerId host = PlayerId.create();
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        when(playerService.findById(host)).thenReturn(player);

        Game game = mock(Game.class);
        when(game.getName()).thenReturn("Tic Tac Toe");
        when(game.getUrl()).thenReturn("http://ttt/");
        when(game.getMaxPlayers()).thenReturn(4);
        when(game.getId()).thenReturn(GameId.create());
        when(game.getCategory()).thenReturn("strategy");

        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, "host");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act
        lobbyService.startGameSession(lobby.getId(), host);

        // Assert
        verify(lobbyRepository).findById(lobby.getId());
        verify(lobbyRepository).save(lobby);

        ArgumentCaptor<StartGameSessionEvent> eventCaptor = ArgumentCaptor.forClass(StartGameSessionEvent.class);
        verify(startGameSessionPublisher).publishStartTicTacToe(eventCaptor.capture());
        verify(startGameSessionPublisher, never()).publishStartBlokus(any());

        StartGameSessionEvent event = eventCaptor.getValue();
        assertThat(event).isNotNull();

        verify(playerService).findById(host);

        verifyNoMoreInteractions(lobbyRepository, startGameSessionPublisher);
        verifyNoInteractions(gameService);
    }

    @Test
    void startGameSession_publishesBlokus_whenGameNameMatches() {
        // Arrange
        PlayerId host = PlayerId.create();
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        when(playerService.findById(host)).thenReturn(player);

        Game game = mock(Game.class);
        when(game.getName()).thenReturn("Blokus");
        when(game.getUrl()).thenReturn("http://blokus/");
        when(game.getMaxPlayers()).thenReturn(4);
        when(game.getId()).thenReturn(GameId.create());
        when(game.getCategory()).thenReturn("strategy");

        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, "host");

        when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));

        // Act
        lobbyService.startGameSession(lobby.getId(), host);

        // Assert
        verify(lobbyRepository).findById(lobby.getId());
        verify(lobbyRepository).save(lobby);

        verify(startGameSessionPublisher).publishStartBlokus(any(StartGameSessionEvent.class));
        verify(startGameSessionPublisher, never()).publishStartTicTacToe(any());

        verify(playerService).findById(host);

        verifyNoMoreInteractions(lobbyRepository, startGameSessionPublisher);
        verifyNoInteractions(gameService);
    }

    /*
     * endGameSession()
     * */

    @Test
    void endGameSession_endsLastSession_andSavesLobby_whenWinnerProvided() {
        // Arrange
        PlayerId host = PlayerId.create();
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        when(playerService.findById(host)).thenReturn(player);

        Game game = mock(Game.class);
        when(game.getUrl()).thenReturn("http://ttt/");
        when(game.getMaxPlayers()).thenReturn(4);
        when(game.getId()).thenReturn(GameId.create());
        when(game.getName()).thenReturn("Tic Tac Toe");
        when(game.getCategory()).thenReturn("strategy");


        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, "host");
        GameSession session = lobby.startSession();

        GameSessionId sessionId = session.getId();

        when(lobbyRepository.findByGameSessionId(sessionId)).thenReturn(Optional.of(lobby));

        PlayerId playerId = PlayerId.create();
        GameSessionEndedEvent event = new GameSessionEndedEvent(sessionId.id(), playerId.id().toString(), false);

        // Act
        lobbyService.endGameSession(event);

        // Assert
        assertThat(lobby.getGameSessions().getLast().isEnded()).isTrue();
        assertThat(lobby.isSessionInProgress()).isFalse();

        verify(lobbyRepository).findByGameSessionId(sessionId);
        verify(lobbyRepository).save(lobby);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void endGameSession_endsLastSession_asDraw_whenDrawTrue() {
        // Arrange
        PlayerId host = PlayerId.create();
        Player hostPlayer = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create());
        when(playerService.findById(host)).thenReturn(hostPlayer);

        Game game = mock(Game.class);
        when(game.getUrl()).thenReturn("http://ttt/");
        when(game.getMaxPlayers()).thenReturn(4);
        when(game.getId()).thenReturn(GameId.create());
        when(game.getName()).thenReturn("Tic Tac Toe");
        when(game.getCategory()).thenReturn("strategy");


        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, "host");
        GameSession session = lobby.startSession();
        GameSessionId sessionId = session.getId();

        when(lobbyRepository.findByGameSessionId(sessionId)).thenReturn(Optional.of(lobby));

        PlayerId playerId = PlayerId.create();
        GameSessionEndedEvent event = new GameSessionEndedEvent(sessionId.id(), playerId.id().toString(), true);

        // Act
        lobbyService.endGameSession(event);

        // Assert
        assertThat(lobby.getGameSessions().getLast().isEnded()).isTrue();
        assertThat(lobby.getGameSessions().getLast().getWinner()).isNull();

        verify(lobbyRepository).findByGameSessionId(sessionId);
        verify(lobbyRepository).save(lobby);
        verify(playerService).findById(host);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * getLobbyIdByGameSessionId()
     * */

    @Test
    void getLobbyIdByGameSessionId_returnsLobbyId_whenFound() {
        // Arrange
        PlayerId host = PlayerId.create();
        Game game = mock(Game.class);

        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, "host");

        GameSessionId sessionId = GameSessionId.create();
        when(lobbyRepository.findByGameSessionId(sessionId)).thenReturn(Optional.of(lobby));

        // Act
        LobbyId lobbyId = lobbyService.getLobbyIdByGameSessionId(sessionId);

        // Assert
        assertThat(lobbyId).isEqualTo(lobby.getId());
        verify(lobbyRepository).findByGameSessionId(sessionId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    @Test
    void getLobbyIdByGameSessionId_throws_whenNotFound() {
        // Arrange
        GameSessionId sessionId = mock(GameSessionId.class);
        NotFoundException notFound = new NotFoundException("not found");

        when(sessionId.notFound()).thenReturn(notFound);
        when(lobbyRepository.findByGameSessionId(sessionId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> lobbyService.getLobbyIdByGameSessionId(sessionId))
                .isSameAs(notFound);

        verify(lobbyRepository).findByGameSessionId(sessionId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher);
    }

    /*
     * findActiveLobby()
     * */

    @Test
    void findActiveLobby_delegatesToRepository_andReturnsLobbyId_whenFound() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        LobbyId lobbyId = LobbyId.create();

        when(lobbyRepository.findActiveLobbyForPlayer(playerId)).thenReturn(lobbyId);

        // Act
        LobbyId result = lobbyService.findActiveLobby(playerId);

        // Assert
        assertThat(result).isEqualTo(lobbyId);

        verify(lobbyRepository).findActiveLobbyForPlayer(playerId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher, playerService);
    }

    @Test
    void findActiveLobby_delegatesToRepository_andReturnsNull_whenNotFound() {
        // Arrange
        PlayerId playerId = PlayerId.create();

        when(lobbyRepository.findActiveLobbyForPlayer(playerId)).thenReturn(null);

        // Act
        LobbyId result = lobbyService.findActiveLobby(playerId);

        // Assert
        assertThat(result).isNull();

        verify(lobbyRepository).findActiveLobbyForPlayer(playerId);
        verifyNoMoreInteractions(lobbyRepository);
        verifyNoInteractions(gameService, startGameSessionPublisher, playerService);
    }

    /*
     * helper methods
     * */

    private static Lobby lobbyWithHost(PlayerId host, String username) {
        Game game = mock(Game.class);
        when(game.getMaxPlayers()).thenReturn(4);
        when(game.getUrl()).thenReturn("http://game/");
        when(game.getName()).thenReturn("Tic Tac Toe");
        when(game.getId()).thenReturn(GameId.create());
        when(game.getCategory()).thenReturn("strategy");
        return lobbyWithHost(game, host, username);
    }

    private static Lobby lobbyWithHost(Game game, PlayerId host, String username) {
        Lobby lobby = Lobby.create(game);
        lobby.addHost(host, username);
        return lobby;
    }
}
