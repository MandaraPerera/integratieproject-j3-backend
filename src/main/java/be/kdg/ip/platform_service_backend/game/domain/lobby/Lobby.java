package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@AggregateRoot
public class Lobby {

    @Identity
    private final LobbyId id;
    private final Instant startedAt;
    private Instant endedAt;
    private boolean isMatchmakingOpen;
    private final Game game;
    private final List<LobbyPlayer> lobbyPlayers;
    private final List<GameSession> gameSessions;

    public Lobby(LobbyId id, Instant startedAt, Instant endedAt, boolean isMatchmakingOpen, Game game, List<LobbyPlayer> lobbyPlayers, List<GameSession> gameSessions) {
        Assert.notNull(id, "LobbyId cannot be null");
        Assert.notNull(startedAt, "StartedAt cannot be null");
        Assert.notNull(isMatchmakingOpen, "Matchmaking cannot be null");
        Assert.notNull(game, "Game cannot be null");
        Assert.notNull(lobbyPlayers, "LobbyPlayers cannot be null");
        Assert.notNull(gameSessions, "GameSessions cannot be null");

        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.isMatchmakingOpen = isMatchmakingOpen;
        this.game = game;
        this.lobbyPlayers = lobbyPlayers;
        this.gameSessions = gameSessions;
    }

    public static Lobby create(Game game) {
        return new Lobby(
                LobbyId.create(),
                Instant.now(),
                null,
                false,
                game,
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    public void addHost(PlayerId playerId) {
        LobbyPlayer lobbyPlayer = LobbyPlayer.create(playerId, true);
        lobbyPlayers.add(lobbyPlayer);
    }

    public boolean isHost(PlayerId playerId) {
        return lobbyPlayers.stream().anyMatch(lobbyPlayer ->
                lobbyPlayer.getPlayerId().equals(playerId) &&
                lobbyPlayer.isHost());
    }

    public void addPlayer(LobbyPlayer lobbyPlayer) {
        lobbyPlayers.add(lobbyPlayer);
    }

    public void openMatchmaking() {
        this.isMatchmakingOpen = true;
    }

    public void closeMatchmaking() {
        this.isMatchmakingOpen = false;
    }

    public void end() {
        this.endedAt = Instant.now();
    }
}
