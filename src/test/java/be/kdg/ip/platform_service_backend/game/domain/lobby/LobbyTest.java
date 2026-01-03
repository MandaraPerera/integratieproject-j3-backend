package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.LobbyAlreadyHasHostException;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.LobbySizeLimitReachedException;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LobbyTest {

    @Test
    void create_initializesLobbyDefaults() {
        Game game = gameWith(4);

        Lobby lobby = Lobby.create(game);

        assertThat(lobby.getId()).isNotNull();
        assertThat(lobby.getStartedAt()).isNotNull();
        assertThat(lobby.getEndedAt()).isNull();
        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.IN_LOBBY);
        assertThat(lobby.isMatchmakingOpen()).isFalse();
        assertThat(lobby.getGame()).isSameAs(game);
        assertThat(lobby.getLobbyPlayers()).isEmpty();
        assertThat(lobby.getGameSessions()).isEmpty();
    }

    @Test
    void addHost_addsHost_andGetHostReturnsIt() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId hostId = PlayerId.create();

        lobby.addHost(hostId, "host");

        assertThat(lobby.getLobbyPlayers()).hasSize(1);
        assertThat(lobby.getHost().getPlayerId()).isEqualTo(hostId);
        assertThat(lobby.isNotHost(hostId)).isFalse();
    }

    @Test
    void addHost_throws_whenHostAlreadyExists() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        lobby.addHost(PlayerId.create(), "host1");

        assertThatThrownBy(() -> lobby.addHost(PlayerId.create(), "host2"))
                .isInstanceOf(LobbyAlreadyHasHostException.class);
    }

    @Test
    void addPlayer_addsPlayer_whenBelowMax() {
        Game game = gameWith(3);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        PlayerId p1 = PlayerId.create();

        lobby.addHost(host, "host");
        lobby.addPlayer(p1, "p1");

        assertThat(lobby.getLobbyPlayers()).hasSize(2);
        assertThat(lobby.isPlayerInLobby(p1)).isTrue();
        assertThat(lobby.isNotHost(p1)).isTrue();
    }

    @Test
    void addPlayer_throws_whenMaxPlayersReached() {
        Game game = gameWith(2);
        Lobby lobby = Lobby.create(game);

        lobby.addHost(PlayerId.create(), "host");
        lobby.addPlayer(PlayerId.create(), "p1");

        assertThatThrownBy(() -> lobby.addPlayer(PlayerId.create(), "p2"))
                .isInstanceOf(LobbySizeLimitReachedException.class);
    }

    @Test
    void removePlayer_whenLastPlayerRemoved_endsLobby() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        lobby.addHost(host, "host");

        lobby.openMatchmaking();
        lobby.removePlayer(host);

        assertThat(lobby.getLobbyPlayers()).isEmpty();
        assertThat(lobby.isLobbyEnded()).isTrue();
        assertThat(lobby.getEndedAt()).isNotNull();
        assertThat(lobby.isMatchmakingOpen()).isFalse();
    }

    @Test
    void removePlayer_whenNonHostRemoved_keepsHost() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        PlayerId p1 = PlayerId.create();

        lobby.addHost(host, "host");
        lobby.addPlayer(p1, "p1");

        lobby.removePlayer(p1);

        assertThat(lobby.getLobbyPlayers()).hasSize(1);
        assertThat(lobby.getHost().getPlayerId()).isEqualTo(host);
        assertThat(lobby.isPlayerInLobby(p1)).isFalse();
        assertThat(lobby.isLobbyEnded()).isFalse();
    }

    @Test
    void removePlayer_whenHostRemoved_promotesOneRemainingToHost() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        PlayerId p1 = PlayerId.create();
        PlayerId p2 = PlayerId.create();

        lobby.addHost(host, "host");
        lobby.addPlayer(p1, "p1");
        lobby.addPlayer(p2, "p2");

        lobby.removePlayer(host);

        assertThat(lobby.getLobbyPlayers()).hasSize(2);
        assertThat(lobby.isPlayerInLobby(host)).isFalse();

        long hostCount = lobby.getLobbyPlayers().stream().filter(LobbyPlayer::isHost).count();
        assertThat(hostCount).isEqualTo(1);

        PlayerId newHost = lobby.getHost().getPlayerId();
        assertThat(Set.of(p1, p2)).contains(newHost);
        assertThat(lobby.isNotHost(newHost)).isFalse();
    }

    @Test
    void openAndCloseMatchmaking_togglesFlag() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        lobby.openMatchmaking();
        assertThat(lobby.isMatchmakingOpen()).isTrue();

        lobby.closeMatchmaking();
        assertThat(lobby.isMatchmakingOpen()).isFalse();
    }

    @Test
    void startSession_addsSession_andSetsStatusInProgress() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        lobby.addHost(host, "host");

        GameSession session = lobby.startSession();

        assertThat(session).isNotNull();
        assertThat(lobby.getGameSessions()).hasSize(1);
        assertThat(lobby.getGameSessions().getLast()).isSameAs(session);
        assertThat(lobby.isSessionInProgress()).isTrue();
        assertThat(session.getGameUrl()).startsWith("http://game/");
    }

    @Test
    void endSession_endsLastSession_andSetsStatusBackToLobby() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        lobby.addHost(host, "host");
        lobby.startSession();

        PlayerId winner = PlayerId.create();
        lobby.endSession(winner.id().toString());

        GameSession ended = lobby.getGameSessions().getLast();

        assertThat(ended.isEnded()).isTrue();
        assertThat(ended.getWinner()).isEqualTo(winner.id().toString());
        assertThat(lobby.isSessionInProgress()).isFalse();
        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.IN_LOBBY);
    }

    @Test
    void isPlayerInLobby_returnsTrueOnlyForPresentPlayers() {
        Game game = gameWith(4);
        Lobby lobby = Lobby.create(game);

        PlayerId host = PlayerId.create();
        PlayerId outsider = PlayerId.create();

        lobby.addHost(host, "host");

        assertThat(lobby.isPlayerInLobby(host)).isTrue();
        assertThat(lobby.isPlayerInLobby(outsider)).isFalse();
    }

    private static Game gameWith(int maxPlayers) {
        Game game = mock(Game.class);
        when(game.getMaxPlayers()).thenReturn(maxPlayers);
        when(game.getUrl()).thenReturn("http://game/");
        return game;
    }
}
