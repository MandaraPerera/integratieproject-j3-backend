package be.kdg.ip.platform_service_backend.game.domain.session;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.List;

@Getter
@Entity
public class GameSession {

    @Identity
    private final GameSessionId id;
    private final Instant startedAt;
    private Instant endedAt;
    private final String gameUrl;
    private String winner; // playerId, "AI" or null (draw)
    private final List<GameSessionPlayer> players;

    public GameSession(
            GameSessionId id, Instant startedAt, Instant endedAt,
            String gameUrl, String winner, List<GameSessionPlayer> players
    ) {
        Assert.notNull(id, "GameSessionId cannot be null");
        Assert.notNull(startedAt, "StartedAt cannot be null");
        Assert.notNull(gameUrl, "GameUrl cannot be null");
        Assert.notEmpty(players, "Players cannot be empty");

        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.gameUrl = gameUrl;
        this.winner = winner;
        this.players = players;
    }

    public static GameSession create(List<GameSessionPlayer> players, String baseUrl) {
        GameSessionId id = GameSessionId.create();

        return new GameSession(
                id,
                Instant.now(),
                null,
                baseUrl + id.id(),
                null,
                players
        );
    }

    public void end(String winner) {
        this.endedAt = Instant.now();
        this.winner = winner;
    }

    public boolean hasPlayer(PlayerId playerId) {
        return players.stream().anyMatch(p -> p.playerId().equals(playerId));
    }

    public boolean isEnded() {
        return endedAt != null;
    }
}
