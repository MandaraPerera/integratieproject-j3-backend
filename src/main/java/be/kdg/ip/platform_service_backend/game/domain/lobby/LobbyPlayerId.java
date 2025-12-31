package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record LobbyPlayerId(UUID id) {
    public LobbyPlayerId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("LobbyPlayer [" + id + "] not found");
    }

    public static LobbyPlayerId create() {
        return new LobbyPlayerId(UUID.randomUUID());
    }
}
