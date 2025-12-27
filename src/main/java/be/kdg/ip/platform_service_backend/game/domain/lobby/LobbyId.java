package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record LobbyId(UUID id) {
    public LobbyId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Lobby [" + id + "] not found");
    }

    public static LobbyId create() {
        return new LobbyId(UUID.randomUUID());
    }
}
