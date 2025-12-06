package be.kdg.ip.platform_service_backend.game.domain.library;

import be.kdg.ip.platform_service_backend.game.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record LibraryId(UUID id) {
    public LibraryId {
        Assert.notNull(id, "LibraryId cannot be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Library [" + id + "] not found");
    }

    public static LibraryId create() {
        return new LibraryId(UUID.randomUUID());
    }
}
