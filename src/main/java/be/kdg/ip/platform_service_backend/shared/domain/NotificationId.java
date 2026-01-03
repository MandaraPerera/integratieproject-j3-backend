package be.kdg.ip.platform_service_backend.shared.domain;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record NotificationId(UUID id) {
    public NotificationId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static NotificationId create() {
        return new NotificationId(UUID.randomUUID());
    }

    public NotFoundException notFound() {
        return new NotFoundException("Notification [" + id + "] not found");
    }
}
