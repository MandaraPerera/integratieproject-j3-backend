package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.LobbyAlreadyHasHostException;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.LobbySizeLimitReachedException;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Getter
@AggregateRoot
public class Lobby {

    @Identity
    private final LobbyId id;
    private final Instant startedAt;
    private Instant endedAt;
    private LobbyStatus status;
    private boolean isMatchmakingOpen;
    private final Game game;
    private final List<LobbyPlayer> lobbyPlayers;
    private final List<GameSession> gameSessions;

    public Lobby(LobbyId id, Instant startedAt, Instant endedAt, LobbyStatus status, boolean isMatchmakingOpen, Game game, List<LobbyPlayer> lobbyPlayers, List<GameSession> gameSessions) {
        Assert.notNull(id, "LobbyId cannot be null");
        Assert.notNull(startedAt, "StartedAt cannot be null");
        Assert.notNull(status, "Status cannot be null");
        Assert.notNull(isMatchmakingOpen, "Matchmaking cannot be null");
        Assert.notNull(game, "Game cannot be null");
        Assert.notNull(lobbyPlayers, "LobbyPlayers cannot be null");
        Assert.notNull(gameSessions, "GameSessions cannot be null");

        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.status = status;
        this.isMatchmakingOpen = isMatchmakingOpen;
        this.game = game;
        this.lobbyPlayers = new ArrayList<>(lobbyPlayers);
        this.gameSessions = new ArrayList<>(gameSessions);
    }

    public static Lobby create(Game game) {
        return new Lobby(
                LobbyId.create(),
                Instant.now(),
                null,
                LobbyStatus.IN_LOBBY,
                false,
                game,
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    public void addHost(PlayerId playerId, String username) {
        if (lobbyPlayers.stream().anyMatch(LobbyPlayer::isHost)) throw new LobbyAlreadyHasHostException();
        LobbyPlayer lobbyPlayer = LobbyPlayer.create(playerId, username,true);
        lobbyPlayers.add(lobbyPlayer);
    }

    public void addPlayer(PlayerId playerId, String username) {
        if (lobbyPlayers.size() == game.getMaxPlayers()) throw new LobbySizeLimitReachedException();
        LobbyPlayer lobbyPlayer = LobbyPlayer.create(playerId, username, false);
        lobbyPlayers.add(lobbyPlayer);
    }

    public void removePlayer(PlayerId playerId) {
        LobbyPlayer toRemove = lobbyPlayers.stream()
                .filter(lp -> lp.getPlayerId().equals(playerId))
                .findFirst().orElseThrow();

        lobbyPlayers.remove(toRemove);
        if (lobbyPlayers.isEmpty()) {
            end();
            return;
        }

        // Promoting a random player if the removed player was host
        if (toRemove.isHost()) {
            int randomIndex = ThreadLocalRandom.current().nextInt(lobbyPlayers.size());
            lobbyPlayers.get(randomIndex).promoteToHost();
        }
    }

    public boolean isNotHost(PlayerId playerId) {
        return lobbyPlayers.stream().noneMatch(lobbyPlayer ->
                lobbyPlayer.getPlayerId().equals(playerId) && lobbyPlayer.isHost());
    }

    public void openMatchmaking() {
        this.isMatchmakingOpen = true;
    }

    public void closeMatchmaking() {
        this.isMatchmakingOpen = false;
    }

    public boolean isSessionInProgress() {
        return status == LobbyStatus.SESSION_IN_PROGRESS;
    }

    public boolean isLobbyEnded() {
        return status == LobbyStatus.ENDED;
    }

    public boolean isPlayerInLobby(PlayerId playerId) {
        return lobbyPlayers.stream().anyMatch(lobbyPlayer -> lobbyPlayer.getPlayerId().equals(playerId));
    }

    public void end() {
        gameSessions.forEach(GameSession::end);
        this.status = LobbyStatus.ENDED;
        this.isMatchmakingOpen = false;
        this.endedAt = Instant.now();
    }

    public void startSession() {
        GameSession session = GameSession.create(
                lobbyPlayers.stream().map(LobbyPlayer::getPlayerId).toList(),
                lobbyPlayers.stream().map(LobbyPlayer::getUsername).toList()
        );
        gameSessions.add(session);
        status = LobbyStatus.SESSION_IN_PROGRESS;
    }

    public void endSession() {
        gameSessions.forEach(GameSession::end);
        status = LobbyStatus.IN_LOBBY;
    }

    public boolean isEnoughPlayersInLobby() {
        return lobbyPlayers.size() >= game.getMinPlayers();
    }

    public LobbyPlayer getHost() {
        return lobbyPlayers.stream().filter(LobbyPlayer::isHost).findFirst().orElseThrow();
    }
}
