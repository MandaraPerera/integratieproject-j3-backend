package be.kdg.ip.platform_service_backend.user.domain.friendship;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record FriendshipId(UUID id) {
    public FriendshipId {
        Assert.notNull(id, "Id cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Friendship [" + id + "] not found");
    }

    public static FriendshipId create() {
        return new FriendshipId(UUID.randomUUID());
    }
}
