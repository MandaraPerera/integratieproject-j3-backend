package be.kdg.ip.platform_service_backend.game.domain.session;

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
    private final List<GameSessionPlayer> players;

    public GameSession(GameSessionId id, Instant startedAt, Instant endedAt, String gameUrl, List<GameSessionPlayer> players) {
        Assert.notNull(id, "GameSessionId cannot be null");
        Assert.notNull(startedAt, "StartedAt cannot be null");
        Assert.notNull(gameUrl, "GameUrl cannot be null");
        Assert.notEmpty(players, "Players cannot be empty");

        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.gameUrl = gameUrl;
        this.players = players;
    }

    public static GameSession create(List<GameSessionPlayer> players, String baseUrl) {
        GameSessionId id = GameSessionId.create();

        return new GameSession(
                id,
                Instant.now(),
                null,
                baseUrl + id.id(),
                players
        );
    }

    public void end() {
        if (this.endedAt == null) this.endedAt = Instant.now();
    }
}
