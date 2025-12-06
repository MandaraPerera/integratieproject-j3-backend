package be.kdg.ip.platform_service_backend.game.domain.session;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;

@Getter
@Entity
public class GameSession {

    @Identity
    private final GameSessionId id;
    private final Instant startedAt;
    private Instant endedAt;

    public GameSession(GameSessionId id) {
        Assert.notNull(id, "GameSessionId cannot be null");

        this.id = id;
        this.startedAt = Instant.now();
    }

    public void end() {
        this.endedAt = Instant.now();
    }
}
