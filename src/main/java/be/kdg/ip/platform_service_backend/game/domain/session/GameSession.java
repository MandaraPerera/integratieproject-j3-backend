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
    private final List<PlayerId> players;
    private final List<String> playerUsernames;

    public GameSession(GameSessionId id, Instant startedAt, Instant endedAt, List<PlayerId> players, List<String> playerUsernames) {
        Assert.notNull(id, "GameSessionId cannot be null");
        Assert.notNull(startedAt, "StartedAt cannot be null");
        Assert.notEmpty(players, "Players cannot be empty");
        Assert.notEmpty(playerUsernames, "Player usernames cannot be empty");

        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.players = players;
        this.playerUsernames = playerUsernames;
    }

    public static GameSession create(List<PlayerId> players, List<String> playerUsernames) {
        return new GameSession(
                GameSessionId.create(),
                Instant.now(),
                null,
                players,
                playerUsernames
        );
    }

    public void end() {
        if (this.endedAt == null) this.endedAt = Instant.now();
    }
}
