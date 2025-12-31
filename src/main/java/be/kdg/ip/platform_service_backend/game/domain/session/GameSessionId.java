package be.kdg.ip.platform_service_backend.game.domain.session;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record GameSessionId(UUID id) {
    public GameSessionId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("GameSession [" + id + "] not found");
    }

    public static GameSessionId create() {
        return new GameSessionId(UUID.randomUUID());
    }
}
