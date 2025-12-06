package be.kdg.ip.platform_service_backend.game.domain.game;

import be.kdg.ip.platform_service_backend.game.domain.exception.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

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
