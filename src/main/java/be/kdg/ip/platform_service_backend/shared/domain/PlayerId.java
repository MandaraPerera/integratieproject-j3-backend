package be.kdg.ip.platform_service_backend.shared.domain;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PlayerId(UUID id) {
    public PlayerId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static PlayerId create() {
        return new PlayerId(UUID.randomUUID());
    }

    public NotFoundException notFound() {
        return new NotFoundException("Player [" + id + "] not found");
    }
}
