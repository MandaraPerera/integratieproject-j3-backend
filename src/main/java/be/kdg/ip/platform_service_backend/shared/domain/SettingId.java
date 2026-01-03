package be.kdg.ip.platform_service_backend.shared.domain;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record SettingId(UUID id) {
    public SettingId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Setting [" + id + "] not found");
    }

    public static SettingId create() {
        return new SettingId(UUID.randomUUID());
    }
}
