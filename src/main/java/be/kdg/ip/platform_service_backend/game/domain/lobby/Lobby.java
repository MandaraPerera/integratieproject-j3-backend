package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@AggregateRoot
public class Lobby {

    @Identity
    private final LobbyId id;
    private final LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private boolean isMatchmakingOpen;
    private final Game game;
    private final List<LobbyPlayer> lobbyPlayers = new ArrayList<>();
    private final List<GameSession> gameSessions = new ArrayList<>();

    public Lobby(LobbyId id, Game game) {
        Assert.notNull(id, "LobbyId cannot be null");
        Assert.notNull(game, "Game cannot be null");

        this.id = id;
        this.startedAt = LocalDateTime.now();
        this.isMatchmakingOpen = false;
        this.game = game;
    }

    public static Lobby create(Game game) {
        return new Lobby(LobbyId.create(), game);
    }

    public void addHost(PlayerId playerId) {
        LobbyPlayer lobbyPlayer = LobbyPlayer.create(playerId, true);
        lobbyPlayers.add(lobbyPlayer);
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
        this.endedAt = LocalDateTime.now();
    }
}
