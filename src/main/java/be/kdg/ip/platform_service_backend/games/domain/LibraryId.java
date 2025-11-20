package be.kdg.ip.platform_service_backend.games.domain;

import be.kdg.ip.platform_service_backend.players.domain.PlayerId;
import org.springframework.util.Assert;

import java.util.UUID;

public record LibraryId(UUID uuid) {
    public LibraryId {
        Assert.notNull(uuid, "Id cannot be null");
    }

    public static PlayerId create() {
        return new PlayerId(UUID.randomUUID());
    }

}
