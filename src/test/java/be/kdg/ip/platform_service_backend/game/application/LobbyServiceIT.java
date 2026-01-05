package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.PlayerIsNotHostException;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameSessionEndedEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.StartGameSessionPublisher;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics.GameSessionEndedPublisher;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics.GameSessionStartedPublisher;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.UserContext;
import be.kdg.ip.platform_service_backend.user.application.PlayerService;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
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
import java.time.LocalDate;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@Testcontainers
@SpringBootTest
@Transactional
class LobbyServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @Autowired
    LobbyService lobbyService;

    @Autowired
    PlayerService playerService;

    @Autowired
    UserContext userContext;

    @Autowired
    LobbyRepository lobbyRepository;

    @Autowired
    PlayerRepository playerRepository;

    @Autowired
    GameRepository gameRepository;

    @Autowired
    EntityManager entityManager;

    @MockitoBean
    StartGameSessionPublisher startGameSessionPublisher;

    @MockitoBean
    GameSessionStartedPublisher gameSessionStartedPublisher;

    @MockitoBean
    GameSessionEndedPublisher gameSessionEndedPublisher;

    private static final Money VALID_PRICE =
            new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"));

    @Test
    void create_persistsLobby_withHost() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");

        // Act
        Lobby lobby = lobbyService.create(game.getId(), host, "host");

        // Assert
        flushAndClear();
        Lobby reloaded = lobbyRepository.findById(lobby.getId()).orElseThrow();

        assertThat(reloaded.isPlayerInLobby(host)).isTrue();
        assertThat(reloaded.getHost().getPlayerId()).isEqualTo(host);
    }

    @Test
    void join_persistsNewPlayer() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Lobby lobby = lobbyService.create(game.getId(), host, "host");
        lobbyService.openMatchmaking(lobby.getId(), host);

        PlayerId joiner = registerPlayerAndPurchase(game, "joiner");

        // Act
        lobbyService.join(lobby.getId(), joiner, "joiner");

        // Assert
        flushAndClear();
        Lobby reloaded = lobbyRepository.findById(lobby.getId()).orElseThrow();
        assertThat(reloaded.isPlayerInLobby(joiner)).isTrue();
    }

    @Test
    void leave_removesPlayer() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Lobby lobby = lobbyService.create(game.getId(), host, "host");
        lobbyService.openMatchmaking(lobby.getId(), host);

        PlayerId player = registerPlayerAndPurchase(game, "player");
        lobbyService.join(lobby.getId(), player, "player");
        flushAndClear();

        // Act
        lobbyService.leave(lobby.getId(), player);
        flushAndClear();

        // Assert
        Lobby reloaded = lobbyRepository.findById(lobby.getId()).orElseThrow();
        assertThat(reloaded.isPlayerInLobby(player)).isFalse();
        assertThat(reloaded.isPlayerInLobby(host)).isTrue();
        assertThat(reloaded.getLobbyPlayers()).hasSize(1);
    }

    @Test
    void openAndCloseMatchmaking_persistsFlag_hostOnly() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Lobby lobby = lobbyService.create(game.getId(), host, "host");

        PlayerId notHost = registerPlayerAndPurchase(game, "notHost");

        assertThatThrownBy(() -> lobbyService.openMatchmaking(lobby.getId(), notHost))
                .isInstanceOf(PlayerIsNotHostException.class);

        // Act
        lobbyService.openMatchmaking(lobby.getId(), host);

        // Assert
        flushAndClear();
        Lobby opened = lobbyRepository.findById(lobby.getId()).orElseThrow();
        assertThat(opened.isMatchmakingOpen()).isTrue();

        // Act
        lobbyService.closeMatchmaking(lobby.getId(), host);

        // Assert
        flushAndClear();
        Lobby closed = lobbyRepository.findById(lobby.getId()).orElseThrow();
        assertThat(closed.isMatchmakingOpen()).isFalse();
    }

    @Test
    void startGameSession_persistsSession_andPublishesTicTacToe() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        playerRepository.save(player);
        Lobby lobby = lobbyService.create(game.getId(), host, "host");

        // Act
        lobbyService.startGameSession(lobby.getId(), host);

        // Assert
        verify(startGameSessionPublisher, times(1)).publishStartTicTacToe(any());
        verify(gameSessionStartedPublisher, times(1)).publishGameSessionStartedEvent(any());
        verify(startGameSessionPublisher, never()).publishStartBlokus(any());

        // Assert
        flushAndClear();
        Lobby reloaded = lobbyRepository.findById(lobby.getId()).orElseThrow();
        assertThat(reloaded.isSessionInProgress()).isTrue();
        assertThat(reloaded.getGameSessions()).isNotEmpty();
    }

    @Test
    void startGameSession_publishesBlokus() {
        // Arrange
        Game game = persistGame("Blokus");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        playerRepository.save(player);
        Lobby lobby = lobbyService.create(game.getId(), host, "host");

        // Act
        lobbyService.startGameSession(lobby.getId(), host);

        // Assert
        verify(gameSessionStartedPublisher, times(1)).publishGameSessionStartedEvent(any());
        verify(startGameSessionPublisher, times(1)).publishStartBlokus(any());
        verify(startGameSessionPublisher, never()).publishStartTicTacToe(any());
    }

    @Test
    void endGameSession_marksLastSessionEnded_andStatusBackToLobby() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        playerRepository.save(player);
        Lobby lobby = lobbyService.create(game.getId(), host, "host");

        lobbyService.startGameSession(lobby.getId(), host);
        flushAndClear();

        Lobby inProgress = lobbyRepository.findById(lobby.getId()).orElseThrow();
        GameSession last = inProgress.getGameSessions().getLast();
        GameSessionId sessionId = last.getId();

        PlayerId winner = PlayerId.create();
        GameSessionEndedEvent endedEvent = new GameSessionEndedEvent(sessionId.id(), winner.id().toString(), false);

        // Act
        lobbyService.endGameSession(endedEvent);

        // Assert
        verify(gameSessionEndedPublisher, times(1)).publishGameSessionEndedEvent(any());
        flushAndClear();
        Lobby after = lobbyRepository.findById(lobby.getId()).orElseThrow();
        GameSession ended = after.getGameSessions().getLast();

        assertThat(ended.isEnded()).isTrue();
        assertThat(after.isSessionInProgress()).isFalse();
    }

    @Test
    void getLobbyIdByGameSessionId_returnsLobbyId() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Player player = new Player(
                host, "Jip", "jip@example.com", "Jipp", "Perera",
                LocalDate.now(), Country.SRI_LANKA, Gender.MALE, LibraryId.create()
        );
        playerRepository.save(player);
        Lobby lobby = lobbyService.create(game.getId(), host, "host");

        lobbyService.startGameSession(lobby.getId(), host);
        flushAndClear();

        Lobby reloaded = lobbyRepository.findById(lobby.getId()).orElseThrow();
        GameSessionId sessionId = reloaded.getGameSessions().getLast().getId();

        // Act
        LobbyId lobbyId = lobbyService.getLobbyIdByGameSessionId(sessionId);

        // Assert
        assertThat(lobbyId).isEqualTo(lobby.getId());
    }

    @Test
    void findActiveLobby_returnsLobbyId_whenPlayerHostsActiveLobby() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");

        Lobby lobby = lobbyService.create(game.getId(), host, "host");
        flushAndClear();

        // Act
        LobbyId found = lobbyService.findActiveLobby(host);

        // Assert
        assertThat(found).isEqualTo(lobby.getId());
    }

    @Test
    void findActiveLobby_returnsLobbyId_whenPlayerJoinedActiveLobby() {
        // Arrange
        Game game = persistGame("Tic Tac Toe");
        PlayerId host = registerPlayerAndPurchase(game, "host");
        Lobby lobby = lobbyService.create(game.getId(), host, "host");
        lobbyService.openMatchmaking(lobby.getId(), host);

        PlayerId joiner = registerPlayerAndPurchase(game, "joiner");
        lobbyService.join(lobby.getId(), joiner, "joiner");
        flushAndClear();

        // Act
        LobbyId found = lobbyService.findActiveLobby(joiner);

        // Assert
        assertThat(found).isEqualTo(lobby.getId());
    }

    @Test
    void findActiveLobby_returnsNull_whenPlayerHasNoActiveLobby() {
        // Arrange
        PlayerId playerId = PlayerId.create();

        // Act
        LobbyId found = lobbyService.findActiveLobby(playerId);

        // Assert
        assertThat(found).isNull();
    }

    @Test
    void findActiveLobby_returnsCorrectLobby_whenMultipleLobbiesExist() {
        // Arrange
        Game game1 = persistGame("Tic Tac Toe A");
        Game game2 = persistGame("Tic Tac Toe B");

        PlayerId host1 = registerPlayerAndPurchase(game1, "host1");
        lobbyService.create(game1.getId(), host1, "host1");

        PlayerId host2 = registerPlayerAndPurchase(game2, "host2");
        Lobby targetLobby = lobbyService.create(game2.getId(), host2, "host2");
        lobbyService.openMatchmaking(targetLobby.getId(), host2);

        PlayerId target = registerPlayerAndPurchase(game2, "player");
        lobbyService.join(targetLobby.getId(), target, "target");
        flushAndClear();

        // Act
        LobbyId found = lobbyService.findActiveLobby(target);

        // Assert
        assertThat(found).isEqualTo(targetLobby.getId());
    }

    private PlayerId registerPlayerAndPurchase(Game game, String baseUsername) {
        PlayerId playerId = PlayerId.create();

        String username = baseUsername + "-" + playerId.id().toString().substring(0, 8);
        playerService.registerPlayerFromKeycloak(
                playerId,
                username,
                username + "@test.local",
                "First",
                "Last"
        );

        userContext.addGameToPlayer(playerId, game.getId());

        return playerId;
    }

    private Game persistGame(String name) {
        Game game = Game.create(
                name,
                "desc",
                "strategy",
                2,
                4,
                "http://image",
                "http://game/url",
                VALID_PRICE
        );

        gameRepository.save(game);
        flushAndClear();
        return game;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
