package be.kdg.ip.platform_service_backend.user.domain.player;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;
@ValueObject
public record PlayerId(UUID uuid) {
    public PlayerId {
        Assert.notNull(uuid, "Id cannot be null");
    }

    public static PlayerId create() {
        return new PlayerId(UUID.randomUUID());
    }

}
