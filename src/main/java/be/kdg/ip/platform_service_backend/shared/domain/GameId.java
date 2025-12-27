package be.kdg.ip.platform_service_backend.shared.domain;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Game [" + id + "] not found");
    }

    public static GameId create() {
        return new GameId(UUID.randomUUID());
    }
}
