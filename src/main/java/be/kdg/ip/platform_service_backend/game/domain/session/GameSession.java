package be.kdg.ip.platform_service_backend.game.domain.session;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

@Getter
@Entity
public class GameSession {

    @Identity
    private final GameSessionId id;
    private final LocalDateTime startedAt;
    private LocalDateTime endedAt;

    public GameSession(GameSessionId id) {
        Assert.notNull(id, "GameSessionId cannot be null");

        this.id = id;
        this.startedAt = LocalDateTime.now();
    }

    public void end() {
        this.endedAt = LocalDateTime.now();
    }
}
